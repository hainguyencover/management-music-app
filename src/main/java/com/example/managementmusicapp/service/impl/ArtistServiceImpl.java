package com.example.managementmusicapp.service.impl;

import com.example.managementmusicapp.dto.ArtistDTO;
import com.example.managementmusicapp.dto.PageResponseDTO;
import com.example.managementmusicapp.entity.Artist;
import com.example.managementmusicapp.exception.ResourceNotFoundException;
import com.example.managementmusicapp.mapper.ArtistMapper;
import com.example.managementmusicapp.repository.ArtistRepository;
import com.example.managementmusicapp.service.ArtistService;
import com.example.managementmusicapp.service.storage.FileStorageService;
import com.example.managementmusicapp.specification.ArtistSpecification;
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
public class ArtistServiceImpl implements ArtistService {
    @Autowired // Tiêm (Inject) ArtistRepository vào
    private ArtistRepository artistRepository;

    @Autowired
    private ArtistSpecification artistSpecification;

    @Autowired
    private ArtistMapper artistMapper;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    public List<Artist> findAll() {
        return artistRepository.findAll();
    }

    @Override
    public Optional<Artist> findById(Long id) {
        return artistRepository.findById(id);
    }

    @Override
    public Artist save(Artist artist) {
        // (Sau này có thể thêm logic validation phức tạp ở đây)
        return artistRepository.save(artist);
    }

    @Override
    public void deleteById(Long id) {
        // 1. Tìm nghệ sĩ
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nghệ sĩ với ID: " + id));

        // 2. Lấy đường dẫn ảnh
        String imageUrl = artist.getImageUrl();

        // 3. Xóa ảnh khỏi file system (nếu có)
        fileStorageService.deleteFile(imageUrl);

        // 4. Xóa nghệ sĩ khỏi database
        artistRepository.delete(artist);
    }

    @Override
    public Page<Artist> findAll(String q, String sort, String dir, int page, int size) {
        // 1. Xử lý Sắp xếp (Sort)
        Sort.Direction direction = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sortOrder = Sort.by(direction, sort);

        // 2. Xử lý Phân trang (Pageable) - QUAN TRỌNG: page - 1
        // Vì tham số 'page' của bạn là 1-based, nhưng PageRequest là 0-based
        Pageable pageable = PageRequest.of(page - 1, size, sortOrder);

        // 3. Xử lý Tìm kiếm (Specification với 'q')
        Specification<Artist> spec = (root, query, cb) -> {
            if (!StringUtils.hasText(q)) {
                return cb.conjunction(); // Tương đương 1=1 (không lọc)
            }
            String keyword = "%" + q.toLowerCase() + "%";
            // Tìm 'q' trong 'name' HOẶC 'bio'
            return cb.or(
                    cb.like(cb.lower(root.get("name")), keyword),
                    cb.like(cb.lower(root.get("bio")), keyword)
            );
        };

        // 4. Gọi Repository
        return artistRepository.findAll(spec, pageable);
    }

    @Override
    public long count() {
        return artistRepository.count(); // Rất đơn giản!
    }

    @Override
    public ArtistDTO findDtoById(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nghệ sĩ với ID: " + id));

        // Chuyển Entity -> DTO
        return artistMapper.toDTO(artist);
    }

    @Override
    public PageResponseDTO<ArtistDTO> findAdvancedApi(String name, String bio, Pageable pageable) {

        // 1. Xây dựng câu WHERE động
        Specification<Artist> spec = Specification.where(artistSpecification.hasName(name));

        // 2. Gọi Repository
        Page<Artist> artistPage = artistRepository.findAll(spec, pageable);

        // 3. Chuyển đổi List<Artist> sang List<ArtistDTO>
        List<ArtistDTO> dtoList = artistPage.getContent().stream()
                .map(artistMapper::toDTO)
                .collect(Collectors.toList());

        // 4. Đóng gói vào PageResponseDTO và trả về
        return new PageResponseDTO<>(
                dtoList,
                artistPage.getNumber(),
                artistPage.getSize(),
                artistPage.getTotalElements(),
                artistPage.getTotalPages(),
                artistPage.isLast()
        );
    }
}
