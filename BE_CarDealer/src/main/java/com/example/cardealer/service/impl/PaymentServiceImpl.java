// Khai báo package
package com.example.cardealer.service.impl;

// Import các enum, entity, repository, service liên quan
import com.example.cardealer.enums.PaymentStatus;
import com.example.cardealer.model.Orders;
import com.example.cardealer.model.Payment;
import com.example.cardealer.repository.PaymentRepository;
import com.example.cardealer.service.PaymentService;
import org.springframework.stereotype.Service;

import java.util.Optional;

// Đánh dấu đây là một Spring Service
@Service
public class PaymentServiceImpl extends BaseServiceImpl<Payment, Long, PaymentRepository> implements PaymentService {

    // Repository để thao tác với bảng Payment trong DB
    private final PaymentRepository paymentRepository;

    // Constructor để inject repository
    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        super(); // Gọi constructor của lớp cha (BaseServiceImpl)
        this.paymentRepository = paymentRepository;
    }

    // Tạo mới một giao dịch thanh toán gắn với một đơn hàng
    @Override
    public Payment createPayment(Orders orders, String method) {
        // Tạo đối tượng Payment với thông tin đơn hàng, phương thức thanh toán và trạng thái mặc định là "chưa đặt cọc"
        Payment payment = Payment.builder()
                .orders(orders) // Gán đơn hàng
                .paymentMethod(method) // Gán phương thức thanh toán (VD: MOMO)
                .paymentStatus(PaymentStatus.NOT_DEPOSITED) // Gán trạng thái ban đầu là chưa đặt cọc
                .build();
        return paymentRepository.save(payment); // Lưu vào DB và trả về
    }

    // Tìm thanh toán theo transactionId (dùng trong callback từ Momo)
    @Override
    public Optional<Payment> findByTransactionId(String transactionId) {
        return paymentRepository.findByTransactionId(transactionId);
    }

    // Tìm thanh toán theo ID của đơn hàng
    @Override
    public Optional<Payment> findByOrderId(long orderId) {
        return paymentRepository.findByOrdersId(orderId);
    }
}
