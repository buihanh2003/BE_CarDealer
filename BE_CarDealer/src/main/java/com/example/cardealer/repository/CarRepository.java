package com.example.cardealer.repository;

import com.example.cardealer.model.Car;
import com.example.cardealer.model.dto.TopCarTypeDTO;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarRepository extends BaseRepository<Car, Long> {
    List<Car> findByCarTypeIdAndIsDeletedIsFalse(Long carTypeId);
    List<Car> findByNameContainingAndIsDeletedIsFalse(String carName);
    Optional<Car> findByIdAndIsDeletedIsFalse(Long id);
    List<Car> findAllByIsDeletedIsFalse();
    List<Car> findTop4ByIsDeletedIsFalseOrderByViewCountDesc();
    @Query(value = """
    SELECT TOP 3 ct.name AS brandName, SUM(oi.quantity) AS totalSold
    FROM order_item oi
    JOIN car c ON oi.car_id = c.id
    JOIN car_type ct ON c.car_type_id = ct.id
    JOIN orders o ON oi.order_id = o.id
    WHERE o.order_status = 'COMPLETED'
    GROUP BY ct.name
    ORDER BY totalSold DESC
    """, nativeQuery = true)
    List<TopCarTypeDTO> findTop3CarTypeBySales();
}
