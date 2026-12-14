package org.example.pedidosrest.data.model;

import lombok.With;

@With
public record Cliente(
        int id,
        String nombre,
        Direccion direccion,
        String email,
        String password,
        String codigoActivacion,
        Boolean activado
) {

    public Cliente(int id, String nombre, Direccion direccion, String email, String password, String codigoActivacion, Boolean activado) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.email = email;
        this.password = password;
        this.codigoActivacion = codigoActivacion;
        this.activado = false;
    }
}
