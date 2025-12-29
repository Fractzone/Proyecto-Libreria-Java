package com.biblioteca.datos.repository;

import com.biblioteca.datos.clases.Ventas;

import java.util.*;

public class RepositoryListImp implements IRepository<Ventas> {

    private final List<Ventas> storage = new ArrayList<>();

    @Override
    public Ventas save(Ventas venta){
        storage.add(venta);
        return venta;
    }

    @Override
    public Ventas update(Ventas venta){
        return venta;
    }

    @Override
    public Optional<Ventas> findElement(Ventas venta){
        return Optional.ofNullable(venta);
    }

    @Override
    public void deleteElement(Ventas venta){
        storage.remove(venta);
    }

    @Override
    public List<Ventas> findAll(){
        return storage;
    }

    @Override
    public void updateAll(Collection<Ventas> repo){
        storage.clear();
        storage.addAll(repo);
    }

}
