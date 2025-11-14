package com.example.managementmusicapp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "genres")
@Getter
@Setter
@NoArgsConstructor
public class Genre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, unique = true, nullable = false)
    private String name;

    @Column(length = 500)
    private String imageUrl;
    // Chúng ta sẽ định nghĩa mối quan hệ từ phía Song
    // 'mappedBy = "genres"' chỉ ra rằng phía Song (field 'genres') sẽ quản lý
    @ManyToMany(mappedBy = "genres")
    private Set<Song> songs = new HashSet<>();
}
