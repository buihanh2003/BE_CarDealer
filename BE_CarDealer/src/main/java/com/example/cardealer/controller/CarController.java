package com.example.cardealer.controller; // Khai báo package controller

import com.example.cardealer.enums.DeleteFlag; // (Không dùng - có thể xóa)
import com.example.cardealer.model.Car; // Entity Car
import com.example.cardealer.model.CarImage; // Entity ảnh xe
import com.example.cardealer.model.CarType; // Entity loại xe
import com.example.cardealer.model.dto.CarGetAllDTO; // DTO để trả về danh sách xe
import com.example.cardealer.model.dto.CarResponseSaveDTO; // DTO nhận dữ liệu khi tạo/sửa xe
import com.example.cardealer.model.dto.TopCarTypeDTO;
import com.example.cardealer.service.CarImageService; // Service ảnh xe
import com.example.cardealer.service.CarService; // Service xe
import com.example.cardealer.service.CarTypeService; // Service loại xe
import com.example.cardealer.service.cloudinary.CloudinaryService; // Service cloudinary dùng để upload ảnh
import com.fasterxml.jackson.core.JsonProcessingException; // Xử lý lỗi parse JSON
import com.fasterxml.jackson.databind.ObjectMapper; // Dùng để convert JSON -> object
import org.springframework.beans.factory.annotation.Autowired; // Annotation để inject tự động
import org.springframework.http.ResponseEntity; // Đối tượng để trả về HTTP response
import org.springframework.transaction.annotation.Transactional; // Đảm bảo xử lý transaction
import org.springframework.web.bind.annotation.*; // Các annotation controller
import org.springframework.web.multipart.MultipartFile; // Đối tượng đại diện cho file upload

import java.io.IOException; // Xử lý lỗi IO
import java.util.ArrayList; // Danh sách động
import java.util.List; // Interface danh sách
import java.util.stream.Collectors; // API để chuyển đổi danh sách

@RestController // Đánh dấu class là một RestController
@RequestMapping("/api/cars") // Đường dẫn gốc của các API là /api/cars
//@CrossOrigin(origins = "*") // Cho phép gọi từ frontend (nếu dùng CORS)
public class CarController {

    @Autowired
    private CarService carService; // Inject service xử lý xe

    @Autowired
    private CarTypeService carTypeService; // Inject service loại xe

    @Autowired
    private CloudinaryService cloudinaryService; // Service để upload ảnh lên cloudinary

    @Autowired
    private CarImageService carImageService; // Service xử lý ảnh của xe

    @GetMapping // GET /api/cars?carTypeId=...
    public List<CarGetAllDTO> getAllCars(@RequestParam(required = false) Long carTypeId) {
        List<Car> cars = new ArrayList<>(); // Khởi tạo danh sách xe
        if(carTypeId == null) {
            cars = carService.findAll(); // Lấy tất cả xe nếu không truyền carTypeId
        } else {
            cars = carService.findByCarTypeId(carTypeId); // Nếu có, lấy theo loại xe
        }
        return getCarGetAllDTOS(cars); // Chuyển sang DTO và trả về
    }

    @GetMapping("/{id}") // GET /api/cars/{id}
    public CarGetAllDTO getCarById(@PathVariable Long id) {
        Car car = carService.findById(id).orElse(null); // Tìm xe theo ID
        car.setViewCount(car.getViewCount() + 1); // Tăng số lượt xem
        carService.save(car); // Lưu lại lượt xem
        return new CarGetAllDTO( // Trả về thông tin chi tiết xe
                car.getId(),
                car.getName(),
                car.getDescription(),
                car.getPrice(),
                car.getStock(),
                car.getViewCount(),
                car.getCarType().getId(),
                car.getCarType().getName(),
                car.getCarImages().stream().map(CarImage::getImageUrl).collect(Collectors.toList()) // Danh sách ảnh
        );
    }

    private List<CarGetAllDTO> getCarGetAllDTOS(List<Car> cars) {
        List<CarGetAllDTO> carGetAllDTOs = new ArrayList<>();
        cars.forEach(car -> {
            carGetAllDTOs.add(new CarGetAllDTO(
                    car.getId(),
                    car.getName(),
                    car.getDescription(),
                    car.getPrice(),
                    car.getStock(),
                    car.getViewCount(),
                    car.getCarType().getId(),
                    car.getCarType().getName(),
                    car.getCarImages().stream().map(CarImage::getImageUrl).collect(Collectors.toList())
            ));
        });
        return carGetAllDTOs; // Trả về danh sách DTO
    }

    @GetMapping("/suggest") // GET /api/cars/suggest
    public List<CarGetAllDTO> getCarSuggest() {
        List<Car> cars = carService.findTop4ViewCount(); // Lấy top 4 xe được xem nhiều nhất
        return getCarGetAllDTOS(cars); // Trả về danh sách DTO
    }

