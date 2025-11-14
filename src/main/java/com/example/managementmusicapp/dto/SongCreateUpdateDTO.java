package com.example.managementmusicapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;

@Data
public class SongCreateUpdateDTO {

    @NotBlank(message = "Tiêu đề không được trống")
    private String title;

    private int duration;

    @NotNull(message = "Phải chọn nghệ sĩ")
    private Long artistId; // ID của nghệ sĩ

    // ID của các thể loại
    private Set<Long> genreIds;
}
