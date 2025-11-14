package com.example.managementmusicapp.mapper;

import com.example.managementmusicapp.dto.GenreDTO;
import com.example.managementmusicapp.entity.Genre;
import org.springframework.stereotype.Component;

@Component
public class GenreMapper {

    /**
     * Chuyển Entity Genre sang GenreDTO
     */
    public GenreDTO toDTO(Genre genre) {
        if (genre == null) {
            return null;
        }

        GenreDTO dto = new GenreDTO();
        dto.setId(genre.getId());
        dto.setName(genre.getName());
        dto.setImageUrl(genre.getImageUrl());
        return dto;
    }
}
