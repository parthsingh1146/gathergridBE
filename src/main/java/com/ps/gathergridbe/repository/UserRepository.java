package com.ps.gathergridbe.repository;

import com.ps.gathergridbe.entity.User;
import com.ps.gathergridbe.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

}
