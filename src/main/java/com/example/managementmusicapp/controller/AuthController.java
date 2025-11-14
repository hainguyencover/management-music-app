package com.example.managementmusicapp.controller;

import com.example.managementmusicapp.service.ArtistService;
import com.example.managementmusicapp.service.GenreService;
import com.example.managementmusicapp.service.SongService;
import com.example.managementmusicapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    private final UserService userService;
    private final SongService songService;
    private final ArtistService artistService;
    private final GenreService genreService;

    public AuthController(GenreService genreService, ArtistService artistService, SongService songService, UserService userService) {
        this.genreService = genreService;
        this.artistService = artistService;
        this.songService = songService;
        this.userService = userService;
    }

    // Trả về trang login.html khi truy cập /login
    @GetMapping("/login")
    public String loginPage() {
        return "login"; // Tên của file login.html trong templates
    }

    // Tạo tạm một trang dashboard cho admin
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {

        // 4. Lấy dữ liệu thống kê
        long totalUsers = userService.count();
        long totalSongs = songService.count();
        long totalArtists = artistService.count();
        long totalGenres = genreService.count();

        // 5. Đẩy dữ liệu ra view
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalSongs", totalSongs);
        model.addAttribute("totalArtists", totalArtists);
        model.addAttribute("totalGenres", totalGenres);

        return "admin/dashboard"; // Tên file: templates/admin/dashboard.html
    }
}
