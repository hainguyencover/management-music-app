package com.example.managementmusicapp.controller.admin;

import com.example.managementmusicapp.entity.Song;
import com.example.managementmusicapp.entity.User;
import com.example.managementmusicapp.repository.UserRepository;
import com.example.managementmusicapp.service.ArtistService;
import com.example.managementmusicapp.service.GenreService;
import com.example.managementmusicapp.service.SongService;
import com.example.managementmusicapp.service.UserService;
import com.example.managementmusicapp.service.storage.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/admin/songs")
public class AdminSongController {
    private final SongService songService;
    private final ArtistService artistService;
    private final GenreService genreService;
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;

    public AdminSongController(SongService songService,
                               ArtistService artistService,
                               GenreService genreService,
                               FileStorageService fileStorageService,
                               UserRepository userRepository) {
        this.songService = songService;
        this.artistService = artistService;
        this.genreService = genreService;
        this.fileStorageService = fileStorageService;
        this.userRepository = userRepository;
    }

    // Hàm chung để load dữ liệu cho form (dropdown, checkbox)
    private void loadFormDependencies(Model model) {
        model.addAttribute("allArtists", artistService.findAll());
        model.addAttribute("allGenres", genreService.findAll());
    }

    @GetMapping
    public ModelAndView listSongs(@RequestParam(defaultValue = "") String q,
                                  @RequestParam(defaultValue = "id") String sort,
                                  @RequestParam(defaultValue = "asc") String dir,
                                  @RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "5") int size) {
        Page<Song> songPage = songService.findAll(q, sort, dir, page, size);

        ModelAndView mav = new ModelAndView("admin/song-list");
        mav.addObject("songPage", songPage);
        mav.addObject("q", q);
        mav.addObject("sort", sort);
        mav.addObject("dir", dir);

        return mav;
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("song", new Song());
        loadFormDependencies(model);
        model.addAttribute("pageTitle", "Thêm mới Bài hát");
        return "admin/song-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Song song = songService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid song Id:" + id));
        model.addAttribute("song", song);
        loadFormDependencies(model); // Load artist và genre
        model.addAttribute("pageTitle", "Chỉnh sửa Bài hát");
        return "admin/song-form";
    }

    @PostMapping("/save")
    public String saveSong(@ModelAttribute("song") Song song,
                           BindingResult bindingResult,
                           @RequestParam("audioFile") MultipartFile audioFile,
                           @RequestParam("imageFile") MultipartFile imageFile,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            loadFormDependencies(model);
            return "admin/song-form";
        }

        // Xử lý Upload file audio
        if (audioFile != null && !audioFile.isEmpty()) {
            String audioUrl = fileStorageService.storeFile(audioFile, "audio");
            song.setAudioUrl(audioUrl);
        }

        // Xử lý upload Ảnh (Code mới)
        if (imageFile != null && !imageFile.isEmpty()) {
            // Lưu vào thư mục con "images-song"
            String imageUrl = fileStorageService.storeFile(imageFile, "images-song");
            song.setImageUrl(imageUrl); // <-- Gán ảnh bìa cho bài hát
        }

        songService.save(song);
        redirectAttributes.addFlashAttribute("successMessage", "Lưu bài hát thành công!"); // <-- Thêm
        return "redirect:/admin/songs";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) { // <-- Thêm
        try {
            songService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa bài hát thành công!"); // <-- Thêm
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage()); // <-- Thêm
        }
        return "redirect:/admin/songs";
    }


}
