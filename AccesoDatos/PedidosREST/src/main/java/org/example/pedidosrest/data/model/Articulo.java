package org.example.pedidosrest.data.model;

public record Articulo(
        int id,
        String nombre,
        int cantidad,
        Double precioUnidad
) {
}
