package org.example.springrestrecetas.data.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "receta_ingredientes")
public class IngredienteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String cantidad;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private RecetaEntity receta;

    protected IngredienteEntity() {
    }

    public IngredienteEntity(String nombre, String cantidad) {
        this.nombre = nombre;
        this.cantidad = cantidad;
    }

    public String getNombre() { return nombre; }
    public String getCantidad() { return cantidad; }
    void setReceta(RecetaEntity receta) { this.receta = receta; }
}
