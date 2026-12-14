package com.limpio_moviles.gestiondocumental_backend.model;

public enum EstadoDocumento {
    VIGENTE("Vigente"),
    PENDIENTE_REVISION("Pendiente de revisión"),
    APROBADO("Aprobado"),
    RECHAZADO("Rechazado"),
    ARCHIVADO("Archivado");

    private final String etiqueta;

    EstadoDocumento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
