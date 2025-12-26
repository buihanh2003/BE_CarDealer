// Khai báo package cho controller này
package com.example.cardealer.controller;

// Import các class cần dùng
import com.example.cardealer.enums.OrderStatus; // Enum định nghĩa trạng thái đơn hàng
import com.example.cardealer.model.*; // Import các model liên quan như Account, Orders, CartItem...
import com.example.cardealer.model.dto.*; // Import các lớp DTO phục vụ truyền dữ liệu ra ngoài
import com.example.cardealer.service.*; // Import các service xử lý nghiệp vụ
import com.example.cardealer.utils.EmailUtils; // Import class gửi email
import freemarker.template.Configuration; // Cấu hình template Freemarker
import freemarker.template.Template; // Đại diện cho 1 template email cụ thể
import freemarker.template.TemplateException; // Ngoại lệ nếu template gặp lỗi
import jakarta.servlet.http.HttpSession; // Dùng để làm việc với session HTTP
import org.springframework.beans.factory.annotation.Value; // Annotation để inject giá trị từ application.properties
import org.springframework.http.HttpHeaders; // Dùng để thao tác với header HTTP
import org.springframework.http.HttpStatus; // Dùng để biểu diễn các mã trạng thái HTTP
import org.springframework.http.ResponseEntity; // Đại diện cho response trả về từ controller
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils; // Dùng để render template Freemarker thành chuỗi
import org.springframework.web.bind.annotation.*; // Annotation cho REST controller và mapping

import java.io.IOException; // Ngoại lệ khi làm việc với IO
import java.math.BigDecimal; // Dùng để xử lý số tiền
import java.time.LocalDateTime; // Xử lý thời gian
import java.time.format.DateTimeFormatter; // Định dạng thời gian
import java.util.*; // Dùng các cấu trúc dữ liệu như List, Map
import java.util.stream.Collectors; // Dùng để xử lý luồng dữ liệu

// Đánh dấu class là REST controller
@RestController
// Định nghĩa route gốc cho toàn bộ controller
@RequestMapping("/api/orders")
public class OrderController {

    // Khai báo các service sẽ được inject vào class
    private final CartItemService cartItemService;
    private final OrdersService ordersService;
    private final PaymentService paymentService;
    private final Configuration configuration;
    private final EmailService emailService;
    private final AccountService accountService;

    // Constructor để inject dependency vào controller
    public OrderController(CartItemService cartItemService, OrdersService ordersService, PaymentService paymentService, Configuration configuration, EmailService emailService, AccountService accountService) {
        this.cartItemService = cartItemService;
        this.ordersService = ordersService;
        this.paymentService = paymentService;
        this.configuration = configuration;
        this.emailService = emailService;
        this.accountService = accountService;
    }

