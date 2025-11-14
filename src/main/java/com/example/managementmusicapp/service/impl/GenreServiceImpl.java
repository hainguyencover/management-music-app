package com.example.managementmusicapp.service.impl;

import com.example.managementmusicapp.dto.GenreDTO;
import com.example.managementmusicapp.dto.PageResponseDTO;
import com.example.managementmusicapp.entity.Genre;
import com.example.managementmusicapp.exception.ResourceNotFoundException;
import com.example.managementmusicapp.mapper.GenreMapper;
import com.example.managementmusicapp.repository.GenreRepository;
import com.example.managementmusicapp.service.GenreService;
import com.example.managementmusicapp.service.storage.FileStorageService;
import com.example.managementmusicapp.specification.GenreSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class GenreServiceImpl implements GenreService {
    private final GenreRepository genreRepository;

    @Autowired
    private FileStorageService fileStorageService;

    public GenreServiceImpl(GenreRepository genreRepository) {
        this.genreRepository = genreRepository;
    }

    @Autowired
    private GenreSpecification genreSpecification;
    @Autowired
    private GenreMapper genreMapper;

    @Override
    public List<Genre> findAll() {
        return genreRepository.findAll();
    }

    @Override
    public Optional<Genre> findById(Long id) {
        return genreRepository.findById(id);
    }

    @Override
    public Genre save(Genre genre) {
        return genreRepository.save(genre);
    }

    @Override
    public void deleteById(Long id) {
        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thể loại với ID: " + id));

        // 2. Lấy đường dẫn ảnh
        String imageUrl = genre.getImageUrl();

        // 3. Xóa ảnh khỏi file system (nếu có)
        fileStorageService.deleteFile(imageUrl);

        // 4. Xóa nghệ sĩ khỏi database
        genreRepository.delete(genre);
    }

    @Override
    public Page<Genre> findAll(String q, String sort, String dir, int page, int size) {
        Sort.Direction direction = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sortOrder = Sort.by(direction, sort);
        Pageable pageable = PageRequest.of(page - 1, size, sortOrder);

        Specification<Genre> spec = (root, query, cb) -> {
            if (!StringUtils.hasText(q)) {
                return cb.conjunction();
            }
            // Chỉ tìm trong 'name'
            String keyword = "%" + q.toLowerCase() + "%";
            return cb.like(cb.lower(root.get("name")), keyword);
        };

        return genreRepository.findAll(spec, pageable);
    }

    @Override
    public long count() {
        return genreRepository.count(); // Rất đơn giản!
    }

    @Override
    public GenreDTO findDtoById(Long id) {
        Genre genre = genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thể loại với ID: " + id));

        return genreMapper.toDTO(genre);
    }

    @Override
    public PageResponseDTO<GenreDTO> findAdvancedApi(String name, Pageable pageable) {

        // 1. Xây dựng câu WHERE động
        Specification<Genre> spec = Specification.where(genreSpecification.hasName(name));

        // 2. Gọi Repository
        Page<Genre> genrePage = genreRepository.findAll(spec, pageable);

        // 3. Chuyển đổi List<Genre> sang List<GenreDTO>
        List<GenreDTO> dtoList = genrePage.getContent().stream()
                .map(genreMapper::toDTO)
                .collect(Collectors.toList());

        // 4. Đóng gói vào PageResponseDTO và trả về
        return new PageResponseDTO<>(
                dtoList,
                genrePage.getNumber(),
                genrePage.getSize(),
                genrePage.getTotalElements(),
                genrePage.getTotalPages(),
                genrePage.isLast()
        );
    }
}
