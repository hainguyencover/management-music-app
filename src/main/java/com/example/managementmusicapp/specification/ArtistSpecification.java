package com.example.managementmusicapp.specification;

import com.example.managementmusicapp.entity.Artist;
import com.example.managementmusicapp.entity.Genre;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component // Để Spring quản lý và tiêm (inject) nó
public class ArtistSpecification {

    /**
     * Trả về một 'Specification' để tìm Artist bằng 'q'.
     * Chỉ tìm trong 'name'.
     */
    public Specification<Artist> hasName(String name) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(name)) return cb.conjunction();
            return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
        };
    }

}
