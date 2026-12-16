package org.example.springrestrecetas.data.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recetas")
public class RecetaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    @OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("numero ASC")
    private List<PasoEntity> pasos = new ArrayList<>();

    @OneToMany(mappedBy = "receta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<IngredienteEntity> ingredientes = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "receta_etiquetas", joinColumns = @JoinColumn(name = "receta_id"))
    @Column(name = "etiqueta", nullable = false, length = 40)
    private List<String> etiquetas = new ArrayList<>();

    protected RecetaEntity() {
    }

    public RecetaEntity(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
    }

    public void addPaso(PasoEntity paso) {
        pasos.add(paso);
        paso.setReceta(this);
    }

    public void addIngrediente(IngredienteEntity ingrediente) {
        ingredientes.add(ingrediente);
        ingrediente.setReceta(this);
    }

    public void replaceContenido(
            String titulo,
            String descripcion,
            List<PasoEntity> nuevosPasos,
            List<IngredienteEntity> nuevosIngredientes,
            List<String> nuevasEtiquetas
    ) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        pasos.clear();
        nuevosPasos.forEach(this::addPaso);
        ingredientes.clear();
        nuevosIngredientes.forEach(this::addIngrediente);
        etiquetas.clear();
        etiquetas.addAll(nuevasEtiquetas);
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public List<PasoEntity> getPasos() { return pasos; }
    public List<IngredienteEntity> getIngredientes() { return ingredientes; }
    public List<String> getEtiquetas() { return etiquetas; }
}
