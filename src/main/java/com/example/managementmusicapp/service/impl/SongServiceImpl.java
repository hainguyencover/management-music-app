package com.example.managementmusicapp.service.impl;

import com.example.managementmusicapp.dto.PageResponseDTO;
import com.example.managementmusicapp.dto.SongCreateUpdateDTO;
import com.example.managementmusicapp.dto.SongDTO;
import com.example.managementmusicapp.entity.Artist;
import com.example.managementmusicapp.entity.Genre;
import com.example.managementmusicapp.entity.Song;
import com.example.managementmusicapp.entity.User;
import com.example.managementmusicapp.exception.ResourceNotFoundException;
import com.example.managementmusicapp.mapper.SongMapper;
import com.example.managementmusicapp.repository.ArtistRepository;
import com.example.managementmusicapp.repository.GenreRepository;
import com.example.managementmusicapp.repository.SongRepository;
import com.example.managementmusicapp.repository.UserRepository;
import com.example.managementmusicapp.service.SongService;
import com.example.managementmusicapp.service.storage.FileStorageService;
import com.example.managementmusicapp.specification.SongSpecification;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SongServiceImpl implements SongService {
    @Autowired
    private SongRepository songRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ArtistRepository artistRepository;
    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private SongSpecification songSpecification;
    @Autowired
    private SongMapper songMapper;
    @Autowired
    private FileStorageService fileStorageService;

    @Override
    public List<Song> findAll() {
        return songRepository.findAll();
    }

    @Override
    public Optional<Song> findById(Long id) {
        return songRepository.findById(id);
    }

    @Override
    public Song save(Song song) {
        // Logic nghiệp vụ phức tạp có thể thêm ở đây
        // Ví dụ: kiểm tra xem artistId có tồn tại không
        return songRepository.save(song);
    }

    @Override
    public void deleteById(Long id) {
        // 1. Tìm bài hát
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài hát với ID: " + id));

        // 2. Lấy cả 2 đường dẫn
        String audioUrl = song.getAudioUrl();
        String imageUrl = song.getImageUrl();

        // 3. Xóa cả 2 file (nếu có)
        fileStorageService.deleteFile(audioUrl);
        fileStorageService.deleteFile(imageUrl);

        // 4. Xóa bài hát khỏi database
        songRepository.delete(song);
    }

    @Override
    public Page<Song> findAll(String q, String sort, String dir, int page, int size) {
        Sort.Direction direction = "asc".equalsIgnoreCase(dir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sortOrder = Sort.by(direction, sort);
        Pageable pageable = PageRequest.of(page - 1, size, sortOrder);

        Specification<Song> spec = (root, query, cb) -> {
            if (!StringUtils.hasText(q)) {
                return cb.conjunction();
            }
            // Join với Artist để tìm theo tên nghệ sĩ
            Join<Song, Artist> artistJoin = root.join("artist", JoinType.LEFT);
            String keyword = "%" + q.toLowerCase() + "%";

            // Tìm 'q' trong 'title' (bài hát) HOẶC 'name' (nghệ sĩ)
            return cb.or(
                    cb.like(cb.lower(root.get("title")), keyword),
                    cb.like(cb.lower(artistJoin.get("name")), keyword)
            );
        };

        return songRepository.findAll(spec, pageable);
    }

    @Override
    public long count() {
        return songRepository.count(); // Rất đơn giản!
    }

    /**
     * Lấy DTO bài hát theo ID
     */
    @Override
    public SongDTO findDtoById(Long id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài hát với ID: " + id));

        return songMapper.toDTO(song);
    }

    /**
     * Tạo bài hát mới (cho API)
     */
    @Override
    @Transactional // Đảm bảo tất cả cùng thành công, hoặc rollback
    public SongDTO createSong(SongCreateUpdateDTO dto, MultipartFile audioFile, String username) {

        // 1. Tìm User (người đăng)
        User uploader = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user: " + username));

        // 2. Tìm Artist (từ ID)
        Artist artist = artistRepository.findById(dto.getArtistId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nghệ sĩ với ID: " + dto.getArtistId()));

        // 3. Tìm Genres (từ mảng ID)
        Set<Genre> genres = new HashSet<>(genreRepository.findAllById(dto.getGenreIds()));

        // 4. Lưu file Audio
        String audioUrl = fileStorageService.storeFile(audioFile, "audio");

        // 5. Tạo Entity Song
        Song song = new Song();
        song.setTitle(dto.getTitle());
        song.setDuration(dto.getDuration());
        song.setAudioUrl(audioUrl);
        song.setUser(uploader); // QUAN TRỌNG: Gán chủ sở hữu
        song.setArtist(artist);
        song.setGenres(genres);

        // 6. Lưu vào DB và Map sang DTO
        Song savedSong = songRepository.save(song);
        return songMapper.toDTO(savedSong);
    }

    /**
     * Cập nhật bài hát (cho API)
     */
    @Override
    @Transactional
    public SongDTO updateSong(Long id, SongCreateUpdateDTO dto, MultipartFile audioFile, String username) {

        // 1. Tìm bài hát cần sửa
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài hát với ID: " + id));

        // 2. KIỂM TRA QUYỀN SỞ HỮU
        if (!song.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("Bạn không có quyền sửa bài hát này");
        }

        // 3. Cập nhật các trường (nếu có)
        song.setTitle(dto.getTitle());
        song.setDuration(dto.getDuration());

        // Cập nhật Artist (nếu đổi)
        if (!song.getArtist().getId().equals(dto.getArtistId())) {
            Artist artist = artistRepository.findById(dto.getArtistId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nghệ sĩ với ID: " + dto.getArtistId()));
            song.setArtist(artist);
        }

        // Cập nhật Genres
        Set<Genre> genres = new HashSet<>(genreRepository.findAllById(dto.getGenreIds()));
        song.setGenres(genres);

        // 4. Cập nhật file audio (nếu người dùng upload file mới)
        if (audioFile != null && !audioFile.isEmpty()) {
            // (Nên có logic xóa file cũ ở đây)
            String newAudioUrl = fileStorageService.storeFile(audioFile, "audio");
            song.setAudioUrl(newAudioUrl);
        }

        // 5. Lưu và trả về DTO
        Song updatedSong = songRepository.save(song);
        return songMapper.toDTO(updatedSong);
    }

    /**
     * Xóa bài hát (cho API)
     */
    @Override
    @Transactional
    public void deleteSong(Long id, String username) {
        // 1. Tìm bài hát
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bài hát với ID: " + id));

        // 2. Kiểm tra quyền sở hữu
        if (!song.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("Bạn không có quyền xóa bài hát này");
        }

        // 3. XÓA FILE (LOGIC MỚI)
        fileStorageService.deleteFile(song.getAudioUrl());
        fileStorageService.deleteFile(song.getImageUrl());

        // 4. Xóa khỏi DB
        songRepository.delete(song);
    }

    @Override
    public PageResponseDTO<SongDTO> findAdvancedApi(String title, String artistName, String genreName, Pageable pageable) {

        // 1. Xây dựng câu WHERE động
        Specification<Song> spec = Specification.where(songSpecification.hasTitle(title))
                .and(songSpecification.hasArtistName(artistName))
                .and(songSpecification.hasGenreName(genreName));

        // 2. Gọi Repository với cả Specification và Pageable
        Page<Song> songPage = songRepository.findAll(spec, pageable);

        // 3. Chuyển đổi List<Song> (Entity) sang List<SongDTO>
        List<SongDTO> dtoList = songPage.getContent().stream()
                .map(songMapper::toDTO) // Hoặc map(song -> songMapper.toDTO(song))
                .collect(Collectors.toList());

        // 4. Đóng gói vào PageResponseDTO và trả về
        return new PageResponseDTO<>(
                dtoList,
                songPage.getNumber(),
                songPage.getSize(),
                songPage.getTotalElements(),
                songPage.getTotalPages(),
                songPage.isLast()
        );
    }

    @Override
    public PageResponseDTO<SongDTO> findSongsByUsername(String username, Pageable pageable) {

        // 1. Gọi method mới của Repository
        Page<Song> songPage = songRepository.findByUser_Username(username, pageable);

        // 2. Chuyển List<Song> sang List<SongDTO> (Tái sử dụng logic cũ)
        List<SongDTO> dtoList = songPage.getContent().stream()
                .map(songMapper::toDTO)
                .collect(Collectors.toList());

        // 3. Đóng gói vào PageResponseDTO và trả về
        return new PageResponseDTO<>(
                dtoList,
                songPage.getNumber(),
                songPage.getSize(),
                songPage.getTotalElements(),
                songPage.getTotalPages(),
                songPage.isLast()
        );
    }


}
