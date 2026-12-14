package com.limpio_moviles.gestiondocumental_backend.service;

import com.limpio_moviles.gestiondocumental_backend.exception.DocumentoNoEncontradoException;
import com.limpio_moviles.gestiondocumental_backend.model.CategoriaDocumento;
import com.limpio_moviles.gestiondocumental_backend.model.Documento;
import com.limpio_moviles.gestiondocumental_backend.model.EstadoDocumento;
import com.limpio_moviles.gestiondocumental_backend.repository.DocumentoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentoService {
    private final DocumentoRepository documentoRepository;

    public DocumentoService(DocumentoRepository documentoRepository) {
        this.documentoRepository = documentoRepository;
    }

    public List<Documento> listarDocumentos() {
        return documentoRepository.findAll();
    }

    public Documento obtenerPorId(Long id) {
        return documentoRepository.findById(id)
                .orElseThrow(() -> new DocumentoNoEncontradoException("Documento no encontrado con id: " + id));
    }

    public Documento guardarDocumento(Documento documento) {
        if (documento.getTitulo() == null || documento.getTitulo().isBlank()) {
            throw new IllegalArgumentException("El titulo del documento no puede estar vacio.");
        }
        if (documento.getPropietario() == null || documento.getPropietario().isBlank()) {
            throw new IllegalArgumentException("El propietario del documento no puede estar vacio.");
        }
        if (documento.getCategoria() == null) {
            throw new IllegalArgumentException("La categoria del documento es obligatoria.");
        }
        if (documento.getEstado() == null) {
            documento.setEstado(EstadoDocumento.PENDIENTE_REVISION);
        }
        if (documento.getVersionActual() == null || documento.getVersionActual() <= 0) {
            documento.setVersionActual(1);
        }
        return documentoRepository.save(documento);
    }

    public List<Documento> listarPorUsuario(Long usuarioId) {
        return documentoRepository.findByUsuarioId(usuarioId);
    }

    public List<Documento> listarPorEstado(EstadoDocumento estado) {
        return documentoRepository.findByEstado(estado);
    }

    public List<Documento> listarPorCategoria(CategoriaDocumento categoria) {
        return documentoRepository.findByCategoria(categoria);
    }


}
