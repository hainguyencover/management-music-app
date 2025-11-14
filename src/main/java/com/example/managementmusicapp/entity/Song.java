package com.example.managementmusicapp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "songs")
@Getter
@Setter
@NoArgsConstructor
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 200, nullable = false)
    private String title;

    private int duration; // Tính bằng giây

    // Mối quan hệ Nhiều-Một với Artist
    // Đây là "chủ" của mối quan hệ, nó sẽ giữ khóa ngoại (artist_id)
    @ManyToOne(fetch = FetchType.LAZY) // Chỉ load Artist khi thực sự cần
    @JoinColumn(name = "artist_id", nullable = false)
    private Artist artist;

    @Column(length = 500)
    private String audioUrl; // Ví dụ: /uploads/audio/ten-bai-hat.mp3

    @Column(length = 500)
    private String imageUrl;

    // Mối quan hệ Nhiều-Nhiều với Genre
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "songs_genres", // Tên bảng trung gian
            joinColumns = @JoinColumn(name = "song_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    private Set<Genre> genres = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id") // Tên cột khóa ngoại trong bảng 'songs'
    private User user;

}
