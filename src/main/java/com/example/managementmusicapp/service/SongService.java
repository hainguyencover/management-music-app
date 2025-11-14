package com.example.managementmusicapp.service;

import com.example.managementmusicapp.dto.PageResponseDTO;
import com.example.managementmusicapp.dto.SongCreateUpdateDTO;
import com.example.managementmusicapp.dto.SongDTO;
import com.example.managementmusicapp.entity.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface SongService {
    List<Song> findAll();

    Optional<Song> findById(Long id);

    Song save(Song song);

    void deleteById(Long id);

    Page<Song> findAll(String q, String sort, String dir, int page, int size);

    long count();

    SongDTO findDtoById(Long id);

    SongDTO createSong(SongCreateUpdateDTO dto, MultipartFile audioFile, String username);

    SongDTO updateSong(Long id, SongCreateUpdateDTO dto, MultipartFile audioFile, String username);

    void deleteSong(Long id, String username);

    PageResponseDTO<SongDTO> findAdvancedApi(String title, String artistName, String genreName, Pageable pageable);

    PageResponseDTO<SongDTO> findSongsByUsername(String username, Pageable pageable);

}

