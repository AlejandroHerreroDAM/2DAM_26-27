package org.example.pedidosrest.ui.config.controllers;

import org.example.pedidosrest.data.repositories.ClienteRepository;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/rest/personas")
public class RestPersonas {

    private final ClienteRepository clienteRepository;



}
