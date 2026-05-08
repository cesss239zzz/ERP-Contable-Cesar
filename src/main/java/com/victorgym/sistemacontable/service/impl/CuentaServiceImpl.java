package com.victorgym.sistemacontable.service.impl;

import com.victorgym.sistemacontable.model.Cuenta;
import com.victorgym.sistemacontable.model.enums.NaturalezaCuenta;
import com.victorgym.sistemacontable.model.enums.TipoCuenta;
import com.victorgym.sistemacontable.service.ArchivoService;
import com.victorgym.sistemacontable.service.CuentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CuentaServiceImpl implements CuentaService {

    private final ArchivoService archivoService;

    @Override
    public List<Cuenta> listarPorEmpresa(Long empresaId) {
        List<Cuenta> todas = archivoService.leerCuentas();
        List<Cuenta> deEmpresa = todas.stream()
                .filter(c -> empresaId.equals(c.getEmpresaId()))
                .sorted(Comparator.comparing(Cuenta::getCodigo))
                .collect(Collectors.toList());

        if (deEmpresa.isEmpty()) {
            inicializarCatalogoPorDefecto(empresaId);
            return archivoService.leerCuentas().stream()
                    .filter(c -> empresaId.equals(c.getEmpresaId()))
                    .sorted(Comparator.comparing(Cuenta::getCodigo))
                    .collect(Collectors.toList());
        }
        return deEmpresa;
    }

    @Override
    public Optional<Cuenta> buscarPorCodigo(Long empresaId, String codigo) {
        return archivoService.leerCuentas().stream()
                .filter(c -> empresaId.equals(c.getEmpresaId())
                        && c.getCodigo().equalsIgnoreCase(codigo.trim()))
                .findFirst();
    }

    @Override
    public Cuenta guardar(Cuenta cuenta) {
        List<Cuenta> todas = archivoService.leerCuentas();
        Optional<Cuenta> existente = todas.stream()
                .filter(c -> c.getId().equals(cuenta.getId()))
                .findFirst();

        if (existente.isPresent()) {
            int idx = todas.indexOf(existente.get());
            todas.set(idx, cuenta);
        } else {
            cuenta.setId(ArchivoService.nextId(todas, Cuenta::getId));
            cuenta.setNivel(calcularNivel(cuenta.getCodigo()));
            todas.add(cuenta);
        }
        archivoService.guardarCuentas(todas);
        return cuenta;
    }

    @Override
    public boolean existeCodigo(Long empresaId, String codigo) {
        return archivoService.leerCuentas().stream()
                .anyMatch(c -> empresaId.equals(c.getEmpresaId())
                        && c.getCodigo().equalsIgnoreCase(codigo.trim()));
    }

    // ── Inicialización del catálogo base NIIF/SAT ─────────────────────────────

    private void inicializarCatalogoPorDefecto(Long empresaId) {
        List<Cuenta> todas = archivoService.leerCuentas();
        long nextId = ArchivoService.nextId(todas, Cuenta::getId);
        List<Cuenta> nuevas = construirCatalogoBase(empresaId, nextId);
        todas.addAll(nuevas);
        archivoService.guardarCuentas(todas);
    }

    private int calcularNivel(String codigo) {
        return codigo.split("[.]").length;
    }

    private List<Cuenta> construirCatalogoBase(Long empresaId, long idInicial) {
        long id = idInicial;
        List<Cuenta> lista = new ArrayList<>();

        // ── 1 ACTIVOS ─────────────────────────────────────────────────────────
        lista.add(cuenta(id++, empresaId, "1",        "ACTIVOS",                              TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   1, true));
        lista.add(cuenta(id++, empresaId, "1.1",      "ACTIVOS CORRIENTES",                   TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   2, true));
        lista.add(cuenta(id++, empresaId, "1.1.1",    "EFECTIVO Y EQUIVALENTES",              TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   3, true));
        lista.add(cuenta(id++, empresaId, "1.1.1.01", "Caja General",                         TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.1.1.02", "Caja Chica",                           TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.1.1.03", "Bancos",                               TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, true));
        lista.add(cuenta(id++, empresaId, "1.1.1.03.01", "Banco Banpaís Cta. Cte.",           TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   5, false));
        lista.add(cuenta(id++, empresaId, "1.1.1.03.02", "Banco Atlántida Cta. Cte.",         TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   5, false));
        lista.add(cuenta(id++, empresaId, "1.1.1.03.03", "Banco Occidente Cta. Cte.",         TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   5, false));
        lista.add(cuenta(id++, empresaId, "1.1.2",    "CUENTAS Y DOCUMENTOS POR COBRAR",      TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   3, true));
        lista.add(cuenta(id++, empresaId, "1.1.2.01", "Clientes",                             TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.1.2.02", "Documentos por Cobrar",                TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.1.2.03", "Anticipo a Empleados",                 TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.1.2.04", "Deudores Diversos",                    TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.1.2.05", "(-) Est. Cuentas Incobrables",         TipoCuenta.ACTIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "1.1.3",    "INVENTARIOS",                          TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   3, true));
        lista.add(cuenta(id++, empresaId, "1.1.3.01", "Inventario de Mercaderías",             TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.1.3.02", "Mercadería en Tránsito",               TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.1.4",    "GASTOS PREPAGADOS",                    TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   3, true));
        lista.add(cuenta(id++, empresaId, "1.1.4.01", "Seguros Pagados por Anticipado",       TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.1.4.02", "Alquileres Pagados por Anticipado",    TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.1.4.03", "Papelería y Útiles",                   TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.1.5",    "IMPUESTOS POR RECUPERAR",              TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   3, true));
        lista.add(cuenta(id++, empresaId, "1.1.5.01", "ISV Crédito Fiscal",                   TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.1.5.02", "ISR Pagado por Anticipado",            TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));

        lista.add(cuenta(id++, empresaId, "1.2",      "ACTIVOS NO CORRIENTES",                TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   2, true));
        lista.add(cuenta(id++, empresaId, "1.2.1",    "PROPIEDAD, PLANTA Y EQUIPO",           TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   3, true));
        lista.add(cuenta(id++, empresaId, "1.2.1.01", "Terrenos",                             TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.2.1.02", "Edificios",                            TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.2.1.03", "Mobiliario y Equipo de Oficina",       TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.2.1.04", "Equipo de Cómputo",                    TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.2.1.05", "Vehículos",                            TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.2.1.06", "Maquinaria y Equipo",                  TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.2.2",    "DEPRECIACIÓN ACUMULADA",               TipoCuenta.ACTIVO,     NaturalezaCuenta.ACREEDORA, 3, true));
        lista.add(cuenta(id++, empresaId, "1.2.2.01", "(-) Dep. Acum. Edificios",             TipoCuenta.ACTIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "1.2.2.02", "(-) Dep. Acum. Mobiliario y Equipo",  TipoCuenta.ACTIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "1.2.2.03", "(-) Dep. Acum. Equipo Cómputo",       TipoCuenta.ACTIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "1.2.2.04", "(-) Dep. Acum. Vehículos",            TipoCuenta.ACTIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "1.2.3",    "ACTIVOS INTANGIBLES",                  TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   3, true));
        lista.add(cuenta(id++, empresaId, "1.2.3.01", "Software y Licencias",                 TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "1.2.3.02", "Patentes y Marcas",                    TipoCuenta.ACTIVO,     NaturalezaCuenta.DEUDORA,   4, false));

        // ── 2 PASIVOS ─────────────────────────────────────────────────────────
        lista.add(cuenta(id++, empresaId, "2",        "PASIVOS",                              TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 1, true));
        lista.add(cuenta(id++, empresaId, "2.1",      "PASIVOS CORRIENTES",                   TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 2, true));
        lista.add(cuenta(id++, empresaId, "2.1.1",    "CUENTAS Y DOCUMENTOS POR PAGAR",       TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 3, true));
        lista.add(cuenta(id++, empresaId, "2.1.1.01", "Proveedores",                          TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.1.1.02", "Documentos por Pagar",                 TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.1.1.03", "Acreedores Diversos",                  TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.1.1.04", "Anticipo de Clientes",                 TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.1.2",    "PASIVOS LABORALES",                    TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 3, true));
        lista.add(cuenta(id++, empresaId, "2.1.2.01", "Sueldos y Salarios por Pagar",         TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.1.2.02", "Décimo Tercer Mes por Pagar",          TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.1.2.03", "Vacaciones por Pagar",                 TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.1.2.04", "IHSS por Pagar",                       TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.1.2.05", "RAP por Pagar",                        TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.1.3",    "IMPUESTOS POR PAGAR",                  TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 3, true));
        lista.add(cuenta(id++, empresaId, "2.1.3.01", "ISV Débito Fiscal",                    TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.1.3.02", "ISR por Pagar",                        TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.1.3.03", "Impuesto al Activo Neto por Pagar",    TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.2",      "PASIVOS NO CORRIENTES",                TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 2, true));
        lista.add(cuenta(id++, empresaId, "2.2.1",    "PRÉSTAMOS BANCARIOS L/P",              TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 3, true));
        lista.add(cuenta(id++, empresaId, "2.2.1.01", "Préstamo Bancario Banpaís",            TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.2.1.02", "Préstamo Bancario Atlántida",          TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "2.2.2",    "HIPOTECAS POR PAGAR",                  TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 3, true));
        lista.add(cuenta(id++, empresaId, "2.2.2.01", "Hipotecas por Pagar",                  TipoCuenta.PASIVO,     NaturalezaCuenta.ACREEDORA, 4, false));

        // ── 3 PATRIMONIO ──────────────────────────────────────────────────────
        lista.add(cuenta(id++, empresaId, "3",        "PATRIMONIO",                           TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 1, true));
        lista.add(cuenta(id++, empresaId, "3.1",      "CAPITAL",                              TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 2, true));
        lista.add(cuenta(id++, empresaId, "3.1.1",    "CAPITAL SOCIAL",                       TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 3, true));
        lista.add(cuenta(id++, empresaId, "3.1.1.01", "Capital Social Pagado",                TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "3.1.1.02", "Aportaciones de Socios",               TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "3.2",      "RESERVAS",                             TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 2, true));
        lista.add(cuenta(id++, empresaId, "3.2.1",    "RESERVAS LEGALES Y ESTATUTARIAS",      TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 3, true));
        lista.add(cuenta(id++, empresaId, "3.2.1.01", "Reserva Legal",                        TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "3.2.1.02", "Reservas Estatutarias",                TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "3.3",      "RESULTADOS",                           TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 2, true));
        lista.add(cuenta(id++, empresaId, "3.3.1",    "RESULTADOS DEL EJERCICIO",             TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 3, true));
        lista.add(cuenta(id++, empresaId, "3.3.1.01", "Utilidades Retenidas",                 TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "3.3.1.02", "Utilidad del Ejercicio",               TipoCuenta.PATRIMONIO, NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "3.3.1.03", "Pérdida del Ejercicio",                TipoCuenta.PATRIMONIO, NaturalezaCuenta.DEUDORA,   4, false));

        // ── 4 INGRESOS ────────────────────────────────────────────────────────
        lista.add(cuenta(id++, empresaId, "4",        "INGRESOS",                             TipoCuenta.INGRESO,    NaturalezaCuenta.ACREEDORA, 1, true));
        lista.add(cuenta(id++, empresaId, "4.1",      "INGRESOS OPERATIVOS",                  TipoCuenta.INGRESO,    NaturalezaCuenta.ACREEDORA, 2, true));
        lista.add(cuenta(id++, empresaId, "4.1.1",    "VENTAS",                               TipoCuenta.INGRESO,    NaturalezaCuenta.ACREEDORA, 3, true));
        lista.add(cuenta(id++, empresaId, "4.1.1.01", "Ventas de Mercaderías",                TipoCuenta.INGRESO,    NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "4.1.1.02", "Ventas de Servicios",                  TipoCuenta.INGRESO,    NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "4.1.1.03", "(-) Devoluciones sobre Ventas",        TipoCuenta.INGRESO,    NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "4.1.1.04", "(-) Descuentos sobre Ventas",          TipoCuenta.INGRESO,    NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "4.2",      "OTROS INGRESOS",                       TipoCuenta.INGRESO,    NaturalezaCuenta.ACREEDORA, 2, true));
        lista.add(cuenta(id++, empresaId, "4.2.1",    "OTROS INGRESOS",                       TipoCuenta.INGRESO,    NaturalezaCuenta.ACREEDORA, 3, true));
        lista.add(cuenta(id++, empresaId, "4.2.1.01", "Intereses Ganados",                    TipoCuenta.INGRESO,    NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "4.2.1.02", "Ingresos por Arrendamiento",           TipoCuenta.INGRESO,    NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "4.2.1.03", "Utilidad en Venta de Activos",         TipoCuenta.INGRESO,    NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "4.2.1.04", "Ingresos Diversos",                    TipoCuenta.INGRESO,    NaturalezaCuenta.ACREEDORA, 4, false));

        // ── 5 COSTOS ──────────────────────────────────────────────────────────
        lista.add(cuenta(id++, empresaId, "5",        "COSTOS",                               TipoCuenta.COSTO,      NaturalezaCuenta.DEUDORA,   1, true));
        lista.add(cuenta(id++, empresaId, "5.1",      "COSTO DE VENTAS",                      TipoCuenta.COSTO,      NaturalezaCuenta.DEUDORA,   2, true));
        lista.add(cuenta(id++, empresaId, "5.1.1",    "COSTO DE VENTAS",                      TipoCuenta.COSTO,      NaturalezaCuenta.DEUDORA,   3, true));
        lista.add(cuenta(id++, empresaId, "5.1.1.01", "Costo de Mercaderías Vendidas",        TipoCuenta.COSTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "5.1.1.02", "Fletes y Acarreos en Compras",         TipoCuenta.COSTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "5.1.1.03", "(-) Devoluciones sobre Compras",       TipoCuenta.COSTO,      NaturalezaCuenta.ACREEDORA, 4, false));
        lista.add(cuenta(id++, empresaId, "5.1.1.04", "(-) Descuentos sobre Compras",         TipoCuenta.COSTO,      NaturalezaCuenta.ACREEDORA, 4, false));

        // ── 6 GASTOS ──────────────────────────────────────────────────────────
        lista.add(cuenta(id++, empresaId, "6",        "GASTOS",                               TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   1, true));
        lista.add(cuenta(id++, empresaId, "6.1",      "GASTOS DE ADMINISTRACIÓN",             TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   2, true));
        lista.add(cuenta(id++, empresaId, "6.1.1",    "GASTOS DE ADMINISTRACIÓN",             TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   3, true));
        lista.add(cuenta(id++, empresaId, "6.1.1.01", "Sueldos y Salarios",                   TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.1.1.02", "Décimo Tercer Mes",                    TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.1.1.03", "Vacaciones",                           TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.1.1.04", "IHSS Patronal",                        TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.1.1.05", "RAP Patronal",                         TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.1.1.06", "Alquiler de Local",                    TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.1.1.07", "Servicio de Agua",                     TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.1.1.08", "Servicio de Energía Eléctrica",        TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.1.1.09", "Servicio Telefónico e Internet",       TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.1.1.10", "Papelería y Útiles de Oficina",        TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.1.1.11", "Depreciaciones",                       TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.1.1.12", "Seguros",                              TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.1.1.13", "Mantenimiento y Reparaciones",         TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.2",      "GASTOS DE VENTAS",                     TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   2, true));
        lista.add(cuenta(id++, empresaId, "6.2.1",    "GASTOS DE VENTAS",                     TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   3, true));
        lista.add(cuenta(id++, empresaId, "6.2.1.01", "Publicidad y Propaganda",              TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.2.1.02", "Comisiones en Ventas",                 TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.2.1.03", "Fletes en Ventas",                     TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.3",      "GASTOS FINANCIEROS",                   TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   2, true));
        lista.add(cuenta(id++, empresaId, "6.3.1",    "GASTOS FINANCIEROS",                   TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   3, true));
        lista.add(cuenta(id++, empresaId, "6.3.1.01", "Intereses y Comisiones Bancarias",     TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.3.1.02", "Pérdida por Diferencial Cambiario",    TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.4",      "OTROS GASTOS",                         TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   2, true));
        lista.add(cuenta(id++, empresaId, "6.4.1",    "OTROS GASTOS",                         TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   3, true));
        lista.add(cuenta(id++, empresaId, "6.4.1.01", "Gastos Diversos",                      TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.4.1.02", "Impuesto Sobre la Renta",              TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));
        lista.add(cuenta(id++, empresaId, "6.4.1.03", "Impuesto al Activo Neto",              TipoCuenta.GASTO,      NaturalezaCuenta.DEUDORA,   4, false));

        return lista;
    }

    private Cuenta cuenta(long id, Long empresaId, String codigo, String nombre,
                          TipoCuenta tipo, NaturalezaCuenta naturaleza,
                          int nivel, boolean esCuentaMayor) {
        Cuenta c = new Cuenta();
        c.setId(id);
        c.setEmpresaId(empresaId);
        c.setCodigo(codigo);
        c.setNombre(nombre);
        c.setTipo(tipo);
        c.setNaturaleza(naturaleza);
        c.setNivel(nivel);
        c.setEsCuentaMayor(esCuentaMayor);
        c.setActiva(true);
        return c;
    }
}