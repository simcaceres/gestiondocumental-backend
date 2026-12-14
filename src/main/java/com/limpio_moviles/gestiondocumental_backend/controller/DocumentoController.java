package com.limpio_moviles.gestiondocumental_backend.controller;

import com.limpio_moviles.gestiondocumental_backend.model.CategoriaDocumento;
import com.limpio_moviles.gestiondocumental_backend.model.Documento;
import com.limpio_moviles.gestiondocumental_backend.model.EstadoDocumento;
import com.limpio_moviles.gestiondocumental_backend.service.DocumentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/documentos")
public class DocumentoController {
    private final DocumentoService documentoService;

    public DocumentoController(DocumentoService documentoService) {
        this.documentoService = documentoService;
    }

    // GET /documentos -> coincide con @GET("documentos") en Android
    @GetMapping
    public List<Documento> listarDocumentos(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) EstadoDocumento estado,
            @RequestParam(required = false) CategoriaDocumento categoria
    ) {
        if (usuarioId != null) {
            return documentoService.listarPorUsuario(usuarioId);
        }
        if (estado != null) {
            return documentoService.listarPorEstado(estado);
        }
        if (categoria != null) {
            return documentoService.listarPorCategoria(categoria);
        }
        return documentoService.listarDocumentos();
    }

    // GET /documentos/{id}
    @GetMapping("/{id}")
    public Documento obtenerPorId(@PathVariable Long id) {
        return documentoService.obtenerPorId(id);
    }

    // POST /documentos
    @PostMapping
    public ResponseEntity<Documento> crearDocumento(@RequestBody Documento documento) {
        Documento guardado = documentoService.guardarDocumento(documento);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }
}
