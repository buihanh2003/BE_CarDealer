package com.example.cardealer.repository;

import com.example.cardealer.model.CarImage;

import java.util.List;

public interface CarImageRepository extends BaseRepository<CarImage, Long> {
    List<CarImage> findByCarId(Long carId);
    void deleteAllByCarId(Long carId);
}
