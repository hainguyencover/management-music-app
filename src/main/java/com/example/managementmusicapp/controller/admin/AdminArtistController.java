package com.example.managementmusicapp.controller.admin;

import com.example.managementmusicapp.entity.Artist;
import com.example.managementmusicapp.exception.ResourceNotFoundException;
import com.example.managementmusicapp.service.ArtistService;
import com.example.managementmusicapp.service.storage.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/artists")
public class AdminArtistController {
    private final ArtistService artistService;

    private final FileStorageService fileStorageService;

    public AdminArtistController(ArtistService artistService, FileStorageService fileStorageService) {
        this.artistService = artistService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public ModelAndView listArtists(@RequestParam(defaultValue = "") String q,
                                    @RequestParam(defaultValue = "id") String sort,
                                    @RequestParam(defaultValue = "asc") String dir,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "5") int size) {
        // 1. Gọi service với đúng tham số
        Page<Artist> artistPage = artistService.findAll(q, sort, dir, page, size);

        // 2. Tạo ModelAndView
        ModelAndView mav = new ModelAndView("admin/artist-list");

        // 3. Đưa các đối tượng cần thiết ra view
        mav.addObject("artistPage", artistPage); // Page object (chứa content, totalPages, ...)
        mav.addObject("q", q);
        mav.addObject("sort", sort);
        mav.addObject("dir", dir);
        // Không cần thêm 'page', 'size' vì 'artistPage' đã chứa thông tin đó

        return mav;
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("artist", new Artist());
        model.addAttribute("pageTitle", "Thêm mới Nghệ sĩ");
        return "admin/artist-form";  // Template: artist-form.html
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        // Tìm artist theo id, nếu không thấy thì báo lỗi (cách xử lý đơn giản)
        Artist artist = artistService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nghệ sĩ với ID:" + id));
        model.addAttribute("artist", artist);
        model.addAttribute("pageTitle", "Chỉnh sửa Nghệ sĩ");
        return "admin/artist-form";
    }

    @PostMapping("/save")
    public String saveArtist(@ModelAttribute("artist") Artist artist,
                             BindingResult bindingResult,
                             @RequestParam("imageFile") MultipartFile imageFile, // Nhận file ảnh
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", "Lỗi Form");
            return "admin/artist-form";
        }

        // Xử lý Upload file ảnh
        if (imageFile != null && !imageFile.isEmpty()) {
            String imageUrl = fileStorageService.storeFile(imageFile, "images");
            artist.setImageUrl(imageUrl);
        }
        artistService.save(artist);
        // Gửi thông báo thành công
        redirectAttributes.addFlashAttribute("successMessage", "Lưu nghệ sĩ thành công!");
        return "redirect:/admin/artists";
    }

    @GetMapping("/delete/{id}")
    public String deleteArtist(@PathVariable("id") Long id,
                               RedirectAttributes redirectAttributes) {
        try {
            artistService.deleteById(id);
            // Gửi thông báo thành công
            redirectAttributes.addFlashAttribute("successMessage", "Xóa nghệ sĩ thành công!");
        } catch (Exception e) {
            // Gửi thông báo lỗi
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/artists";
    }
}
