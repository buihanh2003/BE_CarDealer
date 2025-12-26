// Khai báo package của service
package com.example.cardealer.service.impl;

// Import các lớp liên quan
import com.example.cardealer.enums.OrderStatus;
import com.example.cardealer.model.*;
import com.example.cardealer.model.dto.MonthlyRevenueDTO;
import com.example.cardealer.repository.OrderItemRepository;
import com.example.cardealer.repository.OrdersRepository;
import com.example.cardealer.service.AccountService;
import com.example.cardealer.service.CarService;
import com.example.cardealer.service.CartItemService;
import com.example.cardealer.service.OrdersService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

// Đánh dấu đây là một Spring Service (được quản lý bởi Spring container)
@Service
public class OrdersServiceImpl extends BaseServiceImpl<Orders, Long, OrdersRepository> implements OrdersService {

    // Các dependency cần thiết để xử lý đơn hàng
    private final AccountService accountService;
    private final OrdersRepository ordersRepository;
    private final OrderItemRepository orderItemRepository;
    private final CarService carService;
    private final CartItemService cartItemService;

    // Inject các dependency thông qua constructor
    public OrdersServiceImpl(AccountService accountService, OrdersRepository ordersRepository,
                             OrderItemRepository orderItemRepository, CarService carService,
                             CartItemService cartItemService) {
        super(); // Gọi constructor của BaseServiceImpl
        this.accountService = accountService;
        this.ordersRepository = ordersRepository;
        this.orderItemRepository = orderItemRepository;
        this.carService = carService;
        this.cartItemService = cartItemService;
    }

    // Tạo đơn hàng mới từ danh sách cart item
    @Override
    public Orders createOrder(Long accountId, List<CartItem> cartItems) {
        // Tìm tài khoản
        Account account = accountService.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // Tính tổng tiền của đơn hàng từ các cart item
        BigDecimal totalPrice = cartItems.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Tạo đối tượng đơn hàng
        Orders orders = Orders.builder()
                .account(account)
                .totalAmount(totalPrice)
                .orderStatus(OrderStatus.PENDING_APPROVAL) // Trạng thái mặc định là chờ duyệt
                .uuid(UUID.randomUUID().toString()) // Sinh mã UUID duy nhất cho đơn hàng
                .build();

        // Lưu đơn hàng vào database
        ordersRepository.save(orders);

        // Duyệt qua từng cart item để tạo OrderItem tương ứng
        for(CartItem cartItem : cartItems) {
            OrderItem orderItem = OrderItem.builder()
                    .order(orders)
                    .car(cartItem.getCar())
                    .price(cartItem.getPrice())
                    .quantity(cartItem.getQuantity())
                    .account(cartItem.getAccount())
                    .build();

            // Lưu order item
            orderItemRepository.save(orderItem);

            // Xóa cart item sau khi đã được chuyển thành order item
            cartItemService.delete(cartItem);
        }

        // Trả về đối tượng đơn hàng đã tạo
        return orders;
    }

    // Lấy danh sách đơn hàng theo ID tài khoản
    @Override
    public List<Orders> getOrdersByAccount(Long accountId) {
        return ordersRepository.findByAccountId(accountId);
    }

    // Lấy đơn hàng theo UUID
    @Override
    public Orders getOrderByUuid(String uuid) {
        return ordersRepository.findByUuid(uuid);
    }

    // Đếm số lượng đơn hàng theo trạng thái
    @Override
    public long countByOrderStatus(OrderStatus orderStatus) {
        return ordersRepository.countByOrderStatus(orderStatus);
    }

    // Lấy tất cả đơn hàng có trạng thái COMPLETED
    @Override
    public List<Orders> findAllByOrderStatusOrders(OrderStatus orderStatus) {
        return ordersRepository.findAllByOrderStatus(OrderStatus.COMPLETED); // Ghi chú: luôn trả về COMPLETED dù orderStatus được truyền vào
    }

    // Thống kê doanh thu theo tháng dựa trên năm và trạng thái đơn hàng
    @Override
    public List<MonthlyRevenueDTO> getMonthlyTotalAmountDto(int year, OrderStatus orderStatus) {
        return ordersRepository.getMonthlyTotalAmountDto(year, orderStatus);
    }

    @Override
    public List<Orders> findByAccountIn(List<Account> keyword) {
        return ordersRepository.findByAccountIn(keyword);
    }

    @Override
    public List<Orders> findAllByFullname(String keyword) {
        return ordersRepository.findAllByFullname(keyword);
    }

}