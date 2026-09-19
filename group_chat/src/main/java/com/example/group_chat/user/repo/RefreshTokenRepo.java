package com.example.group_chat.user.repo;

import com.example.group_chat.user.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepo extends JpaRepository<RefreshToken , Long> {
}
