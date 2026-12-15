package cl.duoc.gym.dao;

import cl.duoc.gym.model.Membresia;

import java.util.List;

public interface MembresiaDAO {
    List<Membresia> obtenerTodos() throws PersistenciaException;

    void insertar(Membresia membresia) throws PersistenciaException;

    void actualizar(Membresia membresia) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;


}