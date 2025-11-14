package com.example.managementmusicapp.mapper;

import com.example.managementmusicapp.dto.ArtistDTO;
import com.example.managementmusicapp.entity.Artist;
import org.springframework.stereotype.Component;

@Component // Đánh dấu để Spring biết và tiêm (inject) vào service
public class ArtistMapper {

    /**
     * Chuyển Entity Artist sang ArtistDTO
     */
    public ArtistDTO toDTO(Artist artist) {
        if (artist == null) {
            return null;
        }

        ArtistDTO dto = new ArtistDTO();
        dto.setId(artist.getId());
        dto.setName(artist.getName());
        dto.setBio(artist.getBio());
        dto.setImageUrl(artist.getImageUrl());

        return dto;
    }

    // (Bạn có thể thêm hàm toEntity(ArtistDTO dto) ở đây sau nếu cần)
}
