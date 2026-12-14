package com.limpio_moviles.gestiondocumental_backend.model;

public enum CategoriaDocumento {
    CONTRATO("Contrato y anexos"),
    CERTIFICADO("Certificado laboral"),
    PERMISO("Solicitud de permiso"),
    LICENCIA_MEDICA("Licencia médica"),
    ANTECEDENTE_SENSIBLE("Antecedente sensible"),
    REPORTE("Reporte institucional");

    private final String etiqueta;

    CategoriaDocumento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
