package com.example.managementmusicapp.controller.api;

import com.example.managementmusicapp.dto.GenreDTO;
import com.example.managementmusicapp.dto.PageResponseDTO;
import com.example.managementmusicapp.entity.Genre;
import com.example.managementmusicapp.service.GenreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/genres")
public class GenreApiController {

    @Autowired
    private GenreService genreService;

    /**
     * API Lấy danh sách thể loại (Phân trang, tìm kiếm)
     * GET /api/v1/genres?name=...&page=0&size=10
     */
    @GetMapping
    public ResponseEntity<PageResponseDTO<GenreDTO>> getAllGenres(
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String[] sort) {

        // Logic xử lý Pageable
        String sortField = sort[0];
        String sortDirection = sort[1];
        Sort.Direction direction = sortDirection.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sortOrder = Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        PageResponseDTO<GenreDTO> response = genreService.findAdvancedApi(name, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * API Lấy chi tiết 1 thể loại
     * GET /api/v1/genres/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<GenreDTO> getGenreById(@PathVariable Long id) {
        // (Chúng ta sẽ cần thêm method 'findDtoById' vào GenreService)
        GenreDTO genreDTO = genreService.findDtoById(id);
        return ResponseEntity.ok(genreDTO);
    }
}
