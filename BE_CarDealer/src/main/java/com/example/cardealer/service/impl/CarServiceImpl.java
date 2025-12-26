package com.example.cardealer.service.impl;

import com.example.cardealer.model.Car;
import com.example.cardealer.model.dto.TopCarTypeDTO;
import com.example.cardealer.repository.CarRepository;
import com.example.cardealer.service.CarService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CarServiceImpl extends BaseServiceImpl<Car, Long, CarRepository> implements CarService {
    private final CarRepository carRepository;

    @Override
    public List<Car> findAll() {
        return carRepository.findAllByIsDeletedIsFalse();
    }

    public CarServiceImpl(CarRepository carRepository) {
        super();
        this.carRepository = carRepository;
    }

    @Override
    public List<Car> findByCarTypeId(Long carTypeId) {
        return carRepository.findByCarTypeIdAndIsDeletedIsFalse(carTypeId);
    }

    @Override
    public List<Car> findByNameContaining(String carName) {
        return carRepository.findByNameContainingAndIsDeletedIsFalse((carName));
    }

    @Override
    public List<Car> findTop4ViewCount() {
        return carRepository.findTop4ByIsDeletedIsFalseOrderByViewCountDesc();
    }

    @Override
    public List<TopCarTypeDTO> findTop3CarTypeBySales() {
        return carRepository.findTop3CarTypeBySales();
    }

    @Override
    public Optional<Car> findById(Long aLong) {
        return carRepository.findByIdAndIsDeletedIsFalse(aLong);
    }
}
