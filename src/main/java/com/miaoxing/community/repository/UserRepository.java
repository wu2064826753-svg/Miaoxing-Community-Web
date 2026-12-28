package com.miaoxing.community.repository;

import com.miaoxing.community.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    // 检查用户名是否存在
    boolean existsByUsername(String username);

    // 检查邮箱是否存在
    boolean existsByEmail(String email);

    // 查找在线用户
    List<User> findByIsOnlineTrue();

    // 查找最近活跃的用户
    @Query("SELECT u FROM User u WHERE u.lastActive >= :time ORDER BY u.lastActive DESC")
    List<User> findRecentlyActiveUsers(LocalDateTime time);
}