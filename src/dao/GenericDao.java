package dao;

import java.sql.Connection;
import java.util.List;

public interface GenericDao<T> {
    void crear(T entidad, Connection conn) throws Exception;
    T leer(long id) throws Exception;
    List<T> leerTodos() throws Exception;
    void actualizar(T entidad, Connection conn) throws Exception;
    void eliminar(long id, Connection conn) throws Exception; // baja lógica
}
