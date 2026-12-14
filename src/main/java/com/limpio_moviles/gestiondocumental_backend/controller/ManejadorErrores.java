package com.limpio_moviles.gestiondocumental_backend.controller;

import com.limpio_moviles.gestiondocumental_backend.exception.DocumentoNoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Manejo global de errores de la API. Devuelve siempre un cuerpo JSON
 * con la forma {"mensaje": "..."} sin exponer detalles internos.
 */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(DocumentoNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> manejarDocumentoNoEncontrado(DocumentoNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(cuerpoMensaje(ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarArgumentoInvalido(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cuerpoMensaje(ex.getMessage()));
    }

    private Map<String, String> cuerpoMensaje(String mensaje) {
        Map<String, String> cuerpo = new HashMap<>();
        cuerpo.put("mensaje", mensaje);
        return cuerpo;
    }
}
