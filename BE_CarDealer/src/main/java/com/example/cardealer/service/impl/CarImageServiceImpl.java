package com.example.cardealer.service.impl;

import com.example.cardealer.model.CarImage;
import com.example.cardealer.repository.CarImageRepository;
import com.example.cardealer.service.CarImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarImageServiceImpl extends BaseServiceImpl<CarImage, Long, CarImageRepository> implements CarImageService {

    @Autowired
    private CarImageRepository carImageRepository;

    @Override
    public List<CarImage> findByCarId(Long carId) {
        return carImageRepository.findByCarId(carId);
    }

    @Override
    public void deleteAllByCarId(Long carId) {
        carImageRepository.deleteAllByCarId(carId);
    }
}
