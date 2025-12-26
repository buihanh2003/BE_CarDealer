package com.example.cardealer.repository;

import com.example.cardealer.model.Car;
import com.example.cardealer.model.CarType;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;


@Repository
public interface CarTypeRepository extends BaseRepository<CarType, Long> {

    List<CarType> findByNameContainingAndDeleteFlag(String carName, boolean deleteFlag);


    Optional<CarType> findByIdAndDeleteFlag(Long id, boolean deleteFlag);

    List<CarType> findAllByDeleteFlag(boolean deleteFlag);
}


