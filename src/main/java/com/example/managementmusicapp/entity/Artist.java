package com.example.managementmusicapp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "artists")
@Getter
@Setter
@NoArgsConstructor
public class Artist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên nghệ sĩ không được để trống") // Không được rỗng
    @Size(min = 2, max = 150, message = "Tên phải từ 2 đến 150 ký tự") // Độ dài
    @Column(length = 150, nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String bio; // Tiểu sử

    @Column(length = 500) // Tăng độ dài để chứa đường dẫn URL
    private String imageUrl; // Ví dụ: /uploads/images/ten-nghe-si.jpg

    // Mối quan hệ Một-Nhiều với Song
    // 'mappedBy = "artist"' nghĩa là: "Bên Song sẽ quản lý mối quan hệ này thông qua
    // field tên là 'artist'"
    @OneToMany(
            mappedBy = "artist",
            cascade = CascadeType.ALL, // Xóa Artist thì xóa luôn các Song liên quan
            orphanRemoval = true // Xóa Song khỏi list thì cũng xóa Song khỏi DB
    )
    private List<Song> songs = new ArrayList<>();
}
