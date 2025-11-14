package com.example.managementmusicapp.specification;

import com.example.managementmusicapp.entity.Artist;
import com.example.managementmusicapp.entity.Genre;
import com.example.managementmusicapp.entity.Song;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class SongSpecification {

    /**
     * Trả về một 'Specification' để tìm Song bằng 'q'.
     * Tìm trong 'title' (bài hát) HOẶC 'name' (nghệ sĩ).
     */
    public Specification<Song> findByKeyword(String q) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(q)) {
                return cb.conjunction();
            }

            // Dùng LEFT JOIN để kết nối từ Song (root) sang Artist
            // Dùng LEFT JOIN phòng trường hợp artist bị null (dù thiết kế là not-null)
            Join<Song, Artist> artistJoin = root.join("artist", JoinType.LEFT);

            String keyword = "%" + q.toLowerCase() + "%";

            // Trả về: WHERE LOWER(song.title) LIKE %q% OR LOWER(artist.name) LIKE %q%
            return cb.or(
                    cb.like(cb.lower(root.get("title")), keyword),
                    cb.like(cb.lower(artistJoin.get("name")), keyword)
            );
        };
    }

    // ---
    // (Đây là các hàm specification NÂNG CAO mà chúng ta đã tạo cho API)
    // ---

    public Specification<Song> hasTitle(String title) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(title)) return cb.conjunction();
            return cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
        };
    }

    public Specification<Song> hasArtistName(String artistName) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(artistName)) return cb.conjunction();
            Join<Song, Artist> artistJoin = root.join("artist");
            return cb.like(cb.lower(artistJoin.get("name")), "%" + artistName.toLowerCase() + "%");
        };
    }

    public Specification<Song> hasGenreName(String genreName) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(genreName)) return cb.conjunction();
            Join<Song, Genre> genreJoin = root.join("genre");
            return cb.like(cb.lower(genreJoin.get("name")), "%" + genreName.toLowerCase() + "%");
        };
    }
}