    // API tạo đơn hàng mới từ danh sách cart item
    @PostMapping("/{accountId}")
    public ResponseEntity<?> createOrder(@PathVariable Long accountId, @RequestBody List<Long> cartItemIds) {
        if (cartItemIds.isEmpty())
            return ResponseEntity.badRequest().body("No cart items found"); // Nếu danh sách rỗng thì trả về lỗi

        List<CartItem> cartItems = new ArrayList<>(); // Khởi tạo danh sách cart item
        for (Long cartItemId : cartItemIds) {
            cartItems.add(cartItemService.findById(cartItemId).orElseThrow(() -> new RuntimeException("Invalid cart item id"))); // Lấy từng cart item theo ID, nếu không có thì throw exception
        }

        for (CartItem cartItem : cartItems) {
            Car car = cartItem.getCar(); // Lấy thông tin xe từ cart item
            if (car.getStock() < cartItem.getQuantity())
                return ResponseEntity.badRequest().body("Not enough stock"); // Nếu tồn kho không đủ thì trả về lỗi
        }

        Orders order = ordersService.createOrder(accountId, cartItems); // Tạo đơn hàng mới
        Payment payment = paymentService.createPayment(order, "MOMO"); // Tạo giao dịch thanh toán MOMO

        return ResponseEntity.status(HttpStatus.SEE_OTHER).header(HttpHeaders.LOCATION, "/api/momo/create?orderId=" + order.getUuid()).build(); // Trả về URL chuyển hướng đến endpoint tạo thanh toán MOMO
    }
    // API lấy thông tin đơn hàng theo ID
    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrder(@PathVariable Long orderId) {
        return ordersService.findById(orderId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); // Tìm đơn hàng theo ID, nếu có thì trả về, nếu không thì 404
    }
    // API lấy tất cả đơn hàng
    @GetMapping()
    public ResponseEntity<?> getAllOrders() {
        List<Orders> orders = ordersService.findAll(); // Lấy danh sách tất cả đơn hàng
        List<OrderGetAllDTO> orderGetAllDTOS = new ArrayList<>(); // Tạo list chứa DTO kết quả

        orders.forEach(order -> {
            orderGetAllDTOS.add(OrderGetAllDTO.builder()
                    .uuid(order.getUuid()) // Gán UUID đơn hàng
                    .id(order.getId()) // Gán ID đơn hàng
                    .customerName(order.getAccount().getUserProfile().getFullName()) // Gán tên khách hàng
                    .createdDateTime(order.getUpdatedTime()) // Gán thời gian tạo/cập nhật
                    .totalPrice(order.getTotalAmount()) // Gán tổng tiền
                    .orderStatus(String.valueOf(order.getOrderStatus())) // Gán trạng thái đơn hàng
                    .build());
        });

        return ResponseEntity.ok(orderGetAllDTOS); // Trả về danh sách DTO
    }
    // Lấy thông tin tài khoản từ UUID đơn hàng
    @GetMapping("account")
    public ResponseEntity<?> getAcountInforByOrder(@RequestParam String orderId) {
        Orders order = ordersService.getOrderByUuid(orderId); // Tìm đơn hàng theo UUID
        AccountGetAllDTO accountGetAllDTO = AccountGetAllDTO.builder()
                .name(order.getAccount().getUserProfile().getFullName()) // Lấy tên người dùng
                .phoneNumber(order.getAccount().getUserProfile().getPhone()) // Lấy số điện thoại
                .email(order.getAccount().getEmail()) // Lấy email
                .orderId(orderId) // Gán orderId
                .build();
        return ResponseEntity.ok(accountGetAllDTO); // Trả về DTO
    }
    // API đăng ký lịch xem xe
    @PostMapping("schedule")
    public ResponseEntity<?> registerSchedule(@RequestBody ScheduleCar schedule) throws TemplateException, IOException {
        Orders orders = ordersService.getOrderByUuid(schedule.getOrderId()); // Tìm đơn hàng theo UUID
        orders.setScheduleAt(schedule.getScheduledDateTime()); // Gán thời gian đặt lịch hẹn
        orders.setRemark(schedule.getRemark()); // Ghi chú từ người dùng
        orders.setOrderStatus(OrderStatus.SCHEDULED); // Cập nhật trạng thái đơn hàng sang đã đặt lịch
        orders = ordersService.save(orders); // Lưu lại đơn hàng đã cập nhật
        String sendEmail = sendEmail(orders); // Gửi email thông báo
        return ResponseEntity.ok("Đăng ký thành công"); // Trả về thông báo thành công
    }
    // API lấy tất cả lịch xem xe đã đăng ký
    @GetMapping("schedule")
    public ResponseEntity<?> getAllSchedules() {
        List<Orders> orders = ordersService.findAll(); // Lấy tất cả đơn hàng
        List<GetAllScheduleResponseDTO> getAllScheduleResponseDTOS = new ArrayList<>(); // Danh sách kết quả trả về
        orders.forEach((order) -> {
            if (order.getScheduleAt() != null) { // Chỉ lấy những đơn có lịch hẹn
                getAllScheduleResponseDTOS.add(GetAllScheduleResponseDTO.builder()
                        .uuid(order.getUuid()) // Gán UUID
                        .customerName(order.getAccount().getUserProfile().getFullName()) // Gán tên khách hàng
                        .schedule(order.getScheduleAt()) // Gán lịch hẹn
                        .build());
            }
        });
        return ResponseEntity.ok(getAllScheduleResponseDTOS); // Trả về danh sách DTO
    }
    // Các phần tiếp theo (email, thống kê, tìm kiếm...) sẽ tiếp tục được comment nếu bạn muốn
    // Đọc email CC từ file cấu hình
    @Value(value = "${spring.sendgrid.cc-email}")
    private String ccMail;
    // Gửi email xác nhận lịch xem xe
    private String sendEmail(Orders orders) throws IOException, TemplateException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"); // Định dạng thời gian
        String timeUpdate = formatter.format(orders.getUpdatedTime()); // Lấy thời gian cập nhật và định dạng
        String subject = "New schedule has been booked"; // Tiêu đề email
        Template mailTemplate = configuration.getTemplate("RegisterScheduleEmail.ftl"); // Load template email Freemarker
        UserProfile userProfile = orders.getAccount().getUserProfile(); // Lấy thông tin người dùng từ đơn hàng

