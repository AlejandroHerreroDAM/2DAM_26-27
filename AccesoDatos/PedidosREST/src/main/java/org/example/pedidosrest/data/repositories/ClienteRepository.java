package org.example.pedidosrest.data.repositories;

import org.example.pedidosrest.data.model.Cliente;
import org.example.pedidosrest.data.model.Direccion;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ClienteRepository {

    private final List<Cliente> clientes;


    public ClienteRepository(List<Cliente> clientes) {
        this.clientes = new ArrayList<>();

        clientes.add(new Cliente(1,"Pepe",new Direccion("Gran Vía", 12),"pepe@gmail.com","123","pelotas", false ));
        clientes.add(new Cliente(2,"Javi",new Direccion("Covivar", 2),"javi@gmail.com","321","pelotas", false ));
        clientes.add(new Cliente(3,"Alex",new Direccion("Alcalde", 9),"alex@gmail.com","777","pelotas", false ));
    }

    public List<Cliente> getAll(){
        return new ArrayList<>(clientes);
    }

    public Optional<Cliente> getById(int id){
        return clientes.stream().filter(cliente -> cliente.id()==id).findFirst();
    }

    public Cliente addCliente(Cliente cliente){
        clientes.add(cliente);
        return cliente;
    }

    public Optional<Cliente> updateCliente(int id, Cliente cliente){
        Cliente clienteActualizado = cliente;

        clientes.stream().filter(c -> c.id()==id).findFirst().ifPresent(clienteSel -> clienteSel = clienteActualizado);

        return Optional.ofNullable(clienteActualizado);
    }

    public boolean delete(int id) {

        return clientes.removeIf(cliente -> cliente.id() == id);
    }
}
