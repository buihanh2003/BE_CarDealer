package com.example.cardealer.controller; // Khai báo package controller

import com.example.cardealer.enums.OrderStatus; // Enum trạng thái đơn hàng
import com.example.cardealer.enums.PaymentStatus; // Enum trạng thái thanh toán
import com.example.cardealer.model.*; // Import tất cả các entity model
import com.example.cardealer.model.dto.momo.CreateMomoRequest; // DTO gửi yêu cầu tạo QR Momo
import com.example.cardealer.model.dto.momo.CreateMomoResponse; // DTO nhận phản hồi tạo QR Momo
import com.example.cardealer.service.CarService; // Service xử lý logic xe
import com.example.cardealer.service.EmailService; // Service gửi email
import com.example.cardealer.service.OrdersService; // Service xử lý đơn hàng
import com.example.cardealer.service.PaymentService; // Service xử lý thanh toán
import com.example.cardealer.service.momo.MomoService; // Service xử lý tích hợp Momo
import com.example.cardealer.utils.EmailUtils; // Tiện ích gửi email
import freemarker.template.Configuration; // Cấu hình Freemarker template
import freemarker.template.Template; // Template Freemarker
import freemarker.template.TemplateException; // Exception Freemarker
import jakarta.servlet.http.HttpSession; // (Import dư – không dùng)
import lombok.RequiredArgsConstructor; // Annotation tạo constructor với các trường final
import org.springframework.beans.factory.annotation.Value; // Đọc giá trị từ file cấu hình
import org.springframework.http.HttpStatus; // Trạng thái HTTP
import org.springframework.http.ResponseEntity; // Đối tượng phản hồi REST
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils; // Tiện ích xử lý template
import org.springframework.web.bind.annotation.*; // Các annotation REST như @GetMapping, @PostMapping...

import java.io.IOException; // Exception khi thao tác I/O
import java.net.URI; // Dùng để tạo redirect URL
import java.time.LocalDateTime; // Thời gian hiện tại
import java.time.format.DateTimeFormatter; // Định dạng thời gian
import java.util.*; // Các tiện ích Collection như List, Map...

@RequiredArgsConstructor // Tự động tạo constructor với các field final
@RestController // Đánh dấu đây là REST controller
@RequestMapping("/api/momo") // Tất cả API bắt đầu bằng /api/momo
public class MomoController {

    private final MomoService momoService; // Gọi logic tích hợp Momo
    private final OrdersService ordersService; // Logic đơn hàng
    private final PaymentService paymentService; // Logic thanh toán
    private final CarService carService; // Logic xe
    private final Configuration configuration; // Freemarker configuration
    private final EmailService emailService; // Gửi email

    @Value(value = "${spring.sendgrid.cc-email}") // Inject email cc trong cấu hình
    private String ccMail;

    @Value(value = "${front-end.url}") // Inject URL front-end để redirect
    private String urlFront;

    @GetMapping("create") // GET /api/momo/create
    public CreateMomoResponse createMomo(@RequestParam String orderId) {
        // Tạo QR thanh toán Momo từ orderId
        return momoService.createQR(orderId);
    }

    @GetMapping("redirectUrl") // GET /api/momo/redirectUrl – Momo redirect sau thanh toán
    public ResponseEntity<?> redirectUrl(
            @RequestParam String orderId,
            @RequestParam String transId,
            @RequestParam int resultCode,
            @RequestParam String message
    ) throws TemplateException, IOException {

        if (resultCode == 0) { // Thanh toán thành công
            Orders order = ordersService.getOrderByUuid(orderId); // Lấy đơn hàng
            order.setOrderStatus(OrderStatus.APPROVED); // Cập nhật trạng thái đơn hàng

            Optional<Payment> payment = paymentService.findByOrderId(order.getId()); // Lấy thanh toán
            if (payment.isPresent()) {
                Payment pay = payment.get();
                pay.setTransactionId(transId); // Gán mã giao dịch
                pay.setPaymentStatus(PaymentStatus.DEPOSITED); // Đánh dấu đã đặt cọc
                pay.setPaidDate(LocalDateTime.now()); // Gán thời gian thanh toán
                paymentService.save(pay); // Lưu thanh toán

                for (OrderItem orderItem : order.getOrderItems()) {
                    Car car = orderItem.getCar();
                    car.setStock(car.getStock() - orderItem.getQuantity()); // Trừ số lượng xe
                    carService.save(car); // Lưu lại
                }

                String messageEmail = sendEmail(true, order); // Gửi email xác nhận

                URI redirectUrl = URI.create(urlFront + "dangkixemxe.html?orderId=" + orderId); // Link frontend redirect
                return ResponseEntity.status(HttpStatus.FOUND).location(redirectUrl).build(); // 302 redirect
            } else {
                return ResponseEntity.badRequest().body("payment not found"); // Không tìm thấy thanh toán
            }
        } else { // Thanh toán thất bại
            Orders orders = ordersService.getOrderByUuid(orderId);
            String messageEmail = sendEmail(false, orders); // Gửi email thất bại

            URI redirectUrl = URI.create(urlFront + "giohang.html?id=" + orderId); // Quay lại giỏ hàng
            return ResponseEntity.status(HttpStatus.FOUND).location(redirectUrl).build();
        }
    }

    private String sendEmail(boolean isSuccess, Orders orders) throws IOException, TemplateException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"); // Định dạng thời gian
        String timeUpdate = formatter.format(orders.getUpdatedTime()); // Lấy thời gian cập nhật đơn hàng

        String subject = isSuccess ? "New Order was approved" : "New Order is pending for your approve"; // Tiêu đề mail

        Template mailTemplate = configuration.getTemplate("CreateOrderEmail.ftl"); // Lấy template email

        UserProfile userProfile = orders.getAccount().getUserProfile(); // Lấy thông tin người dùng
        Map<String, String> params = new HashMap<>();
        params.put("updatedTime", timeUpdate);
        params.put("name", userProfile.getFullName());
        params.put("link", urlFront + "chitietdonhang.html?id=" + orders.getUuid()); // Link chi tiết đơn hàng

        String content = FreeMarkerTemplateUtils.processTemplateIntoString(mailTemplate, params); // Render HTML email

        List<String> ccMails = List.of(ccMail.split(", ")); // Danh sách người nhận cc
        boolean sendMailCheck = EmailUtils.sendEmail(emailService, subject,
                Collections.singletonList(userProfile.getAccount().getEmail()), // Người nhận chính
                ccMails, // Người nhận cc
                null,
                content // Nội dung mail
        );

        if (sendMailCheck) {
            return "Payment successfully created"; // Thành công
        } else {
            return "Failed to send email"; // Gửi thất bại
        }
    }
}
