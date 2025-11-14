package com.example.managementmusicapp.specification;

import com.example.managementmusicapp.entity.Genre;
import com.example.managementmusicapp.entity.Song;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class GenreSpecification {

    /**
     * Trả về một 'Specification' để tìm Genre bằng 'q'.
     * Chỉ tìm trong 'name'.
     */
    public Specification<Genre> hasName(String name) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(name)) return cb.conjunction();
            return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }
}
