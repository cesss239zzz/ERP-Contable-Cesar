package com.victorgym.sistemacontable.service.impl;

import com.victorgym.sistemacontable.dto.EstadoResultadosDTO;
import com.victorgym.sistemacontable.dto.FilaBalanzaDTO;
import com.victorgym.sistemacontable.model.AsientoContable;
import com.victorgym.sistemacontable.model.Cuenta;
import com.victorgym.sistemacontable.model.DetalleAsiento;
import com.victorgym.sistemacontable.model.enums.TipoCuenta;
import com.victorgym.sistemacontable.service.ArchivoService;
import com.victorgym.sistemacontable.service.CuentaService;
import com.victorgym.sistemacontable.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteServiceImpl implements ReporteService {

    private final ArchivoService archivoService;
    private final CuentaService  cuentaService;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ── Libro Diario ──────────────────────────────────────────────────────────

    @Override
    public List<AsientoContable> obtenerLibroDiario(Long empresaId, LocalDate inicio, LocalDate fin) {
        return archivoService.leerAsientos().stream()
                .filter(a -> empresaId.equals(a.getEmpresaId()))
                .filter(a -> !a.getFecha().isBefore(inicio) && !a.getFecha().isAfter(fin))
                .sorted(Comparator.comparingInt(AsientoContable::getNumero))
                .collect(Collectors.toList());
    }

    // ── Balanza de Comprobación ───────────────────────────────────────────────

    @Override
    public List<FilaBalanzaDTO> obtenerBalanza(Long empresaId, LocalDate inicio, LocalDate fin) {
        List<Cuenta> cuentas = cuentaService.listarPorEmpresa(empresaId).stream()
                .filter(c -> !c.isEsCuentaMayor())
                .collect(Collectors.toList());

        Map<Long, BigDecimal[]> mov = new HashMap<>(); // [debe, haber]

        archivoService.leerAsientos().stream()
                .filter(a -> empresaId.equals(a.getEmpresaId()))
                .filter(a -> !a.getFecha().isBefore(inicio) && !a.getFecha().isAfter(fin))
                .flatMap(a -> a.getDetalles().stream())
                .forEach(d -> {
                    mov.computeIfAbsent(d.getCuentaId(),
                            k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
                    BigDecimal[] arr = mov.get(d.getCuentaId());
                    if (d.getDebe()  != null) arr[0] = arr[0].add(d.getDebe());
                    if (d.getHaber() != null) arr[1] = arr[1].add(d.getHaber());
                });

        return cuentas.stream()
                .filter(c -> mov.containsKey(c.getId()))
                .map(c -> {
                    BigDecimal[] arr    = mov.get(c.getId());
                    BigDecimal debe     = arr[0];
                    BigDecimal haber    = arr[1];
                    BigDecimal deudor   = debe.subtract(haber).max(BigDecimal.ZERO);
                    BigDecimal acreedor = haber.subtract(debe).max(BigDecimal.ZERO);

                    FilaBalanzaDTO f = new FilaBalanzaDTO();
                    f.setCuentaId(c.getId());
                    f.setCodigo(c.getCodigo());
                    f.setNombre(c.getNombre());
                    f.setTipo(c.getTipo());
                    f.setTotalDebe(debe);
                    f.setTotalHaber(haber);
                    f.setSaldoDeudor(deudor);
                    f.setSaldoAcreedor(acreedor);
                    return f;
                })
                .sorted(Comparator.comparing(FilaBalanzaDTO::getCodigo))
                .collect(Collectors.toList());
    }

    // ── Estado de Resultados ──────────────────────────────────────────────────

    @Override
    public EstadoResultadosDTO obtenerEstadoResultados(Long empresaId, LocalDate inicio, LocalDate fin) {
        List<FilaBalanzaDTO> balanza = obtenerBalanza(empresaId, inicio, fin);

        EstadoResultadosDTO dto = new EstadoResultadosDTO();
        dto.setFechaInicio(inicio);
        dto.setFechaFin(fin);

        balanza.forEach(f -> {
            switch (f.getTipo()) {
                case INGRESO -> {
                    // Naturaleza ACREEDORA: saldo = haber - debe
                    BigDecimal saldo = f.getTotalHaber().subtract(f.getTotalDebe());
                    f.setSaldoDeudor(BigDecimal.ZERO);
                    f.setSaldoAcreedor(saldo.max(BigDecimal.ZERO));
                    dto.getDetalleIngresos().add(f);
                    dto.setTotalIngresos(dto.getTotalIngresos().add(saldo.max(BigDecimal.ZERO)));
                }
                case COSTO -> {
                    BigDecimal saldo = f.getTotalDebe().subtract(f.getTotalHaber());
                    dto.getDetalleCostos().add(f);
                    dto.setTotalCostos(dto.getTotalCostos().add(saldo.max(BigDecimal.ZERO)));
                }
                case GASTO -> {
                    BigDecimal saldo = f.getTotalDebe().subtract(f.getTotalHaber());
                    dto.getDetalleGastos().add(f);
                    dto.setTotalGastos(dto.getTotalGastos().add(saldo.max(BigDecimal.ZERO)));
                }
                default -> { /* ACTIVO, PASIVO, PATRIMONIO — no forman parte del E/R */ }
            }
        });

        dto.setUtilidadBruta(dto.getTotalIngresos().subtract(dto.getTotalCostos()));
        dto.setUtilidadNeta(dto.getUtilidadBruta().subtract(dto.getTotalGastos()));
        return dto;
    }

    // ── Exportaciones Excel ───────────────────────────────────────────────────

    @Override
    public byte[] exportarCatalogoExcel(Long empresaId) throws IOException {
        List<Cuenta> cuentas = cuentaService.listarPorEmpresa(empresaId);

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Catálogo de Cuentas");

            CellStyle hdrStyle  = crearEstiloEncabezado(wb);
            CellStyle grpStyle  = crearEstiloGrupo(wb);
            CellStyle datStyle  = crearEstiloDato(wb);

            String[] hdrs = {"Código", "Nombre de Cuenta", "Tipo", "Naturaleza", "Nivel"};
            crearFilaEncabezado(sheet.createRow(0), hdrs, hdrStyle);

            int fila = 1;
            for (Cuenta c : cuentas) {
                Row row = sheet.createRow(fila++);
                CellStyle st = c.isEsCuentaMayor() ? grpStyle : datStyle;
                celda(row, 0, c.getCodigo(),          st);
                celda(row, 1, c.getNombre(),           st);
                celda(row, 2, c.getTipo().name(),      st);
                celda(row, 3, c.getNaturaleza().name(),st);
                celda(row, 4, String.valueOf(c.getNivel()), st);
            }
            autoSize(sheet, hdrs.length);
            return escribir(wb);
        }
    }

    @Override
    public byte[] exportarLibroDiarioExcel(Long empresaId, LocalDate inicio, LocalDate fin) throws IOException {
        List<AsientoContable> partidas = obtenerLibroDiario(empresaId, inicio, fin);

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Libro Diario");

            CellStyle hdrStyle  = crearEstiloEncabezado(wb);
            CellStyle datStyle  = crearEstiloDato(wb);
            CellStyle monStyle  = crearEstiloMoneda(wb);
            CellStyle subStyle  = crearEstiloSubtotal(wb);

            String[] hdrs = {"N° Póliza", "Fecha", "Referencia", "Tipo", "Glosa",
                             "Código Cuenta", "Nombre Cuenta", "Descripción Línea", "DEBE", "HABER"};
            crearFilaEncabezado(sheet.createRow(0), hdrs, hdrStyle);

            int fila = 1;
            BigDecimal sumaDebe = BigDecimal.ZERO, sumaHaber = BigDecimal.ZERO;

            for (AsientoContable p : partidas) {
                for (DetalleAsiento d : p.getDetalles()) {
                    Row row = sheet.createRow(fila++);
                    celda(row, 0, p.getNumeroPartida() != null ? p.getNumeroPartida() : "#" + p.getNumero(), datStyle);
                    celda(row, 1, p.getFecha().format(FMT), datStyle);
                    celda(row, 2, p.getReferencia() != null ? p.getReferencia() : "", datStyle);
                    celda(row, 3, p.getTipoPoliza() != null ? p.getTipoPoliza().getEtiqueta() : "", datStyle);
                    celda(row, 4, p.getDescripcion(), datStyle);
                    celda(row, 5, d.getCodigoCuenta() != null ? d.getCodigoCuenta() : "", datStyle);
                    celda(row, 6, d.getNombreCuenta() != null ? d.getNombreCuenta() : "", datStyle);
                    celda(row, 7, d.getDescripcion() != null  ? d.getDescripcion()  : "", datStyle);

                    BigDecimal debe  = d.getDebe()  != null ? d.getDebe()  : BigDecimal.ZERO;
                    BigDecimal haber = d.getHaber() != null ? d.getHaber() : BigDecimal.ZERO;
                    celdaNum(row, 8,  debe.doubleValue(),  monStyle);
                    celdaNum(row, 9, haber.doubleValue(), monStyle);

                    sumaDebe  = sumaDebe.add(debe);
                    sumaHaber = sumaHaber.add(haber);
                }
            }

            // Fila de totales
            Row tot = sheet.createRow(fila);
            celda(tot, 7, "TOTALES:", subStyle);
            celdaNum(tot, 8, sumaDebe.doubleValue(),  subStyle);
            celdaNum(tot, 9, sumaHaber.doubleValue(), subStyle);

            autoSize(sheet, hdrs.length);
            return escribir(wb);
        }
    }

    @Override
    public byte[] exportarBalanzaExcel(Long empresaId, LocalDate inicio, LocalDate fin) throws IOException {
        List<FilaBalanzaDTO> filas = obtenerBalanza(empresaId, inicio, fin);

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Balanza de Comprobación");

            CellStyle hdrStyle  = crearEstiloEncabezado(wb);
            CellStyle datStyle  = crearEstiloDato(wb);
            CellStyle monStyle  = crearEstiloMoneda(wb);
            CellStyle subStyle  = crearEstiloSubtotal(wb);

            String[] hdrs = {"Código", "Nombre", "Tipo",
                             "Total DEBE", "Total HABER",
                             "Saldo Deudor", "Saldo Acreedor"};
            crearFilaEncabezado(sheet.createRow(0), hdrs, hdrStyle);

            int fila = 1;
            BigDecimal sDebe = BigDecimal.ZERO, sHaber = BigDecimal.ZERO,
                       sDeu  = BigDecimal.ZERO, sAcr   = BigDecimal.ZERO;

            for (FilaBalanzaDTO f : filas) {
                Row row = sheet.createRow(fila++);
                celda(row, 0, f.getCodigo(),       datStyle);
                celda(row, 1, f.getNombre(),        datStyle);
                celda(row, 2, f.getTipo().name(),   datStyle);
                celdaNum(row, 3, f.getTotalDebe().doubleValue(),     monStyle);
                celdaNum(row, 4, f.getTotalHaber().doubleValue(),    monStyle);
                celdaNum(row, 5, f.getSaldoDeudor().doubleValue(),   monStyle);
                celdaNum(row, 6, f.getSaldoAcreedor().doubleValue(), monStyle);

                sDebe  = sDebe.add(f.getTotalDebe());
                sHaber = sHaber.add(f.getTotalHaber());
                sDeu   = sDeu.add(f.getSaldoDeudor());
                sAcr   = sAcr.add(f.getSaldoAcreedor());
            }

            Row tot = sheet.createRow(fila);
            celda(tot, 1, "TOTALES:", subStyle);
            celdaNum(tot, 3, sDebe.doubleValue(),  subStyle);
            celdaNum(tot, 4, sHaber.doubleValue(), subStyle);
            celdaNum(tot, 5, sDeu.doubleValue(),   subStyle);
            celdaNum(tot, 6, sAcr.doubleValue(),   subStyle);

            autoSize(sheet, hdrs.length);
            return escribir(wb);
        }
    }

    // ── Helpers Apache POI ────────────────────────────────────────────────────

    private CellStyle crearEstiloEncabezado(XSSFWorkbook wb) {
        XSSFCellStyle st = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setBold(true);
        f.setColor(IndexedColors.WHITE.getIndex());
        f.setFontHeightInPoints((short) 11);
        st.setFont(f);
        st.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        st.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        st.setAlignment(HorizontalAlignment.CENTER);
        st.setBorderBottom(BorderStyle.THIN);
        st.setBorderTop(BorderStyle.THIN);
        return st;
    }

    private CellStyle crearEstiloGrupo(XSSFWorkbook wb) {
        XSSFCellStyle st = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setBold(true);
        f.setFontHeightInPoints((short) 10);
        st.setFont(f);
        st.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex());
        st.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        st.setBorderBottom(BorderStyle.THIN);
        return st;
    }

    private CellStyle crearEstiloDato(XSSFWorkbook wb) {
        XSSFCellStyle st = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setFontHeightInPoints((short) 10);
        st.setFont(f);
        st.setBorderBottom(BorderStyle.HAIR);
        return st;
    }

    private CellStyle crearEstiloMoneda(XSSFWorkbook wb) {
        XSSFCellStyle st = wb.createCellStyle();
        st.cloneStyleFrom(crearEstiloDato(wb));
        DataFormat fmt = wb.createDataFormat();
        st.setDataFormat(fmt.getFormat("#,##0.00"));
        st.setAlignment(HorizontalAlignment.RIGHT);
        return st;
    }

    private CellStyle crearEstiloSubtotal(XSSFWorkbook wb) {
        XSSFCellStyle st = wb.createCellStyle();
        XSSFFont f = wb.createFont();
        f.setBold(true);
        f.setFontHeightInPoints((short) 10);
        st.setFont(f);
        DataFormat fmt = wb.createDataFormat();
        st.setDataFormat(fmt.getFormat("#,##0.00"));
        st.setAlignment(HorizontalAlignment.RIGHT);
        st.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
        st.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        st.setBorderTop(BorderStyle.MEDIUM);
        return st;
    }

    private void crearFilaEncabezado(Row row, String[] hdrs, CellStyle st) {
        row.setHeightInPoints(16);
        for (int i = 0; i < hdrs.length; i++) {
            Cell c = row.createCell(i);
            c.setCellValue(hdrs[i]);
            c.setCellStyle(st);
        }
    }

    private void celda(Row row, int col, String val, CellStyle st) {
        Cell c = row.createCell(col);
        c.setCellValue(val != null ? val : "");
        c.setCellStyle(st);
    }

    private void celdaNum(Row row, int col, double val, CellStyle st) {
        Cell c = row.createCell(col);
        c.setCellValue(val);
        c.setCellStyle(st);
    }

    private void autoSize(XSSFSheet sheet, int cols) {
        for (int i = 0; i < cols; i++) {
            sheet.autoSizeColumn(i);
            int w = sheet.getColumnWidth(i);
            if (w < 3000) sheet.setColumnWidth(i, 3000);
            if (w > 15000) sheet.setColumnWidth(i, 15000);
        }
    }

    private byte[] escribir(XSSFWorkbook wb) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        wb.write(out);
        return out.toByteArray();
    }
}
