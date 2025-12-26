// Khai báo package chứa controller này
package com.example.cardealer.controller;

// Import các class cần thiết
import com.example.cardealer.model.Car;
import com.example.cardealer.model.CartItem;
import com.example.cardealer.model.dto.CartItemGetAllDTO;
import com.example.cardealer.service.CarService;
import com.example.cardealer.service.CartItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Đánh dấu đây là một REST controller
@RestController
// Định nghĩa route gốc cho controller này
@RequestMapping("/api/cart")
public class CartItemController {

    // Inject CartItemService để thao tác với giỏ hàng
    @Autowired
    private CartItemService cartItemService;

    // Inject CarService để lấy thông tin xe
    @Autowired
    private CarService carService;

    // API thêm xe vào giỏ hàng
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestParam("accountId") Long accountId, @RequestParam("carId") Long carId, @RequestParam("quantity") int quantity) {
        // Tìm xe theo ID, nếu không thấy thì ném lỗi
        Car car = carService.findById(carId).orElseThrow(() -> new RuntimeException("Car not found"));

        // Kiểm tra xem kho có đủ hàng không
        if(car.getStock() < quantity) {
            return ResponseEntity.badRequest().body("Not enough stock"); // Trả về lỗi nếu tồn kho không đủ
        }

        // Gọi service để thêm sản phẩm vào giỏ hàng
        cartItemService.addToCart(accountId, carId, quantity);

        // Trả về thông báo thành công
        return ResponseEntity.ok("Cart Item added successfully");
    }

    // API cập nhật số lượng sản phẩm trong giỏ hàng
    @PostMapping("/update/{cartItemId}")
    public ResponseEntity<?> updateCartItem(@PathVariable Long cartItemId, @RequestParam("quantity") int quantity) {
        // Gọi service để cập nhật số lượng
        cartItemService.updateCartItem(cartItemId, quantity);

        // Trả về kết quả cập nhật thành công
        return ResponseEntity.ok("Cart Item updated successfully");
    }

    // API lấy danh sách sản phẩm trong giỏ hàng của người dùng
    @GetMapping
    public ResponseEntity<?> getAllCartItems(@RequestParam Long accountId) {
        // Lấy danh sách CartItem theo accountId
        List<CartItem> cartItems = cartItemService.getCartItems(accountId);

        // Tạo danh sách DTO để trả ra ngoài
        List<CartItemGetAllDTO> cartItemGetAllDTOS = new ArrayList<>();

        // Định dạng thời gian theo kiểu dd/MM/yyyy HH:mm:ss
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

        // Duyệt qua từng sản phẩm trong giỏ hàng và chuyển sang DTO
        cartItems.forEach(cartItem -> {
            cartItemGetAllDTOS.add(CartItemGetAllDTO.builder()
                    .id(cartItem.getId()) // ID cart item
                    .carName(cartItem.getCar().getName()) // Tên xe
                    .price(cartItem.getPrice()) // Giá xe
                    .imageUrl(cartItem.getCar().getCarImages().get(0).getImageUrl()) // Ảnh đầu tiên của xe
                    .quantity(cartItem.getQuantity()) // Số lượng trong giỏ
                    .totalAmount(cartItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()))) // Tổng tiền
                    .updatedDate(formatter.format(cartItem.getUpdatedTime())) // Ngày cập nhật
                    .build());
        });

        // Trả về danh sách DTO
        return ResponseEntity.ok(cartItemGetAllDTOS);
    }

    // API xóa một sản phẩm ra khỏi giỏ hàng
    @DeleteMapping("/remove/{cartItemId}")
    @Transactional // Đảm bảo việc xóa là giao dịch an toàn
    public ResponseEntity<?> removeCartItem(@PathVariable Long cartItemId) {
        // Gọi service để xóa
        cartItemService.removeCartItem(cartItemId);

        // Trả kết quả
        return ResponseEntity.ok("Cart Item removed successfully");
    }

    // API xóa toàn bộ sản phẩm trong giỏ hàng
    @DeleteMapping("/clear")
    @Transactional
    public ResponseEntity<?> clearCartItem(@RequestParam Long accountId) {
        // Gọi service để xóa tất cả sản phẩm của user
        cartItemService.clearCartItems(accountId);

        // Trả kết quả
        return ResponseEntity.ok("Cart Item cleared successfully");
    }
}

