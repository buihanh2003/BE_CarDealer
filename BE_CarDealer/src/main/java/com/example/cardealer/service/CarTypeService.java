package com.example.cardealer.service;

import com.example.cardealer.model.Car;
import com.example.cardealer.model.CarType;
import org.springframework.stereotype.Service;

import java.util.List;

public interface CarTypeService extends BaseService<CarType, Long>{
    List<CarType> findByNameContaining(String carName);



}
