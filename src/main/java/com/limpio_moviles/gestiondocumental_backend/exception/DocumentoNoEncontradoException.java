package com.limpio_moviles.gestiondocumental_backend.exception;

/**
 * Se lanza cuando se solicita un documento que no existe en el repositorio.
 */
public class DocumentoNoEncontradoException extends RuntimeException {

    public DocumentoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
