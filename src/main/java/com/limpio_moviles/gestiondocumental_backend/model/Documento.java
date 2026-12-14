package com.limpio_moviles.gestiondocumental_backend.model;

import jakarta.persistence.*;

@Entity
@Table(name="documentos")
public class Documento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long usuarioId;

    @Column(nullable = false)
    private String propietario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaDocumento categoria;

    @Column(nullable = false)
    private String titulo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoDocumento estado;

    @Column(nullable = false)
    private Integer versionActual;

    private String fechaVencimiento;

    @Column(nullable = false)
    private String dependencia;

    private String archivoNombre;

    public Documento() {
    }

    public Documento(
            Long id,
            Long usuarioId,
            String propietario,
            CategoriaDocumento categoria,
            String titulo,
            EstadoDocumento estado,
            Integer versionActual,
            String fechaVencimiento,
            String dependencia,
            String archivoNombre
    ) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.propietario = propietario;
        this.categoria = categoria;
        this.titulo = titulo;
        this.estado = estado;
        this.versionActual = versionActual;
        this.fechaVencimiento = fechaVencimiento;
        this.dependencia = dependencia;
        this.archivoNombre = archivoNombre;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public String getPropietario() { return propietario; }
    public void setPropietario(String propietario) { this.propietario = propietario; }

    public CategoriaDocumento getCategoria() { return categoria; }
    public void setCategoria(CategoriaDocumento categoria) { this.categoria = categoria; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public EstadoDocumento getEstado() { return estado; }
    public void setEstado(EstadoDocumento estado) { this.estado = estado; }

    public Integer getVersionActual() { return versionActual; }
    public void setVersionActual(Integer versionActual) { this.versionActual = versionActual; }

    public String getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(String fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public String getDependencia() { return dependencia; }
    public void setDependencia(String dependencia) { this.dependencia = dependencia; }

    public String getArchivoNombre() { return archivoNombre; }
    public void setArchivoNombre(String archivoNombre) { this.archivoNombre = archivoNombre; }
}
