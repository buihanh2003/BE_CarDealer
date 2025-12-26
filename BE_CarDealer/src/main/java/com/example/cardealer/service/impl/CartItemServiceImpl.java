// Khai báo package của class
package com.example.cardealer.service.impl;

// Import các entity
import com.example.cardealer.model.Account;
import com.example.cardealer.model.Car;
import com.example.cardealer.model.CartItem;

// Import repository và service
import com.example.cardealer.repository.CartItemRepository;
import com.example.cardealer.service.AccountService;
import com.example.cardealer.service.CarService;
import com.example.cardealer.service.CartItemService;

// Annotation đánh dấu đây là 1 bean Service của Spring
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

// Đánh dấu class là Service, và kế thừa BaseServiceImpl, implement interface CartItemService
@Service
public class CartItemServiceImpl extends BaseServiceImpl<CartItem, Long, CartItemRepository> implements CartItemService {

    // Khai báo các dependency cần inject
    private final AccountService accountService;
    private final CarService carService;
    private final CartItemRepository cartItemRepository;

    // Constructor để inject các dependency vào service
    public CartItemServiceImpl(AccountService accountService, CarService carService, CartItemRepository cartItemRepository) {
        super(); // Gọi constructor của lớp cha BaseServiceImpl
        this.accountService = accountService;
        this.carService = carService;
        this.cartItemRepository = cartItemRepository;
    }

    // Thêm xe vào giỏ hàng
    @Override
    public void addToCart(Long accountId, Long carId, int quantity) {
        // Tìm tài khoản theo ID, nếu không có thì throw exception
        Account account = accountService.findById(accountId).orElseThrow(() -> new RuntimeException("Account not found"));

        // Tìm xe theo ID, nếu không có thì throw exception
        Car car = carService.findById(carId).orElseThrow(() -> new RuntimeException("Car not found"));

        // Kiểm tra xem xe này đã có trong giỏ hàng chưa
        Optional<CartItem> cartItemExist = cartItemRepository.findByCarIdAndAccountId(carId, accountId);

        if (cartItemExist.isPresent()) {
            // Nếu đã tồn tại, cập nhật số lượng
            CartItem cartItem = cartItemExist.get();
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
            cartItemRepository.save(cartItem);
        } else {
            // Nếu chưa có, tạo mới một CartItem
            CartItem newItem = new CartItem();
            newItem.setAccount(account); // Gán tài khoản
            newItem.setCar(car); // Gán xe
            newItem.setQuantity(quantity); // Gán số lượng
            newItem.setPrice(car.getPrice()); // Gán đơn giá (có thể nhân với quantity nếu muốn)
            cartItemRepository.save(newItem); // Lưu vào DB
        }
    }

    // Lấy danh sách giỏ hàng theo tài khoản
    @Override
    public List<CartItem> getCartItems(Long accountId) {
        // Kiểm tra xem tài khoản tồn tại không
        Account account = accountService.findById(accountId).orElseThrow(() -> new RuntimeException("Account not found"));
        // Lấy danh sách cart item từ repository
        return cartItemRepository.findByAccountId(accountId);
    }

    // Xoá 1 sản phẩm khỏi giỏ hàng
    @Override
    public void removeCartItem(Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }

    // Xoá toàn bộ giỏ hàng theo tài khoản
    @Override
    public void clearCartItems(Long accountId) {
        cartItemRepository.deleteByAccountId(accountId);
    }

    // Cập nhật số lượng sản phẩm trong giỏ
    @Override
    public void updateCartItem(Long cartItemId, int quantity) {
        // Tìm cart item theo ID, nếu không có thì throw
        CartItem cartItem = cartItemRepository.findById(cartItemId).orElseThrow(() -> new RuntimeException("CartItem not found"));
        // Cập nhật số lượng
        cartItem.setQuantity(quantity);
        // Lưu lại thay đổi
        cartItemRepository.save(cartItem);
    }
}
