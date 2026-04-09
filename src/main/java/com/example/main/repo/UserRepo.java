package com.example.main.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.main.entity.User;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {
	public Optional<User> findByUsername(String username);
}
