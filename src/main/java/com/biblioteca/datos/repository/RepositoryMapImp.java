package com.biblioteca.datos.repository;

import com.biblioteca.datos.clases.stringID;

import java.util.*;

public class RepositoryMapImp<T extends stringID> implements IRepository<T> {

    private final HashMap<String, T> storage = new HashMap<>();

    @Override
    public T save(T entity){
        storage.put(entity.getStringID(), entity);
        return entity;
    }

    @Override
    public T update(T entity){
        if(!storage.containsKey(entity.getStringID())) throw new NoSuchElementException();
        storage.put(entity.getStringID(), entity);
        return entity;
    }

    @Override
    public Optional<T> findElement(T entity){
        return Optional.ofNullable(storage.get(entity.getStringID()));
    }

    @Override
    public void deleteElement(T entity){
        if(!storage.containsKey(entity.getStringID())) throw new NoSuchElementException();
        storage.remove(entity.getStringID());
    }

    @Override
    public List<T> findAll(){
        return new ArrayList<>(storage.values());
    }

    @Override
    public void updateAll(Collection<T> repo){
        storage.clear();
        for(T entity : repo) storage.put(entity.getStringID(), entity);
    }
}
