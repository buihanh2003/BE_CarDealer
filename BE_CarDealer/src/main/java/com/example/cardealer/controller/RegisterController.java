// Khai báo package cho controller
package com.example.cardealer.controller;

// Import các class cần thiết
import com.example.cardealer.enums.AccountRole; // Enum định nghĩa vai trò người dùng
import com.example.cardealer.model.Account; // Entity tài khoản
import com.example.cardealer.model.UserProfile; // Entity thông tin người dùng
import com.example.cardealer.model.dto.RegisterRequestDTO; // DTO cho request đăng ký
import com.example.cardealer.model.dto.RegisterResponseDTO; // DTO cho response đăng ký
import com.example.cardealer.service.AccountService; // Service xử lý tài khoản
import com.example.cardealer.service.UserProfileService; // Service xử lý thông tin người dùng
import lombok.AllArgsConstructor; // Tự động tạo constructor có tất cả tham số
import org.springframework.http.ResponseEntity; // Đối tượng trả về HTTP response
import org.springframework.security.crypto.password.PasswordEncoder; // Dùng để mã hóa mật khẩu
import org.springframework.web.bind.annotation.*;

import java.util.Optional; // Optional để kiểm tra null

// Định nghĩa route gốc cho controller này là "api/register"
@RequestMapping("api/register")
// Đánh dấu đây là một REST controller
@RestController
// Tự động inject các dependency thông qua constructor
@AllArgsConstructor
public class RegisterController {

    // Inject AccountService để thao tác với tài khoản
    private final AccountService accountService;

    // Inject UserProfileService để thao tác với thông tin người dùng
    private final UserProfileService userProfileService;

    // Inject PasswordEncoder để mã hóa mật khẩu
    private final PasswordEncoder passwordEncoder;

    // API đăng ký tài khoản mới
    @PostMapping
    public ResponseEntity<?> register(@RequestBody RegisterRequestDTO registerRequestDTO) {
        // Kiểm tra xem email đã tồn tại trong hệ thống hay chưa
        Optional<Account> account = accountService.findByEmail(registerRequestDTO.getEmail());
        if (account.isPresent()) {
            // Nếu email đã tồn tại, trả về thông báo lỗi với mã 1
            RegisterResponseDTO registerResponseDTO = RegisterResponseDTO.builder()
                    .resultCode(1)
                    .message("Email already exists")
                    .build();
            return ResponseEntity.ok(registerResponseDTO);
        } else {
            // Nếu email chưa tồn tại, tiến hành tạo UserProfile mới
            UserProfile userProfile = UserProfile.builder()
                    .fullName(registerRequestDTO.getFullName()) // Họ tên người dùng
                    .address(registerRequestDTO.getAddress()) // Địa chỉ
                    .phone(registerRequestDTO.getPhoneNumber()) // Số điện thoại
                    .dateOfBirth(registerRequestDTO.getDob()) // Ngày sinh
                    .build();

            // Lưu thông tin userProfile vào DB
            userProfile = userProfileService.save(userProfile);

            // Tạo tài khoản mới với thông tin đã đăng ký
            Account account1 = Account.builder()
                    .email(registerRequestDTO.getEmail()) // Email đăng ký
                    .password(passwordEncoder.encode(registerRequestDTO.getPassword())) // Mã hóa mật khẩu
                    .role(AccountRole.USER) // Gán quyền mặc định là USER
                    .username(registerRequestDTO.getUsername()) // Tên đăng nhập
                    .enabled(true) // Cho phép hoạt động
                    .userProfile(userProfile) // Gán thông tin người dùng
                    .build();

            // Lưu tài khoản vào DB
            accountService.save(account1);

            // Trả về kết quả đăng ký thành công
            RegisterResponseDTO registerResponseDTO = RegisterResponseDTO.builder()
                    .resultCode(0)
                    .message("Registered Successfully")
                    .build();
            return ResponseEntity.ok(registerResponseDTO);
        }
    }
}

