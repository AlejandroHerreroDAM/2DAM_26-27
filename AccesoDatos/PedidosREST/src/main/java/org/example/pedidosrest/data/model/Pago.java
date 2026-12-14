package org.example.pedidosrest.data.model;

public record Pago(
        Double importe,
        MetodoPago metodoPago
) {

    enum MetodoPago {
        TARJETA_CREDITO,
        PAYPAL,
        TRANSFERENCIA_BANCARIA
    }

}
