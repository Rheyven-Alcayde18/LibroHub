package com.library.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.library.entity.UserLogin;
public interface UserLoginRepository extends JpaRepository<UserLogin, Long> { Optional<UserLogin> findByUsernameIgnoreCase(String username); }