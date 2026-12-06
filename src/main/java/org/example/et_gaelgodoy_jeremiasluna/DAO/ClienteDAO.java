package org.example.et_gaelgodoy_jeremiasluna.dao;

import org.example.et_gaelgodoy_jeremiasluna.bbdd.PersistenciaException;
import org.example.et_gaelgodoy_jeremiasluna.MODEL.Cliente;

import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;
}
