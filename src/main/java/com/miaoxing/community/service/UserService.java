package com.miaoxing.community.service;

import com.miaoxing.community.exception.ResourceNotFoundException;
import com.miaoxing.community.model.User;
import com.miaoxing.community.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 注册用户
    public User register(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("邮箱已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getAvatar() == null || user.getAvatar().isEmpty()) {
            user.setAvatar("/images/default-avatar.jpg");
        }
        return userRepository.save(user);
    }

    // 登录
    public User login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        user.setIsOnline(true);
        user.setLastActive(LocalDateTime.now());
        return userRepository.save(user);
    }

    // 登出
    public void logout(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        user.setIsOnline(false);
        user.setLastActive(LocalDateTime.now());
        userRepository.save(user);
    }

    // 获取在线用户
    public List<User> getOnlineUsers() {
        return userRepository.findByIsOnlineTrue();
    }

    // 更新活跃时间
    public void updateActiveTime(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        user.setLastActive(LocalDateTime.now());
        userRepository.save(user);
    }

    // 按ID获取用户
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + id));
    }

    // 按用户名获取用户
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + username));
    }

    // 更新个人资料
    public User updateProfile(Long userId, User updatedUser) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));

        // 更新头像
        if (updatedUser.getAvatar() != null && !updatedUser.getAvatar().isEmpty()) {
            user.setAvatar(updatedUser.getAvatar());
        }

        // 更新邮箱（检查唯一性）
        if (updatedUser.getEmail() != null && !updatedUser.getEmail().isEmpty()
                && !updatedUser.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(updatedUser.getEmail())) {
                throw new RuntimeException("邮箱已被使用");
            }
            user.setEmail(updatedUser.getEmail());
        }

        // 更新密码（如果提供了新密码）
        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }

        return userRepository.save(user);
    }

    // 密码找回：验证用户名和邮箱，返回重置码
    public Map<String, Object> resetPasswordVerify(String username, String email) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        if (!user.getEmail().equals(email)) {
            throw new RuntimeException("用户名与邮箱不匹配");
        }

        // 生成6位随机重置码
        String resetCode = String.format("%06d", new Random().nextInt(999999));
        user.setResetCode(resetCode);
        user.setResetCodeExpire(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);

        Map<String, Object> result = new HashMap<>();
        result.put("message", "验证成功，请输入重置码");
        result.put("resetCode", resetCode); // 演示用，实际应通过邮件发送
        return result;
    }

    // 密码找回：验证重置码并设置新密码
    public void resetPassword(String username, String resetCode, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        if (user.getResetCode() == null || !user.getResetCode().equals(resetCode)) {
            throw new RuntimeException("重置码不正确");
        }

        if (user.getResetCodeExpire() == null || user.getResetCodeExpire().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("重置码已过期，请重新获取");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetCode(null);
        user.setResetCodeExpire(null);
        userRepository.save(user);
    }
}
