package com.example.cardealer.service.impl;

import com.example.cardealer.model.BaseEntity;
import com.example.cardealer.repository.BaseRepository;
import com.example.cardealer.service.BaseService;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

public class BaseServiceImpl<T extends BaseEntity, ID extends Serializable, R extends BaseRepository<T, ID>> implements BaseService<T, ID> {

    @Autowired
    protected R repository;

    @Override
    public T save(T entity) {
        return repository.save(entity);
    }

    @Override
    public Optional<T> findById(ID id) {
        return repository.findById(id);
    }

    @Override
    public List<T> findAll() {
        return repository.findAll();
    }

    @Override
    public void delete(T entity) {repository.delete(entity); }


    @Override
    public void deleteById(ID id) {
        repository.deleteById(id);
    }
}
