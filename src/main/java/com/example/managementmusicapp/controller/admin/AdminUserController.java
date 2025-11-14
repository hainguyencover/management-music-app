package com.example.managementmusicapp.controller.admin;

import com.example.managementmusicapp.entity.User;
import com.example.managementmusicapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users") // Đảm bảo URL này được bảo vệ bởi ROLE_ADMIN
public class AdminUserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ModelAndView list(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String dir,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size) {

        Page<User> userPage = userService.findAll(q, sort, dir, page, size);

        ModelAndView mav = new ModelAndView("admin/user-list");
        mav.addObject("userPage", userPage);
        mav.addObject("q", q);
        mav.addObject("sort", sort);
        mav.addObject("dir", dir);

        return mav;
    }

    /**
     * Endpoint để xử lý việc Khóa / Mở khóa
     * Sẽ được gọi bởi URL: /admin/users/toggle/{id}
     */
    @GetMapping("/toggle/{id}")
    public String toggleUserStatus(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {

        try {
            userService.toggleUserStatus(id);
            // Gửi thông báo thành công về trang list
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật trạng thái người dùng thành công!");
        } catch (Exception e) {
            // Gửi thông báo lỗi về trang list
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }

        // Quay trở lại trang danh sách user
        return "redirect:/admin/users";
    }
}
