// Định nghĩa package của class
package com.example.cardealer.service.momo;

// Import các lớp cần thiết
import com.example.cardealer.client.MomoApi; // Giao tiếp với API MoMo
import com.example.cardealer.model.Orders; // Entity đơn hàng
import com.example.cardealer.model.Payment; // Entity thanh toán
import com.example.cardealer.model.dto.momo.CreateMomoRequest; // DTO gửi yêu cầu tạo QR
import com.example.cardealer.model.dto.momo.CreateMomoResponse; // DTO nhận phản hồi tạo QR
import com.example.cardealer.service.OrdersService; // Service xử lý đơn hàng
import com.example.cardealer.service.PaymentService; // Service xử lý thanh toán
import jakarta.servlet.http.HttpSession; // Không sử dụng trong class này, có thể bỏ
import lombok.RequiredArgsConstructor; // Tự động tạo constructor cho các final field
import org.springframework.beans.factory.annotation.Value; // Inject giá trị từ file cấu hình
import org.springframework.stereotype.Service; // Đánh dấu class là một Spring Service

import javax.crypto.Mac; // Thư viện mã hóa HMAC
import javax.crypto.spec.SecretKeySpec; // Dùng để tạo khóa bí mật
import java.nio.charset.StandardCharsets; // Bộ mã hóa ký tự chuẩn UTF-8
import java.util.Optional; // Xử lý giá trị có thể null


// Đánh dấu đây là một Service trong Spring
@Service
// Tự động tạo constructor cho tất cả các final fields
@RequiredArgsConstructor
public class MomoService {


    // Inject các service cần thiết
    private final OrdersService ordersService; // Dùng để lấy thông tin đơn hàng
    private final PaymentService paymentService; // Dùng để lấy thông tin thanh toán

    // Inject các giá trị cấu hình từ application.properties
    @Value(value = "${momo.DEV_PARTNER_CODE}")
    private String PARTNER_CODE;

    @Value(value = "${momo.DEV_ACCESS_KEY}")
    private String ACCESS_KEY;

    @Value(value = "${momo.DEV_SECRET_KEY}")
    private String SECRET_KEY;

    @Value(value = "${momo.REDIRECT_URL}")
    private String REDIRECT_URL;

    @Value(value = "${momo.IPN_URL}")
    private String IPN_URL;

    @Value(value = "${momo.REQUEST_TYPE}")
    private String REQUEST_TYPE;


    // Giao tiếp với hệ thống MoMo (thông qua RestTemplate hoặc Retrofit)
    private final MomoApi momoApi;

    public CreateMomoResponse createQR(String orderId) {
        // Lấy thông tin đơn hàng từ UUID
        Orders order = ordersService.getOrderByUuid(orderId);

        // Khai báo biến thanh toán
        Payment payment = null;

        // Tìm thông tin thanh toán dựa trên ID đơn hàng
        Optional<Payment> paymentOpt = paymentService.findByOrderId(order.getId());
        if(paymentOpt.isPresent()) {
            payment = paymentOpt.get();
        }

        // Chuỗi mô tả đơn hàng
        String orderInfo = "Thanh toan dat hang don hang: " + order.getId();

        // Dữ liệu bổ sung – có thể dùng cho mã khuyến mãi
        String extraData = "khong co khuyen mai";

        // Số tiền thanh toán (hardcode: 1000, cần thay bằng order.getAmount() nếu có)
        long amount = 500000;

        // Chuỗi raw signature đúng định dạng yêu cầu của MoMo
        String rawSignature = String.format("accessKey=%s&amount=%s&extraData=%s" +
                        "&ipnUrl=%s&orderId=%s&orderInfo=%s" +
                        "&partnerCode=%s&redirectUrl=%s" +
                        "&requestId=%s&requestType=%s",
                ACCESS_KEY, amount, extraData, IPN_URL, order.getUuid(), orderInfo, PARTNER_CODE, REDIRECT_URL, payment.getId().toString(), REQUEST_TYPE);

        // Tạo chữ ký SHA256 từ rawSignature
        String signature = signHmacSHA256(rawSignature, SECRET_KEY);

        // Tạo đối tượng request gửi tới MoMo
        CreateMomoRequest request = CreateMomoRequest.builder()
                .partnerCode(PARTNER_CODE)
                .requestType(REQUEST_TYPE)
                .ipnUrl(IPN_URL)
                .redirectUrl(REDIRECT_URL)
                .orderId(order.getUuid()) // UUID của đơn hàng
                .orderInfo(orderInfo)
                .requestId(payment.getId().toString()) // ID thanh toán duy nhất
                .extraData(extraData)
                .amount(amount)
                .signature(signature)
                .lang("vi") // Ngôn ngữ giao diện MoMo
                .build();

        // Gửi yêu cầu tạo QR đến MoMo qua API client
        return momoApi.createMomoQR(request);
    }


    private String signHmacSHA256(String data, String key) {
        try {
            // Khởi tạo thuật toán HmacSHA256
            Mac mac = Mac.getInstance("HmacSHA256");

            // Tạo khóa bí mật từ key và bộ mã UTF-8
            SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");

            // Khởi tạo thuật toán với khóa
            mac.init(secretKeySpec);

            // Sinh ra mảng byte chữ ký từ dữ liệu
            byte[] rawHmac = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));

            // Chuyển đổi mảng byte sang chuỗi hex (chuỗi chữ ký)
            StringBuilder hexString = new StringBuilder();
            for (byte b : rawHmac) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0'); // Padding nếu cần
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            // Ném ra lỗi nếu có vấn đề trong quá trình ký
            throw new RuntimeException("Failed to generate HMAC SHA256 signature", e);
        }
    }
}
