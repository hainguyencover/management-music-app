package com.example.managementmusicapp.dto;

import lombok.Data;

import java.util.Set;

@Data
public class SongDTO {
    private Long id;
    private String title;
    private int duration;
    private String audioUrl;

    // Thông tin "làm phẳng"
    private Long artistId;
    private String artistName;
    private Set<String> genres; // Chỉ cần Set tên Genre

    private String imageUrl;

    // Tên người đăng (để hiển thị)
    private String uploaderUsername;
}
