package com.example.managementmusicapp.repository;

import com.example.managementmusicapp.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    // Spring Data JPA tự hiểu: "SELECT * FROM roles WHERE name = ?"
    Optional<Role> findByName(String name);
}
