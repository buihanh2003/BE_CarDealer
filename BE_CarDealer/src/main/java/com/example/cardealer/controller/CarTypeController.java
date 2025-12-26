package com.example.cardealer.controller; // Khai báo package controller

import com.example.cardealer.model.CarType; // Entity loại xe
import com.example.cardealer.model.Car; // Entity xe
import com.example.cardealer.model.CarImage; // (Import dư thừa – không dùng trong controller này)
import com.example.cardealer.model.dto.CarGetAllDTO; // (Import dư thừa – không dùng)
import com.example.cardealer.model.dto.CarResponseSaveDTO; // (Import dư thừa – không dùng)
import com.example.cardealer.model.dto.CarTypeGetAllDTO; // DTO trả về thông tin loại xe
import com.example.cardealer.service.CarService; // Service xử lý xe
import com.example.cardealer.service.CarTypeService; // Service xử lý loại xe
import com.fasterxml.jackson.databind.ObjectMapper; // (Import dư thừa – không dùng)
import org.springframework.beans.factory.annotation.Autowired; // Annotation để inject dependency
import org.springframework.http.ResponseEntity; // Trả về HTTP response
import org.springframework.transaction.annotation.Transactional; // Annotation dùng để đảm bảo transactional (ở đây không dùng)
import org.springframework.web.bind.annotation.*; // Annotation REST controller
import org.springframework.web.multipart.MultipartFile; // (Import dư thừa – không dùng)

import java.io.IOException; // (Import dư thừa – không dùng)
import java.util.ArrayList; // Danh sách động
import java.util.List; // Interface danh sách
import java.util.stream.Collectors; // (Import dư thừa – không dùng)

@RestController // Đánh dấu đây là một RESTful controller
@RequestMapping("/api/carType") // Mọi API trong controller này sẽ bắt đầu với /api/carType
public class CarTypeController {

    @Autowired
    private CarTypeService carTypeService; // Inject service xử lý CarType

    @Autowired
    private CarService carService; // Inject service xử lý Car

    @GetMapping // GET /api/carType
    public List<CarTypeGetAllDTO> getAll() {
        List<CarTypeGetAllDTO> carTypes = new ArrayList<>(); // Tạo danh sách DTO để trả về
        carTypeService.findAll().forEach(carType -> { // Duyệt qua tất cả CarType từ service
            carTypes.add(new CarTypeGetAllDTO(carType.getId(), carType.getName())); // Chuyển sang DTO và thêm vào danh sách
        });
        return carTypes; // Trả danh sách các loại xe
    }

    @GetMapping("/{id}") // GET /api/carType/{id}
    public CarTypeGetAllDTO getCarTypeById(@PathVariable Long id) {
        CarType carType = carTypeService.findById(id).orElse(null); // Tìm loại xe theo ID
        carTypeService.save(carType); // Lưu lại (dòng này không cần thiết nếu không sửa gì)
        return new CarTypeGetAllDTO(carType.getId(), carType.getName()); // Trả về DTO
    }

    @PostMapping // POST /api/carType
    public ResponseEntity<?> addCarType(@RequestParam String name) {
        CarType carType = CarType.builder() // Tạo đối tượng CarType từ tên được truyền
                .name(name)
                .build();
        CarType savedCarType = carTypeService.save(carType); // Lưu vào database
        return ResponseEntity.ok(new CarTypeGetAllDTO(savedCarType.getId(), savedCarType.getName())); // Trả về DTO đã lưu
    }

    @DeleteMapping("/{id}") // DELETE /api/carType/{id}
    public ResponseEntity<?> deleteCarType(@PathVariable Long id) {
        CarType carType = carTypeService.findById(id) // Tìm loại xe theo ID
                .orElseThrow(() -> new RuntimeException("Car type not found with id: " + id)); // Nếu không thấy thì báo lỗi

        List<Car> carsToDelete = carService.findByCarTypeId(id); // Lấy danh sách xe thuộc loại xe cần xóa

        for (Car carToDelete : carsToDelete) { // Duyệt qua từng xe
            Car car = carService.findById(carToDelete.getId()) // Tìm lại từng xe theo ID
                    .orElseThrow(() -> new RuntimeException("Car not found with id: " + carToDelete.getId())); // Nếu không thấy thì báo lỗi
            car.setDeleted(true); // Đánh dấu đã xóa (soft delete)
            carService.save(car); // Cập nhật lại
        }

        carType.setDeleteFlag(true); // Đánh dấu loại xe đã bị xóa (soft delete)
        carTypeService.save(carType); // Cập nhật lại loại xe

        return ResponseEntity.noContent().build(); // Trả về HTTP 204 No Content
    }
}
