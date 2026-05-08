package com.victorgym.sistemacontable.model.enums;

public enum TipoPoliza {
    INGRESO("Ingreso"),
    EGRESO("Egreso"),
    DIARIO("Diario"),
    AJUSTE("Ajuste"),
    NOTA_BANCARIA("Nota Bancaria"),
    COSTO("Costo"),
    APERTURA("Apertura de Libros"),
    CIERRE("Cierre de Ejercicio");

    private final String etiqueta;

    TipoPoliza(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}