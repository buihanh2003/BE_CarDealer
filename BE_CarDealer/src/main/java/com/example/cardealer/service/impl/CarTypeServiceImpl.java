package com.example.cardealer.service.impl;


import com.example.cardealer.model.Car;
import com.example.cardealer.model.CarType;
import com.example.cardealer.repository.CarRepository;
import com.example.cardealer.repository.CarTypeRepository;
import com.example.cardealer.service.CarTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


@Service


public class CarTypeServiceImpl extends BaseServiceImpl<CarType, Long , CarTypeRepository> implements CarTypeService {

    @Autowired
    private final CarTypeRepository carTypeRepository;


    public CarTypeServiceImpl(CarTypeRepository carTypeRepository) {
        super();
        this.carTypeRepository = carTypeRepository;
    }


    @Override
    public List<CarType> findByNameContaining(String carName) {
        return carTypeRepository.findByNameContainingAndDeleteFlag(carName, false);
    }

    @Override
    public Optional<CarType> findById(Long aLong) {
        return carTypeRepository.findByIdAndDeleteFlag(aLong, false);
    }

    @Override
    public List<CarType> findAll() {
        return carTypeRepository.findAllByDeleteFlag(false);
    }
}


