package com.example.managementmusicapp.mapper;

import com.example.managementmusicapp.dto.SongDTO;
import com.example.managementmusicapp.entity.Genre;
import com.example.managementmusicapp.entity.Song;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class SongMapper {

    /**
     * Chuyển Entity Song sang SongDTO
     */
    public SongDTO toDTO(Song song) {
        if (song == null) {
            return null;
        }

        SongDTO dto = new SongDTO();
        dto.setId(song.getId());
        dto.setTitle(song.getTitle());
        dto.setDuration(song.getDuration());
        dto.setAudioUrl(song.getAudioUrl());
        dto.setImageUrl(song.getImageUrl());

        // Xử lý Artist (kiểm tra null)
        if (song.getArtist() != null) {
            dto.setArtistId(song.getArtist().getId());
            dto.setArtistName(song.getArtist().getName());
        }

        // Xử lý User (người upload - kiểm tra null)
        if (song.getUser() != null) {
            dto.setUploaderUsername(song.getUser().getUsername());
        }

        // Xử lý Genres (chuyển Set<Genre> thành Set<String>)
        if (song.getGenres() != null) {
            dto.setGenres(song.getGenres().stream()
                    .map(Genre::getName) // Lấy tên của từng genre
                    .collect(Collectors.toSet())); // Thu thập lại thành Set<String>
        }

        return dto;
    }
}
