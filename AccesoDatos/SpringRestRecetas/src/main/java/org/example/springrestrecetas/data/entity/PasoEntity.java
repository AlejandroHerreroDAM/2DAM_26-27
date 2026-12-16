package org.example.springrestrecetas.data.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "receta_pasos")
public class PasoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, length = 1000)
    private String instruccion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receta_id", nullable = false)
    private RecetaEntity receta;

    protected PasoEntity() {
    }

    public PasoEntity(Integer numero, String instruccion) {
        this.numero = numero;
        this.instruccion = instruccion;
    }

    public Integer getNumero() { return numero; }
    public String getInstruccion() { return instruccion; }
    void setReceta(RecetaEntity receta) { this.receta = receta; }
}
