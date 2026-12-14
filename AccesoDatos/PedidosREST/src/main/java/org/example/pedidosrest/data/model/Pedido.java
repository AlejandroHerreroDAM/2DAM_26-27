package org.example.pedidosrest.data.model;

import java.time.LocalDate;

public record Pedido(
        int id,
        LocalDate fecha,
        Articulo[] atriculos
) {
}
