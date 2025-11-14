package com.example.managementmusicapp.controller.admin;

import com.example.managementmusicapp.entity.Genre;
import com.example.managementmusicapp.service.GenreService;
import com.example.managementmusicapp.service.storage.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/genres")
public class AdminGenreController {
    private final GenreService genreService;

    private final FileStorageService fileStorageService;

    public AdminGenreController(GenreService genreService, FileStorageService fileStorageService) {
        this.genreService = genreService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public ModelAndView listGenres(@RequestParam(defaultValue = "") String q,
                                   @RequestParam(defaultValue = "id") String sort,
                                   @RequestParam(defaultValue = "asc") String dir,
                                   @RequestParam(defaultValue = "1") int page,
                                   @RequestParam(defaultValue = "5") int size) {
        Page<Genre> genrePage = genreService.findAll(q, sort, dir, page, size);

        ModelAndView mav = new ModelAndView("admin/genre-list");
        mav.addObject("genrePage", genrePage);
        mav.addObject("q", q);
        mav.addObject("sort", sort);
        mav.addObject("dir", dir);

        return mav;
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("genre", new Genre());
        model.addAttribute("pageTitle", "Thêm mới Thể loại");
        return "admin/genre-form";  // Template: genre-form.html (form đơn giản: name, description)
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Genre genre = genreService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid genre Id:" + id));
        model.addAttribute("genre", genre);
        model.addAttribute("pageTitle", "Chỉnh sửa Thể loại");
        return "admin/genre-form";
    }

    @PostMapping("/save")
    public String saveGenre(@ModelAttribute("genre") Genre genre,
                            BindingResult bindingResult,
                            @RequestParam("imageFile") MultipartFile imageFile, // <-- Thêm file
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("pageTitle", genre.getId() == null ? "Thêm mới" : "Chỉnh sửa");
            return "admin/genre-form";
        }

        // Xử lý upload ảnh
        if (imageFile != null && !imageFile.isEmpty()) {
            // Lưu vào thư mục con "images-genre" (bạn có thể tự chọn tên)
            String imageUrl = fileStorageService.storeFile(imageFile, "images-genre");
            genre.setImageUrl(imageUrl);
        }

        genreService.save(genre);
        redirectAttributes.addFlashAttribute("successMessage", "Lưu thể loại thành công!"); // <-- Thêm
        return "redirect:/admin/genres";
    }

    @GetMapping("/delete/{id}")
    public String deleteGenre(@PathVariable("id") Long id,
                              RedirectAttributes redirectAttributes) {
        try {
            genreService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa thể loại thành công!"); // <-- Thêm
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage()); // <-- Thêm
        }
        return "redirect:/admin/genres";
    }

}
