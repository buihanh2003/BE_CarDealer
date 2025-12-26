package com.example.cardealer.service;

import com.example.cardealer.model.Car;
import com.example.cardealer.model.dto.TopCarTypeDTO;
import com.example.cardealer.repository.CarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

public interface CarService extends BaseService<Car, Long> {
    List<Car> findByCarTypeId(Long carTypeId);
    List<Car> findByNameContaining(String carName);
    List<Car> findTop4ViewCount();
    List<TopCarTypeDTO> findTop3CarTypeBySales();
}
