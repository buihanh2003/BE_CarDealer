package com.example.cardealer.controller; // Khai báo package controller

import com.example.cardealer.model.Account; // Entity tài khoản
import com.example.cardealer.model.Orders; // (Import dư – không dùng)
import com.example.cardealer.model.PasswordResetToken; // Entity chứa token reset mật khẩu
import com.example.cardealer.model.UserProfile; // (Import dư – không dùng)
import com.example.cardealer.model.dto.LoginRequestDTO; // DTO nhận dữ liệu đăng nhập
import com.example.cardealer.repository.AccountRepository; // Repository thao tác với tài khoản
import com.example.cardealer.security.TokenProvider; // Custom JWT token provider
import com.example.cardealer.service.AccountService; // Service xử lý logic tài khoản
import com.example.cardealer.service.EmailService; // Service gửi email
import com.example.cardealer.service.PasswordResetTokenService; // Service quản lý token reset mật khẩu
import com.example.cardealer.utils.EmailUtils; // Utility để gửi email
import freemarker.template.Configuration; // Thư viện freemarker config để render template
import freemarker.template.Template; // Đối tượng template
import freemarker.template.TemplateException; // Exception khi render template
import lombok.AllArgsConstructor; // (Import dư – không dùng)
import lombok.RequiredArgsConstructor; // Tự động tạo constructor có @NonNull hoặc final
import org.springframework.beans.factory.annotation.Value; // Inject biến cấu hình
import org.springframework.http.HttpStatus; // Enum trạng thái HTTP
import org.springframework.http.ResponseEntity; // Đối tượng trả về REST response
import org.springframework.security.authentication.BadCredentialsException; // Exception khi xác thực thất bại
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Đối tượng đại diện thông tin đăng nhập
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder; // Đối tượng xác thực từ Spring Security
import org.springframework.security.core.Authentication; // Đại diện phiên xác thực thành công
import org.springframework.security.core.context.SecurityContextHolder; // Giữ thông tin người dùng đăng nhập
import org.springframework.security.crypto.password.PasswordEncoder; // Encode mật khẩu
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils; // Render template thành chuỗi HTML
import org.springframework.util.StringUtils; // (Import dư – không dùng)
import org.springframework.web.bind.annotation.*; // Annotation REST controller

import java.io.IOException; // Exception khi thao tác file
import java.time.LocalDateTime; // Xử lý thời gian
import java.time.format.DateTimeFormatter; // (Import dư – không dùng)
import java.util.*; // Import các lớp như Map, List, UUID...

@RestController // Đánh dấu là REST Controller
@RequestMapping("api/login") // Gốc của API là /api/login
@RequiredArgsConstructor // Tự động tạo constructor cho các trường final
public class LoginController {

    private final AuthenticationManagerBuilder authenticationManagerBuilder; // Dùng để xác thực đăng nhập
    private final TokenProvider tokenProvider; // Custom class tạo JWT
    private final AccountRepository accountRepository; // Repository truy xuất Account
    private final AccountService accountService; // Service xử lý logic tài khoản
    private final PasswordResetTokenService passwordResetTokenService; // Quản lý token reset mật khẩu
    private final Configuration configuration; // Cấu hình Freemarker
    private final EmailService emailService; // Gửi email
    private final PasswordEncoder passwordEncoder; // Mã hóa mật khẩu

    @Value(value = "${front-end.url}") // Inject URL frontend từ application.yml
    private String urlFront;

    @PostMapping // POST /api/login
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO loginRequestDTO) {
        try {
            // Tạo authentication token từ email và password
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(loginRequestDTO.getEmail(), loginRequestDTO.getPassword());

            // Thực hiện xác thực thông qua AuthenticationManager
            Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);

            // Gán thông tin người dùng vào SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Tạo JWT token
            String jwt = tokenProvider.createToken(authentication);

            // Trả về token trong JSON
            return ResponseEntity.ok("{\"token\" : " + "\"" + jwt + "\"}");
        } catch (BadCredentialsException ex) {
            // Nếu thông tin sai, trả về lỗi 401
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Tài khoản hoặc mật khẩu không chính xác");
        }
    }

    @PostMapping("/forgot-password") // POST /api/login/forgot-password
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request)
            throws TemplateException, IOException {
        // Lấy email từ request
        String email = request.get("email");

        // Tìm người dùng theo email
        Account user = accountService.findByEmail(email).orElse(null);
        if (user == null)
            return ResponseEntity.badRequest().body("Không tìm thấy email!");

        // Tạo mã token ngẫu nhiên
        String token = UUID.randomUUID().toString();

        // Tạo và lưu token đặt lại mật khẩu
        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setToken(token);
        resetToken.setUser(user);
        resetToken.setExpiryDate(LocalDateTime.now().plusMinutes(15)); // Hạn trong 15 phút
        passwordResetTokenService.save(resetToken);

        // Gửi email đặt lại mật khẩu
        sendResetPasswordEmail(email, token);

        return ResponseEntity.ok("Đã gửi email đặt lại mật khẩu!");
    }

    private void sendResetPasswordEmail(String email, String token)
            throws IOException, TemplateException {
        String subject = "Reset password CarDealer"; // Tiêu đề email

        // Lấy template freemarker
        Template mailTemplate = configuration.getTemplate("ResetPassword.ftl");

        // Gán biến cho template
        Map<String, String> params = new HashMap<>();
        params.put("link", urlFront + "matkhaumoi.html?token=" + token); // Gắn link có token

        // Render HTML từ template và biến
        String content = FreeMarkerTemplateUtils.processTemplateIntoString(mailTemplate, params);

        // Gửi email
        boolean sendMailCheck = EmailUtils.sendEmail(emailService, subject,
                Collections.singletonList(email),
                null,
                null,
                content
        );
    }

    @PostMapping("/reset-password") // POST /api/login/reset-password
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String token = request.get("token"); // Token reset được gửi
        String newPassword = request.get("newPassword"); // Mật khẩu mới

        // Tìm token trong DB
        PasswordResetToken resetToken = passwordResetTokenService.findByToken(token).orElse(null);

        // Kiểm tra token hợp lệ và còn hạn không
        if (resetToken == null || resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("Token không hợp lệ hoặc đã hết hạn");
        }

        // Lấy user từ token
        Account user = resetToken.getUser();

        // Mã hóa và cập nhật mật khẩu mới
        user.setPassword(passwordEncoder.encode(newPassword));
        accountService.save(user);

        // Xóa token sau khi dùng
        passwordResetTokenService.delete(resetToken);

        return ResponseEntity.ok("Đặt lại mật khẩu thành công!");
    }
}
