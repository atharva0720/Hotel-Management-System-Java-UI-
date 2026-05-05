package hotel.service;

import java.util.List;

/**
 * Generic CRUD interface – demonstrates Interface concept.
 * All service classes implement this interface.
 *
 * @param <T>  Entity type (Guest, Room, Booking …)
 */
public interface Manageable<T> {
    void   add(T entity)    throws Exception;
    void   update(T entity) throws Exception;
    void   delete(int id)   throws Exception;
    T      findById(int id) throws Exception;
    List<T> findAll()       throws Exception;
}
