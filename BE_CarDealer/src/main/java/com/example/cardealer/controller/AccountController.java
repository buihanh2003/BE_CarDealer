// Khai báo package chứa controller
package com.example.cardealer.controller;

// Import các lớp cần dùng
import com.example.cardealer.enums.AccountRole; // Enum phân quyền người dùng
import com.example.cardealer.model.Account; // Entity Account
import com.example.cardealer.model.Car; // (Không dùng trong class này – có thể xóa)
import com.example.cardealer.model.CarImage; // (Không dùng – có thể xóa)
import com.example.cardealer.model.dto.AccountGetAllDTO; // DTO cho danh sách tài khoản
import com.example.cardealer.model.dto.AccountResponseSaveDTO; // DTO khi tạo/sửa tài khoản
import com.example.cardealer.model.dto.CarGetAllDTO; // (Không dùng – có thể xóa)
import com.example.cardealer.service.AccountService; // Service xử lý tài khoản

// Các annotation của Lombok để tạo constructor
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired; // Tự động inject bean
import org.springframework.http.ResponseEntity; // Trả về response HTTP
import org.springframework.web.bind.annotation.*; // Các annotation controller

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors; // (Không dùng – có thể xóa)

@AllArgsConstructor // Tạo constructor với tất cả tham số
@NoArgsConstructor  // Tạo constructor không tham số (thường không cần thiết nếu đã dùng Autowired)
@RestController // Đánh dấu đây là controller xử lý API
@RequestMapping("/api/account") // Tiền tố của tất cả endpoint là /api/account
public class AccountController {
    @Autowired
    AccountService accountService; // Inject service tài khoản

    @GetMapping
    public ResponseEntity<?> findAll() {
        List<AccountGetAllDTO> accountGetAllDTOS = new ArrayList<>();
        List<Account> accounts = accountService.findAll();

        // Convert danh sách Account sang DTO
        accounts.forEach(account -> {
            accountGetAllDTOS.add(AccountGetAllDTO.builder()
                    .id(account.getId())
                    .name(account.getUserProfile().getFullName()) // Lấy tên từ UserProfile
                    .username(account.getUsername())
                    .email(account.getEmail())
                    .phoneNumber(account.getUserProfile().getPhone())
                    .active(account.isEnabled())
                    .address(account.getUserProfile().getAddress())
                    .build());
        });

        return ResponseEntity.ok(accountGetAllDTOS); // Trả về danh sách
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable("id") Long id) {
        Optional<Account> accountOpt = accountService.findById(id);

        // Nếu tồn tại thì chuyển sang DTO và trả về
        if (accountOpt.isPresent()) {
            Account account = accountOpt.get();
            return ResponseEntity.ok(AccountGetAllDTO.builder()
                    .id(account.getId())
                    .name(account.getUserProfile().getFullName())
                    .username(account.getUsername())
                    .email(account.getEmail())
                    .phoneNumber(account.getUserProfile().getPhone())
                    .active(account.isEnabled())
                    .address(account.getUserProfile().getAddress())
                    .createdDateTime(account.getCreatedTime())
                    .build());
        }

        // Không tìm thấy
        return ResponseEntity.badRequest().body("Account not found");
    }


    @PostMapping
    public ResponseEntity<?> save(@RequestBody AccountResponseSaveDTO account) {
        // Tạo đối tượng Account từ DTO
        Account account1 = Account.builder().username(account.getUsername()).password(account.getPassword()).email(account.getEmail()).role(AccountRole.USER).enabled(account.isEnabled()).build();
        accountService.save(account1); // Gọi service lưu
        return ResponseEntity .ok(account); // Trả về thông tin vừa lưu
    }
    @PostMapping("/changeStatus")
    public ResponseEntity<?> changeStatusAccount(@RequestParam boolean isEnabled, @RequestParam Long accountId){
        Optional<Account> account = accountService.findById(accountId);

        if(account.isPresent()){
            account.get().setEnabled(isEnabled); // Cập nhật trạng thái
            accountService.save(account.get());  // Lưu lại
            return ResponseEntity.ok("Account status changed");
        }

        return ResponseEntity.ok("Account not found");
    }
    @GetMapping("email")
    public ResponseEntity<?> findIdByEmail(@RequestParam(value = "email") String email) {
        Optional<Account> account = accountService.findByEmail(email);

        // Nếu tìm thấy thì trả về dạng {"id": "123"}
        return account.map(value ->
                        ResponseEntity.ok("{\"id\" : " + "\"" + value.getId() + "\"}"))
                .orElseGet(() -> ResponseEntity.badRequest().body("Account not found"));
    }
    private List<AccountGetAllDTO> getAccountGetAllDTOS(List<Account> accounts) {
        List<AccountGetAllDTO> accountGetAllDTOs = new ArrayList<>();

        accounts.forEach(account -> {
            AccountGetAllDTO dto = AccountGetAllDTO.builder()
                    .id(account.getId())
                    .name(account.getName()) // Lưu ý: nếu account không có name riêng thì nên sửa lại getUserProfile().getFullName()
                    .username(account.getUsername())
                    .email(account.getEmail())
                    .build();
            accountGetAllDTOs.add(dto);
        });

        return accountGetAllDTOs;
    }
    @GetMapping("/search")
    public List<AccountGetAllDTO> search(@RequestParam String keyword) {
        List<Account> accounts = accountService.findByNameContaining(keyword); // Giả định tìm theo tên (hoặc fullName trong userProfile)
        return getAccountGetAllDTOS(accounts); // Dùng hàm hỗ trợ để convert DTO
    }
}
