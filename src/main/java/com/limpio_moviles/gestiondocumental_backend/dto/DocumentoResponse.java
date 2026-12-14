package com.limpio_moviles.gestiondocumental_backend.dto;

public record DocumentoResponse(
        Long id,
        Long usuarioId,
        String propietario,
        String categoria,
        String titulo,
        String estado,
        Integer versionActual,
        String fechaVencimiento,
        String dependencia,
        String archivoNombre
) {
}
