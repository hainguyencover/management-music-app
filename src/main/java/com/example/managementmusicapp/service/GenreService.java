package com.example.managementmusicapp.service;

import com.example.managementmusicapp.dto.GenreDTO;
import com.example.managementmusicapp.dto.PageResponseDTO;
import com.example.managementmusicapp.entity.Genre;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface GenreService {
    List<Genre> findAll();

    Optional<Genre> findById(Long id);

    Genre save(Genre genre);

    void deleteById(Long id);

    Page<Genre> findAll(String q, String sort, String dir, int page, int size);

    long count();

    GenreDTO findDtoById(Long id);

    PageResponseDTO<GenreDTO> findAdvancedApi(String name, Pageable pageable);
}
