package com.biblioteca.datos.repository;

import com.biblioteca.datos.clases.Ventas;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public interface IRepository<T> {

    T save(T entity);
    T update(T entity);
    Optional<T> findElement(T entity);
    void deleteElement(T entity);
    List<T> findAll();
    void updateAll(Collection<T> entity);
}
