package com.example.cardealer.service;

import com.example.cardealer.model.Account;
import com.example.cardealer.model.CarImage;

import java.util.List;

public interface CarImageService extends BaseService<CarImage, Long>{
    List<CarImage> findByCarId(Long carId);
    void deleteAllByCarId(Long carId);
}