        Map<String, String> params = new HashMap<>(); // Tạo map chứa dữ liệu truyền vào template
        params.put("updatedTime", timeUpdate); // Gán thời gian
        params.put("remark", orders.getRemark()); // Gán ghi chú
        params.put("name", userProfile.getFullName()); // Gán tên người dùng
        params.put("link", urlFront + "chitietdonhang.html?id=" + orders.getUuid()); // Gán link đến đơn hàng

        return getString(subject, mailTemplate, userProfile, params); // Gọi hàm gửi email chung
    }
    // Hàm gửi email từ template và thông tin truyền vào
    private String getString(String subject, Template mailTemplate, UserProfile userProfile, Map<String, String> params) throws IOException, TemplateException {
        String content = FreeMarkerTemplateUtils.processTemplateIntoString(mailTemplate, params); // Render nội dung email từ template
        List<String> ccMails = List.of(ccMail.split(", ")); // Chuyển danh sách cc từ chuỗi sang list
        boolean sendMailCheck = EmailUtils.sendEmail(emailService, subject, // Gửi email
                Collections.singletonList(userProfile.getAccount().getEmail()), // Gửi đến người dùng
                ccMails, // CC đến các địa chỉ khác
                null, // Không có file đính kèm
                content // Nội dung email
        );
        return sendMailCheck ? "Send mail successful" : "Failed to send email"; // Trả về kết quả gửi
    }
    // API lấy chi tiết đơn hàng từ UUID
    @GetMapping("detail")
    private ResponseEntity<?> getOrderDetails(@RequestParam String orderId) {
        Orders orders = ordersService.getOrderByUuid(orderId); // Lấy đơn hàng theo UUID
        List<OrderItemDetailResponseDTO> orderItemDetailResponseDTOS = new ArrayList<>(); // Danh sách item trong đơn hàng

        orders.getOrderItems().forEach(orderItem -> { // Duyệt qua từng item
            orderItemDetailResponseDTOS.add(OrderItemDetailResponseDTO.builder()
                    .name(orderItem.getCar().getName()) // Tên xe
                    .quantity(orderItem.getQuantity()) // Số lượng mua
                    .build());
        });

        return ResponseEntity.ok(DetailOrderReponseDTO.builder() // Trả về chi tiết đơn hàng
                .customerName(orders.getAccount().getUserProfile().getFullName())
                .phoneNumber(orders.getAccount().getUserProfile().getPhone())
                .email(orders.getAccount().getEmail())
                .orderDate(orders.getCreatedTime())
                .schedule(orders.getScheduleAt())
                .orderItemDetails(orderItemDetailResponseDTOS)
                .remarks(orders.getRemark())
                .build());
    }
    // API lấy toàn bộ đơn hàng của một tài khoản
    @GetMapping("account/getAll")
    private ResponseEntity<?> getAllOrderByAccountId(@RequestParam Long userId) {
        // Gọi service để lấy danh sách đơn hàng theo ID tài khoản
        List<Orders> orders = ordersService.getOrdersByAccount(userId);

        // Tạo danh sách DTO kết quả trả về
        List<DetailOrderReponseDTO> detailOrderReponseDTOS = new ArrayList<>();

        // Duyệt qua từng đơn hàng
        for (Orders item : orders) {
            // Tạo danh sách chi tiết từng sản phẩm trong đơn hàng
            List<OrderItemDetailResponseDTO> orderItemDetailResponseDTOS = new ArrayList<>();

            // Duyệt qua từng sản phẩm trong đơn hàng
            item.getOrderItems().forEach(orderItem -> {
                // Tạo DTO cho từng sản phẩm
                orderItemDetailResponseDTOS.add(OrderItemDetailResponseDTO.builder()
                        .name(orderItem.getCar().getName()) // Tên xe
                        .quantity(orderItem.getQuantity()) // Số lượng mua
                        .build());
            });

            // Tạo DTO cho đơn hàng, bao gồm thông tin khách hàng và danh sách sản phẩm
            detailOrderReponseDTOS.add(DetailOrderReponseDTO.builder()
                    .uuid(item.getUuid()) // UUID đơn hàng
                    .customerName(item.getAccount().getUserProfile().getFullName()) // Tên khách hàng
                    .phoneNumber(item.getAccount().getUserProfile().getPhone()) // Số điện thoại
                    .email(item.getAccount().getEmail()) // Email
                    .orderDate(item.getCreatedTime()) // Ngày tạo đơn
                    .schedule(item.getScheduleAt()) // Lịch hẹn (nếu có)
                    .orderItemDetails(orderItemDetailResponseDTOS) // Danh sách sản phẩm
                    .remarks(item.getRemark()) // Ghi chú đơn hàng
                    .totalAmount(item.getTotalAmount()) // Tổng tiền
                    .orderStatus(item.getOrderStatus()) // Trạng thái đơn hàng
                    .build());
        }

        // Trả về danh sách tất cả đơn hàng của người dùng dưới dạng JSON
        return ResponseEntity.ok(detailOrderReponseDTOS);
    }
    // API thay đổi trạng thái đơn hàng (duyệt, hoàn thành, hủy)
    @PutMapping("changeStatus")
    private ResponseEntity<?> changeStatus(@RequestParam String orderUUId, @RequestParam boolean isIncrease) throws TemplateException, IOException {
        // Lấy đối tượng đơn hàng từ UUID
        Orders order = ordersService.getOrderByUuid(orderUUId);

        // Nếu người dùng muốn tăng trạng thái (chuyển tiếp)
        if (isIncrease) {
            // Nếu đơn hàng đang chờ duyệt -> chuyển sang đã duyệt
            if (order.getOrderStatus().equals(OrderStatus.PENDING_APPROVAL)) {
                order.setOrderStatus(OrderStatus.APPROVED);
            }
            // Nếu đơn hàng đã đặt lịch -> chuyển sang hoàn thành
            else if (order.getOrderStatus().equals(OrderStatus.SCHEDULED)) {
                order.setOrderStatus(OrderStatus.COMPLETED);
            }
        } else {
            // Nếu không tăng trạng thái, thì chuyển sang trạng thái hủy
            order.setOrderStatus(OrderStatus.CANCELLED);
        }

        // Lưu lại đơn hàng sau khi cập nhật trạng thái
        ordersService.save(order);

        // Gửi email thông báo thay đổi trạng thái đơn hàng
        String sendMail = sendEmailChangeStatus(order, isIncrease);

        // Trả về kết quả gửi email
        return ResponseEntity.ok(sendMail);
    }
    // Inject URL của frontend từ file cấu hình application.properties (để gắn vào email)
    @Value(value = "${front-end.url}")
    private String urlFront;

    // Hàm gửi email thông báo thay đổi trạng thái đơn hàng
    private String sendEmailChangeStatus(Orders orders, boolean isIncrease) throws IOException, TemplateException {
        // Định dạng thời gian cập nhật đơn hàng
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        String timeUpdate = formatter.format(orders.getUpdatedTime());

        // Tiêu đề email
        String subject = "Your order has been changed status";

        // Lấy template email từ file ChangeStatusEmail.ftl
        Template mailTemplate = configuration.getTemplate("ChangeStatusEmail.ftl");

        // Lấy thông tin người dùng từ đơn hàng
        UserProfile userProfile = orders.getAccount().getUserProfile();

        // Tạo map chứa các biến để truyền vào template email
        Map<String, String> params = new HashMap<>();
        params.put("updatedTime", timeUpdate); // Thời gian cập nhật
        params.put("OrderStatus", orders.getOrderStatus().toString()); // Trạng thái đơn hàng mới
        params.put("name", userProfile.getFullName()); // Tên khách hàng
        params.put("isIncrease", isIncrease ? "1" : "0"); // Trạng thái là tăng hay hủy
        params.put("link", urlFront + "dangkixemxe.html?orderId=" + orders.getUuid()); // Link tới chi tiết đơn hàng

        // Gửi email bằng phương thức chung getString()
        return getString(subject, mailTemplate, userProfile, params);
    }
    // Thống kê đơn hàng đã hoàn thành
    @GetMapping("/statistic")
    private ResponseEntity<?> getStatisticOrder() {
        // Lấy tất cả đơn hàng có trạng thái COMPLETED (đã hoàn thành)
        List<Orders> orders = ordersService.findAllByOrderStatusOrders(OrderStatus.COMPLETED);

        // Tính tổng tiền từ tất cả đơn hàng hoàn thành
        BigDecimal totalOrdersPaid = orders.stream()
                .map(Orders::getTotalAmount) // Lấy tổng tiền từng đơn hàng
                .reduce(BigDecimal.ZERO, BigDecimal::add); // Cộng dồn lại để ra tổng doanh thu

        // Tính tổng số lượng xe đã bán từ tất cả order item trong đơn hàng
        int totalOrderItemPaid = orders.stream()
                .flatMap(order -> order.getOrderItems().stream()) // Lấy ra từng order item
                .mapToInt(OrderItem::getQuantity) // Lấy số lượng xe mỗi order item
                .sum(); // Cộng tổng số lượng

        // Thống kê chi tiết doanh thu và số lượng theo từng loại xe
        Map<String, StatisticsOrderItemDTO> summary = orders.stream()
                .flatMap(order -> order.getOrderItems().stream()) // Lấy tất cả order item
                .collect(Collectors.groupingBy(
                        item -> item.getCar().getName(), // Nhóm theo tên xe
                        Collectors.collectingAndThen(Collectors.toList(), list -> { // Gom thành danh sách và xử lý tiếp
                            int totalQuantity = list.stream().mapToInt(OrderItem::getQuantity).sum(); // Tổng số lượng mỗi xe
                            BigDecimal totalPrice = list.stream()
                                    .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity()))) // Giá x số lượng
                                    .reduce(BigDecimal.ZERO, BigDecimal::add); // Tổng doanh thu mỗi xe
                            return new StatisticsOrderItemDTO(list.get(0).getCar().getName(), totalQuantity, totalPrice); // Trả về DTO cho từng loại xe
                        })
                ));

        // Chuyển map kết quả thống kê sang list để dễ trả về
        List<StatisticsOrderItemDTO> statisticsOrderItemDTOS = new ArrayList<>(summary.values());

        // Tạo đối tượng DTO chứa toàn bộ thông tin thống kê
        StatisticsDTO statisticsDTO = StatisticsDTO.builder()
                .totalOrdersCompleted(ordersService.countByOrderStatus(OrderStatus.COMPLETED)) // Tổng số đơn hoàn thành
                .totalOrdersPaid(totalOrdersPaid) // Tổng doanh thu
                .totalOrderItemPaid(totalOrderItemPaid) // Tổng số lượng xe đã bán
                .statisticsOrderItemDTOS(statisticsOrderItemDTOS) // Chi tiết từng loại xe
                .build();

        return ResponseEntity.ok(statisticsDTO); // Trả về đối tượng thống kê dưới dạng JSON
    }
    // API thống kê doanh thu theo từng tháng
    @GetMapping("/charts")
    private ResponseEntity<?> getChartOrder() {
        // Gọi service để lấy danh sách doanh thu từng tháng trong năm hiện tại, chỉ lấy đơn hàng đã hoàn thành
        List<MonthlyRevenueDTO> monthlyRevenueDTOS = ordersService.getMonthlyTotalAmountDto(LocalDateTime.now().getYear(), OrderStatus.COMPLETED);

        // Chuyển danh sách doanh thu thành map với key là tháng, value là doanh thu
        Map<Integer, BigDecimal> rawMap = monthlyRevenueDTOS.stream()
                .collect(Collectors.toMap(MonthlyRevenueDTO::getMonth, MonthlyRevenueDTO::getTotalPrice));

        // Tạo danh sách kết quả đảm bảo có đủ 12 tháng
        List<MonthlyRevenueDTO> result = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            // Nếu tháng không có trong dữ liệu (nghĩa là không có doanh thu), thì gán giá trị 0
            BigDecimal totalPrice = rawMap.getOrDefault(i, BigDecimal.ZERO);
            result.add(new MonthlyRevenueDTO(i, totalPrice)); // Thêm vào danh sách kết quả
        }

        return ResponseEntity.ok(result); // Trả về danh sách doanh thu đầy đủ 12 tháng
    }
    // API tìm kiếm đơn hàng theo tên người dùng
    @GetMapping("/search")
    public List<OrderGetAllDTO> search(@RequestParam String keyword) {
        // Gọi service để tìm danh sách tài khoản có tên chứa từ khóa
        List<Account> account = accountService.findByNameContaining(keyword);

        // Gọi service để tìm tất cả đơn hàng tương ứng với các tài khoản tìm được
        List<Orders> orders = ordersService.findByAccountIn(account);

        // Tạo danh sách chứa kết quả trả về dạng DTO
        List<OrderGetAllDTO> orderGetAllDTOS = new ArrayList<>();

        // Duyệt qua từng đơn hàng để chuyển đổi sang DTO
        orders.forEach(order -> {
            orderGetAllDTOS.add(OrderGetAllDTO.builder()
                    .uuid(order.getUuid()) // Gán UUID của đơn hàng
                    .id(order.getId()) // Gán ID đơn hàng
                    .customerName(order.getAccount().getUserProfile().getFullName()) // Lấy tên khách hàng từ UserProfile
                    .createdDateTime(order.getUpdatedTime()) // Lấy thời gian cập nhật đơn hàng
                    .totalPrice(order.getTotalAmount()) // Gán tổng tiền đơn hàng
                    .orderStatus(String.valueOf(order.getOrderStatus())) // Gán trạng thái đơn hàng
                    .build());
        });

        return (orderGetAllDTOS); // Trả về danh sách DTO đơn hàng tìm được
    }
    // API tìm kiếm lịch xem xe theo tên khách hàng
    @GetMapping("/schedule/search")
    public List<GetAllScheduleResponseDTO> searchSchedule(@RequestParam String keyword) {
        // Gọi service để tìm các đơn hàng có tên khách hàng chứa từ khóa
        List<Orders> orders = ordersService.findAllByFullname(keyword);

        // Tạo danh sách kết quả dạng DTO để trả về
        List<GetAllScheduleResponseDTO> getAllScheduleResponseDTOS = new ArrayList<>();

        // Duyệt qua từng đơn hàng tìm được
        orders.forEach((order) -> {
            // Chỉ lấy những đơn hàng đã có lịch hẹn (trường scheduleAt không null)
            if (order.getScheduleAt() != null) {
                // Chuyển dữ liệu sang đối tượng DTO và thêm vào danh sách
                getAllScheduleResponseDTOS.add(GetAllScheduleResponseDTO.builder()
                        .uuid(order.getUuid()) // Gán UUID đơn hàng
                        .customerName(order.getAccount().getUserProfile().getFullName()) // Gán tên khách hàng
                        .schedule(order.getScheduleAt()) // Gán thời gian lịch hẹn
                        .build());
            }
        });

        return getAllScheduleResponseDTOS; // Trả về danh sách DTO chứa các lịch hẹn phù hợp
    }
}