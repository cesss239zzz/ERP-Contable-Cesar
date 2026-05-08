package com.victorgym.sistemacontable.service.impl;

import com.victorgym.sistemacontable.dto.AsientoRequestDTO;
import com.victorgym.sistemacontable.dto.DetallePartidaDTO;
import com.victorgym.sistemacontable.dto.DetalleRequestDTO;
import com.victorgym.sistemacontable.dto.PartidaFormDTO;
import com.victorgym.sistemacontable.model.AsientoContable;
import com.victorgym.sistemacontable.model.Cuenta;
import com.victorgym.sistemacontable.model.DetalleAsiento;
import com.victorgym.sistemacontable.model.Empresa;
import com.victorgym.sistemacontable.model.enums.EstadoAsiento;
import com.victorgym.sistemacontable.service.ArchivoService;
import com.victorgym.sistemacontable.service.AsientoContableService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AsientoContableServiceImpl implements AsientoContableService {

    private final ArchivoService archivoService;

    // ── Registro clásico por DTO interno ──────────────────────────────────────

    @Override
    public AsientoContable registrarAsiento(AsientoRequestDTO request, Empresa empresa) {
        validarPartidaDoble(request);

        List<AsientoContable> asientos = archivoService.leerAsientos();
        List<Cuenta> cuentas = archivoService.leerCuentas();

        int correlativo = siguienteCorrelativo(asientos, empresa.getId());
        LocalDate fecha = request.getFecha() != null ? request.getFecha() : LocalDate.now();

        AsientoContable asiento = new AsientoContable();
        asiento.setId(ArchivoService.nextId(asientos, AsientoContable::getId));
        asiento.setEmpresaId(empresa.getId());
        asiento.setNumero(correlativo);
        asiento.setNumeroPartida(formatearNumero(correlativo, fecha));
        asiento.setFecha(fecha);
        asiento.setDescripcion(request.getDescripcion());
        asiento.setEstado(EstadoAsiento.CONFIRMADO);
        asiento.setCreadoEn(LocalDateTime.now());

        AtomicLong detalleIdSeq = new AtomicLong(1);
        List<DetalleAsiento> detalles = request.getDetalles().stream()
                .map(dto -> construirDetallePorId(dto, detalleIdSeq.getAndIncrement(), empresa, cuentas))
                .collect(Collectors.toList());
        asiento.setDetalles(detalles);

        asientos.add(asiento);
        archivoService.guardarAsientos(asientos);
        return asiento;
    }

    // ── Registro desde formulario de pólizas ──────────────────────────────────

    @Override
    public AsientoContable registrarPartida(PartidaFormDTO form, Empresa empresa) {
        if (form.getReferencia() != null && !form.getReferencia().isBlank()
                && existeReferencia(empresa.getId(), form.getReferencia().trim())) {
            throw new IllegalArgumentException(
                    "El número de referencia '" + form.getReferencia() + "' ya existe en esta empresa.");
        }

        List<DetallePartidaDTO> filas = (form.getDetalles() == null) ? List.of() : form.getDetalles().stream()
                .filter(d -> d.getCodigoCuenta() != null && !d.getCodigoCuenta().isBlank())
                .collect(Collectors.toList());

        if (filas.isEmpty()) {
            throw new IllegalArgumentException("La partida debe tener al menos una línea de detalle.");
        }

        BigDecimal totalDebe  = sumar(filas, DetallePartidaDTO::getDebe);
        BigDecimal totalHaber = sumar(filas, DetallePartidaDTO::getHaber);

        if (totalDebe.compareTo(BigDecimal.ZERO) == 0 && totalHaber.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("La partida no puede tener todos los montos en cero.");
        }
        if (totalDebe.compareTo(totalHaber) != 0) {
            throw new IllegalArgumentException(
                    String.format("Partida no cuadra: DEBE = %.2f / HABER = %.2f", totalDebe, totalHaber));
        }

        List<Cuenta> cuentasEmpresa = archivoService.leerCuentas().stream()
                .filter(c -> empresa.getId().equals(c.getEmpresaId()))
                .collect(Collectors.toList());

        List<AsientoContable> asientos = archivoService.leerAsientos();
        int correlativo = siguienteCorrelativo(asientos, empresa.getId());
        LocalDate fecha = form.getFecha() != null ? form.getFecha() : LocalDate.now();

        AsientoContable asiento = new AsientoContable();
        asiento.setId(ArchivoService.nextId(asientos, AsientoContable::getId));
        asiento.setEmpresaId(empresa.getId());
        asiento.setNumero(correlativo);
        asiento.setNumeroPartida(formatearNumero(correlativo, fecha));
        asiento.setReferencia(form.getReferencia() != null ? form.getReferencia().trim() : null);
        asiento.setTipoPoliza(form.getTipoPoliza());
        asiento.setFecha(fecha);
        asiento.setDescripcion(form.getDescripcion());
        asiento.setEstado(EstadoAsiento.CONFIRMADO);
        asiento.setCreadoEn(LocalDateTime.now());

        AtomicLong seq = new AtomicLong(1);
        List<DetalleAsiento> detalles = filas.stream()
                .map(dto -> construirDetallePorCodigo(dto, seq.getAndIncrement(), empresa, cuentasEmpresa))
                .collect(Collectors.toList());
        asiento.setDetalles(detalles);

        asientos.add(asiento);
        archivoService.guardarAsientos(asientos);
        return asiento;
    }

    // ── Consultas ─────────────────────────────────────────────────────────────

    @Override
    public List<AsientoContable> buscarPorRangoDeFechas(Empresa empresa, LocalDate inicio, LocalDate fin) {
        return archivoService.leerAsientos().stream()
                .filter(a -> a.getEmpresaId().equals(empresa.getId()))
                .filter(a -> !a.getFecha().isBefore(inicio) && !a.getFecha().isAfter(fin))
                .sorted(Comparator.comparingInt(AsientoContable::getNumero))
                .collect(Collectors.toList());
    }

    @Override
    public AsientoContable buscarPorNumero(Empresa empresa, Integer numero) {
        return archivoService.leerAsientos().stream()
                .filter(a -> a.getEmpresaId().equals(empresa.getId()) && numero.equals(a.getNumero()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Partida no encontrada: " + numero));
    }

    @Override
    public List<AsientoContable> listarPorEmpresa(Long empresaId) {
        return archivoService.leerAsientos().stream()
                .filter(a -> empresaId.equals(a.getEmpresaId()))
                .sorted(Comparator.comparingInt(AsientoContable::getNumero).reversed())
                .collect(Collectors.toList());
    }

    @Override
    public Optional<AsientoContable> buscarPorId(Long id) {
        return archivoService.leerAsientos().stream()
                .filter(a -> id.equals(a.getId()))
                .findFirst();
    }

    @Override
    public boolean existeReferencia(Long empresaId, String referencia) {
        if (referencia == null || referencia.isBlank()) return false;
        return archivoService.leerAsientos().stream()
                .anyMatch(a -> empresaId.equals(a.getEmpresaId())
                        && referencia.trim().equalsIgnoreCase(
                                a.getReferencia() != null ? a.getReferencia().trim() : ""));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private int siguienteCorrelativo(List<AsientoContable> asientos, Long empresaId) {
        return asientos.stream()
                .filter(a -> empresaId.equals(a.getEmpresaId()))
                .mapToInt(AsientoContable::getNumero)
                .max()
                .orElse(0) + 1;
    }

    private String formatearNumero(int correlativo, LocalDate fecha) {
        return String.format("%03d-%d-%02d", correlativo, fecha.getYear(), fecha.getMonthValue());
    }

    private DetalleAsiento construirDetallePorId(DetalleRequestDTO dto, long detalleId,
                                                  Empresa empresa, List<Cuenta> cuentas) {
        Cuenta cuenta = cuentas.stream()
                .filter(c -> c.getId().equals(dto.getCuentaId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cuenta no encontrada con id: " + dto.getCuentaId()));
        validarCuentaAccesible(cuenta, empresa);

        DetalleAsiento det = new DetalleAsiento();
        det.setId(detalleId);
        det.setCuentaId(cuenta.getId());
        det.setCodigoCuenta(cuenta.getCodigo());
        det.setNombreCuenta(cuenta.getNombre());
        det.setDebe(dto.getDebe() != null ? dto.getDebe() : BigDecimal.ZERO);
        det.setHaber(dto.getHaber() != null ? dto.getHaber() : BigDecimal.ZERO);
        det.setDescripcion(dto.getDescripcion());
        return det;
    }

    private DetalleAsiento construirDetallePorCodigo(DetallePartidaDTO dto, long detalleId,
                                                      Empresa empresa, List<Cuenta> cuentas) {
        String codigo = dto.getCodigoCuenta().trim();
        Cuenta cuenta = cuentas.stream()
                .filter(c -> codigo.equalsIgnoreCase(c.getCodigo()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cuenta no encontrada: '" + codigo + "'"));
        validarCuentaAccesible(cuenta, empresa);

        DetalleAsiento det = new DetalleAsiento();
        det.setId(detalleId);
        det.setCuentaId(cuenta.getId());
        det.setCodigoCuenta(cuenta.getCodigo());
        det.setNombreCuenta(cuenta.getNombre());
        det.setDebe(dto.getDebe() != null ? dto.getDebe() : BigDecimal.ZERO);
        det.setHaber(dto.getHaber() != null ? dto.getHaber() : BigDecimal.ZERO);
        det.setDescripcion(dto.getDescripcion());
        return det;
    }

    private void validarCuentaAccesible(Cuenta cuenta, Empresa empresa) {
        if (!empresa.getId().equals(cuenta.getEmpresaId())) {
            throw new IllegalArgumentException(
                    "La cuenta '" + cuenta.getCodigo() + "' no pertenece a esta empresa.");
        }
        if (!cuenta.isActiva()) {
            throw new IllegalArgumentException(
                    "La cuenta '" + cuenta.getCodigo() + " - " + cuenta.getNombre() + "' está inactiva.");
        }
        if (cuenta.isEsCuentaMayor()) {
            throw new IllegalArgumentException(
                    "La cuenta '" + cuenta.getCodigo() + "' es una cuenta mayor (agrupadora) y no puede usarse en asientos.");
        }
    }

    private void validarPartidaDoble(AsientoRequestDTO request) {
        if (request.getDetalles() == null || request.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("El asiento debe tener al menos un detalle.");
        }
        BigDecimal totalDebe  = request.getDetalles().stream()
                .map(d -> d.getDebe()  != null ? d.getDebe()  : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalHaber = request.getDetalles().stream()
                .map(d -> d.getHaber() != null ? d.getHaber() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalDebe.compareTo(BigDecimal.ZERO) == 0 && totalHaber.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("El asiento no puede tener todos los montos en cero.");
        }
        if (totalDebe.compareTo(totalHaber) != 0) {
            throw new IllegalArgumentException(
                    String.format("Partida doble no cuadra: Debe=%.2f, Haber=%.2f", totalDebe, totalHaber));
        }
    }

    private BigDecimal sumar(List<DetallePartidaDTO> lista,
                             java.util.function.Function<DetallePartidaDTO, BigDecimal> fn) {
        return lista.stream()
                .map(d -> { BigDecimal v = fn.apply(d); return v != null ? v : BigDecimal.ZERO; })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}