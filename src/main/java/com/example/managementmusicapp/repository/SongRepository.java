package com.example.managementmusicapp.repository;

import com.example.managementmusicapp.entity.Song;
import com.example.managementmusicapp.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface SongRepository extends JpaRepository<Song, Long>, JpaSpecificationExecutor<Song> {
    List<Song> findByUser(User user);  // Cho USER chỉ xem bài của mình

    Page<Song> findByUser_Username(String username, Pageable pageable);


}

