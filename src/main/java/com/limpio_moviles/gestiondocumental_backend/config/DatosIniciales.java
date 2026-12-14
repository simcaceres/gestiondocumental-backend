package com.limpio_moviles.gestiondocumental_backend.config;

import com.limpio_moviles.gestiondocumental_backend.model.CategoriaDocumento;
import com.limpio_moviles.gestiondocumental_backend.model.Documento;
import com.limpio_moviles.gestiondocumental_backend.model.EstadoDocumento;
import com.limpio_moviles.gestiondocumental_backend.service.DocumentoService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Carga de datos iniciales de ejemplo.
 *
 * <p>Es idempotente: solo inserta los documentos cuando la tabla está vacía,
 * de modo que reiniciar la aplicación no duplica registros.</p>
 *
 * <p>Los datos replican el mock del frontend (tools/mock_api/documentos.json)
 * para que el backend exponga el mismo conjunto de ejemplo.</p>
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final DocumentoService documentoService;

    public DatosIniciales(DocumentoService documentoService) {
        this.documentoService = documentoService;
    }

    @Override
    public void run(String... args) {
        if (documentoService.listarDocumentos().isEmpty()) {
            // 1. Contrato de trabajo 2026 (Ana Pérez)
            documentoService.guardarDocumento(new Documento(
                    null, 1L, "Ana Pérez", CategoriaDocumento.CONTRATO,
                    "Contrato de trabajo 2026", EstadoDocumento.VIGENTE, 1,
                    "2026-12-31", "Atención Primaria", "contrato_ana_perez_2026.pdf"));

            // 2. Licencia médica marzo (Ana Pérez)
            documentoService.guardarDocumento(new Documento(
                    null, 1L, "Ana Pérez", CategoriaDocumento.LICENCIA_MEDICA,
                    "Licencia médica marzo", EstadoDocumento.VIGENTE, 1,
                    "2027-03-20", "Atención Primaria", null));

            // 3. Certificado de antigüedad (Bruno Díaz)
            documentoService.guardarDocumento(new Documento(
                    null, 2L, "Bruno Díaz", CategoriaDocumento.CERTIFICADO,
                    "Certificado de antigüedad", EstadoDocumento.APROBADO, 2,
                    null, "Atención Primaria", "certificado_antiguedad_bruno_diaz.pdf"));

            // 4. Solicitud de permiso administrativo (Carla Soto)
            documentoService.guardarDocumento(new Documento(
                    null, 3L, "Carla Soto", CategoriaDocumento.PERMISO,
                    "Solicitud de permiso administrativo", EstadoDocumento.PENDIENTE_REVISION, 1,
                    null, "Recursos Humanos", null));

            // 5. Antecedente personal reservado (Ana Pérez)
            documentoService.guardarDocumento(new Documento(
                    null, 1L, "Ana Pérez", CategoriaDocumento.ANTECEDENTE_SENSIBLE,
                    "Antecedente personal reservado", EstadoDocumento.VIGENTE, 1,
                    null, "Atención Primaria", null));

            // 6. Reporte de cumplimiento documental Q1 (Gabriela Paz)
            documentoService.guardarDocumento(new Documento(
                    null, 7L, "Gabriela Paz", CategoriaDocumento.REPORTE,
                    "Reporte de cumplimiento documental Q1", EstadoDocumento.VIGENTE, 1,
                    null, "Hospital Base", "reporte_cumplimiento_q1.pdf"));
        }
    }
}