    @PostMapping // POST /api/cars
    public ResponseEntity<?> addCar(@RequestParam("car") String carJson, // Nhận JSON xe ở dạng String
                                    @RequestPart("images") List<MultipartFile> images) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper(); // Khởi tạo object mapper
        CarResponseSaveDTO carResponseSaveDTO = objectMapper.readValue(carJson, CarResponseSaveDTO.class); // Convert JSON sang DTO
        CarType carType = carTypeService.findById(carResponseSaveDTO.getCarTypeId()) // Tìm loại xe theo ID
                .orElseThrow(() -> new RuntimeException("Car type not found")); // Nếu không có thì báo lỗi
        Car car = Car.builder() // Tạo đối tượng xe
                .name(carResponseSaveDTO.getName())
                .description(carResponseSaveDTO.getDescription())
                .price(carResponseSaveDTO.getPrice())
                .stock(carResponseSaveDTO.getStock())
                .carType(carType)
                .build();
        carService.save(car); // Lưu xe

        for(MultipartFile image : images) { // Lặp qua danh sách ảnh upload
            String imageUrl = cloudinaryService.uploadImage(image); // Upload lên Cloudinary
            CarImage carImage = CarImage.builder() // Tạo đối tượng ảnh
                    .car(car)
                    .imageUrl(imageUrl)
                    .build();
            carImageService.save(carImage); // Lưu ảnh vào DB
        }

        return ResponseEntity.ok(carResponseSaveDTO); // Trả lại DTO đã nhận
    }

    @Transactional // Gộp mọi thao tác DB trong cùng một transaction
    @PutMapping("/{id}") // PUT /api/cars/{id}
    public Car updateCar(@PathVariable Long id,
                         @RequestParam("car") String carJson,
                         @RequestPart(value = "images", required = false) List<MultipartFile> imagesInput) throws IOException {
        Car car = carService.findById(id) // Tìm xe theo ID
                .orElseThrow(() -> new RuntimeException("Car not found")); // Nếu không thấy thì lỗi

        ObjectMapper objectMapper = new ObjectMapper(); // Dùng để parse JSON
        CarResponseSaveDTO carResponseSaveDTO = objectMapper.readValue(carJson, CarResponseSaveDTO.class); // Chuyển json sang object

        car.setName(carResponseSaveDTO.getName()); // Cập nhật tên
        car.setDescription(carResponseSaveDTO.getDescription()); // Cập nhật mô tả
        car.setPrice(carResponseSaveDTO.getPrice()); // Cập nhật giá
        car.setStock(carResponseSaveDTO.getStock()); // Cập nhật số lượng
        CarType carType = carTypeService.findById(carResponseSaveDTO.getCarTypeId()) // Lấy loại xe mới
                .orElseThrow(() -> new RuntimeException("Car type not found"));
        car.setCarType(carType); // Cập nhật loại xe

        if(imagesInput != null) { // Nếu có ảnh mới
            List<CarImage> images = carImageService.findByCarId(id); // Lấy danh sách ảnh cũ
            for(CarImage image : images) {
                cloudinaryService.deleteImageByUrl(image.getImageUrl()); // Xóa ảnh khỏi Cloudinary
            }
            carImageService.deleteAllByCarId(car.getId()); // Xóa ảnh khỏi DB

            for(MultipartFile imageUpdate : imagesInput) { // Upload ảnh mới
                String imageUrl = cloudinaryService.uploadImage(imageUpdate);
                CarImage carImage = CarImage.builder()
                        .car(car)
                        .imageUrl(imageUrl)
                        .build();
                carImageService.save(carImage);
            }
        }

        return carService.save(car); // Lưu xe cập nhật xong và trả lại
    }

    @DeleteMapping("/{id}") // DELETE /api/cars/{id}
    @Transactional // Đảm bảo xóa tất cả trong 1 transaction
    public ResponseEntity<?> deleteCar(@PathVariable Long id) {
        Car car = carService.findById(id) // Tìm xe theo ID
                .orElseThrow(() -> new RuntimeException("Car not found")); // Nếu không thấy thì lỗi

        List<CarImage> images = carImageService.findByCarId(id); // Lấy tất cả ảnh của xe
        for(CarImage image : images) {
            cloudinaryService.deleteImageByUrl(image.getImageUrl()); // Xóa khỏi Cloudinary
        }

        carImageService.deleteAllByCarId(car.getId()); // Xóa bản ghi ảnh trong DB

        car.setDeleted(true); // Đánh dấu đã xóa (nếu dùng soft delete)
        carService.save(car); // Cập nhật lại trạng thái

        return ResponseEntity.ok("Car deleted successfully"); // Trả về thành công
    }

    @GetMapping("/search") // GET /api/cars/search?keyword=...
    public List<CarGetAllDTO> search(@RequestParam String keyword) {
        List<Car> cars = carService.findByNameContaining(keyword); // Tìm xe theo tên chứa từ khóa
        return getCarGetAllDTOS(cars); // Trả về danh sách DTO
    }

    @GetMapping("/top-brands")
    public List<TopCarTypeDTO> getTopCarTypes() {
        return carService.findTop3CarTypeBySales();
    }
}

