package com.urbaneye.user.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.urbaneye.user.entities.User;
import com.urbaneye.user.enums.Role;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    List<User> findByRole(Role role);

    long countByRole(Role role);
    
    Page<User> findByRole(Role role, Pageable pageable);

    Optional<User> findByIdAndRole(Long id, Role role);
}