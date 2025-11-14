package com.example.managementmusicapp.controller;

import com.example.managementmusicapp.dto.UserRegistrationDto;
import com.example.managementmusicapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/register")
public class RegistrationController {

    @Autowired
    private UserService userService;

    // Hiển thị form đăng ký
    @GetMapping
    public String showRegistrationForm(Model model) {
        // Gửi 1 DTO rỗng sang view để Thymeleaf 'bind'
        model.addAttribute("userDto", new UserRegistrationDto());
        return "register"; // Trả về file register.html
    }

    // Xử lý đăng ký
    @PostMapping
    public String registerUserAccount(@ModelAttribute("userDto") UserRegistrationDto userDto,
                                      RedirectAttributes redirectAttributes) {
        try {
            userService.registerNewUser(userDto);

            // Gửi thông báo thành công sang trang login
            redirectAttributes.addFlashAttribute("successMessage", "Đăng ký thành công! Vui lòng đăng nhập.");
            return "redirect:/login"; // Chuyển về trang login

        } catch (Exception e) {
            // Gửi thông báo lỗi trở lại form
            // 'addFlashAttribute' giữ message qua 1 lần redirect
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/register";
        }
    }
}
