package com.limpio_moviles.gestiondocumental_backend.repository;

import com.limpio_moviles.gestiondocumental_backend.model.CategoriaDocumento;
import com.limpio_moviles.gestiondocumental_backend.model.Documento;
import com.limpio_moviles.gestiondocumental_backend.model.EstadoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentoRepository extends JpaRepository<Documento, Long> {

    List<Documento> findByUsuarioId(Long usuarioId);

    List<Documento> findByEstado(EstadoDocumento estado);

    List<Documento> findByCategoria(CategoriaDocumento categoria);

}
