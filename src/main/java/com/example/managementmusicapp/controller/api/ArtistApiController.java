package com.example.managementmusicapp.controller.api;

import com.example.managementmusicapp.dto.ArtistDTO;
import com.example.managementmusicapp.dto.PageResponseDTO;
import com.example.managementmusicapp.service.ArtistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/artists")
public class ArtistApiController {

    @Autowired
    private ArtistService artistService;

    /**
     * API Lấy danh sách nghệ sĩ (Phân trang, tìm kiếm)
     * GET /api/v1/artists?name=...&page=0&size=10
     */
    @GetMapping
    public ResponseEntity<PageResponseDTO<ArtistDTO>> getAllArtists(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String bio,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,desc") String[] sort) {

        // Logic xử lý Pageable
        String sortField = sort[0];
        String sortDirection = sort[1];
        Sort.Direction direction = sortDirection.equals("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sortOrder = Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(page, size, sortOrder);

        PageResponseDTO<ArtistDTO> response = artistService.findAdvancedApi(name, bio, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * API Lấy chi tiết 1 nghệ sĩ
     * GET /api/v1/artists/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ArtistDTO> getArtistById(@PathVariable Long id) {
        // (Chúng ta sẽ cần thêm method 'findDtoById' vào ArtistService)
        ArtistDTO artistDTO = artistService.findDtoById(id);
        return ResponseEntity.ok(artistDTO);
    }
}
