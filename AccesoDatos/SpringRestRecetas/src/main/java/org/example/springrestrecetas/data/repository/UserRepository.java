package org.example.springrestrecetas.data.repository;

import org.example.springrestrecetas.data.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByName(String name);
    boolean existsByName(String name);
    boolean existsByEmail(String email);
}
