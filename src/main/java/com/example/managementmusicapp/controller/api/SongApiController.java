package com.example.managementmusicapp.controller.api;

import com.example.managementmusicapp.dto.PageResponseDTO;
import com.example.managementmusicapp.dto.SongCreateUpdateDTO;
import com.example.managementmusicapp.dto.SongDTO;
import com.example.managementmusicapp.service.SongService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal; // Dùng để lấy user

@RestController
@RequestMapping("/api/v1/songs")
public class SongApiController {

    @Autowired
    private SongService songService;

    /**
     * API Lấy danh sách bài hát (Công khai)
     * GET /api/v1/songs
     */
    @GetMapping
    public ResponseEntity<PageResponseDTO<SongDTO>> getAllSongs(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String artistName,
            @RequestParam(required = false) String genreName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String[] sort) {

        // (Logic Pageable y hệt 2 controller trên)
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.fromString(sort[1]), sort[0]));

        PageResponseDTO<SongDTO> response = songService.findAdvancedApi(title, artistName, genreName, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * API Lấy chi tiết 1 bài hát (Công khai)
     * GET /api/v1/songs/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<SongDTO> getSongById(@PathVariable Long id) {
        SongDTO songDTO = songService.findDtoById(id); // Cần thêm method này vào Service
        return ResponseEntity.ok(songDTO);
    }

    /**
     * API Tạo bài hát mới (Yêu cầu xác thực)
     * POST /api/v1/songs
     * Dùng @ModelAttribute và @RequestParam để nhận DTO + File
     */
    @PostMapping
    public ResponseEntity<SongDTO> createSong(
            @Valid @ModelAttribute SongCreateUpdateDTO songDto,
            @RequestParam("audioFile") MultipartFile audioFile,
            Principal principal) { // Lấy user đang đăng nhập

        String username = principal.getName();
        SongDTO newSong = songService.createSong(songDto, audioFile, username);
        return new ResponseEntity<>(newSong, HttpStatus.CREATED);
    }

    /**
     * API Cập nhật bài hát (Yêu cầu xác thực & sở hữu)
     * PUT /api/v1/songs/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<SongDTO> updateSong(
            @PathVariable Long id,
            @Valid @ModelAttribute SongCreateUpdateDTO songDto,
            @RequestParam(value = "audioFile", required = false) MultipartFile audioFile,
            Principal principal) {

        String username = principal.getName();
        SongDTO updatedSong = songService.updateSong(id, songDto, audioFile, username);
        return ResponseEntity.ok(updatedSong);
    }

    /**
     * API Xóa bài hát (Yêu cầu xác thực & sở hữu)
     * DELETE /api/v1/songs/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteSong(
            @PathVariable Long id,
            Principal principal) {

        String username = principal.getName();
        songService.deleteSong(id, username);
        return ResponseEntity.ok("Xóa bài hát thành công.");
    }

    @GetMapping("/my-songs")
    public ResponseEntity<PageResponseDTO<SongDTO>> getMySongs(
            // Dùng Principal để lấy user từ JWT Token
            Principal principal,

            // Nhận các tham số phân trang (nếu frontend gửi)
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String[] sort) {

        // 1. Lấy username của user đã xác thực
        String username = principal.getName();

        // 2. Xử lý Pageable
        String sortField = sort[0];
        String sortDirection = sort[1];
        Sort.Direction direction = sortDirection.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sortOrder = Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        // 3. Gọi service mới
        PageResponseDTO<SongDTO> response = songService.findSongsByUsername(username, pageable);

        return ResponseEntity.ok(response);
    }
}
