package com.LibraryLendingSystem.repository;

import java.util.*;

public abstract class InMemoryCrudStore<T extends Identifiable<Long>> implements CrudStore<T, Long> {
    protected final Map<Long, T> store = new LinkedHashMap<>();
    private long nextId = 1;
    @Override
    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }
    @Override
    public Optional<T> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }
    @Override
    public T save(T entity) {
        if (entity.getId() == null) {
            entity.setId(nextId++);
        } else if (entity.getId() >= nextId) {
            nextId = entity.getId() + 1;
        }
        store.put(entity.getId(), entity);
        return entity;
    }
    @Override
    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }
}