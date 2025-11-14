package com.example.managementmusicapp.service;

import com.example.managementmusicapp.dto.ArtistDTO;
import com.example.managementmusicapp.dto.PageResponseDTO;
import com.example.managementmusicapp.entity.Artist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ArtistService {
    List<Artist> findAll();

    Optional<Artist> findById(Long id);

    Artist save(Artist artist);

    void deleteById(Long id);

    Page<Artist> findAll(String q, String sort, String dir, int page, int size);

    long count();

    ArtistDTO findDtoById(Long id);

    PageResponseDTO<ArtistDTO> findAdvancedApi(String name, String bio, Pageable pageable);
}
