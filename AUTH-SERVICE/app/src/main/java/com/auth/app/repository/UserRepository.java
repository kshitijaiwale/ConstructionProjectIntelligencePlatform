package com.auth.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.auth.app.model.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
