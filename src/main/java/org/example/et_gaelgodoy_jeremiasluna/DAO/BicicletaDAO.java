package org.example.et_gaelgodoy_jeremiasluna.DAO;

import org.example.et_gaelgodoy_jeremiasluna.bbdd.PersistenciaException;
import org.example.et_gaelgodoy_jeremiasluna.MODEL.Bicicleta;

import java.util.List;

public interface BicicletaDAO {

    List<Bicicleta> obtenerTodos() throws PersistenciaException;

    void insertar(Bicicleta bicicleta) throws PersistenciaException;

    void actualizar(Bicicleta bicicleta) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
