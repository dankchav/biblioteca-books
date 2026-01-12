package com.bibliotecaonline.books.repository;

import com.bibliotecaonline.books.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
}