package com.miaoxing.community.controller;

import com.miaoxing.community.model.User;
import com.miaoxing.community.security.JwtUtils;
import com.miaoxing.community.service.UserService;
import com.miaoxing.community.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    // 注册 (带JWT返回)
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        User registeredUser = userService.register(user);
        String token = jwtUtils.generateToken(registeredUser.getId(), registeredUser.getUsername());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", registeredUser);
        response.put("message", "注册成功");
        return ResponseEntity.ok(response);
    }

    // 登录 (带JWT返回)
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        User user = userService.login(username, password);
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", user);
        response.put("message", "登录成功");
        return ResponseEntity.ok(response);
    }

    // 登出
    @PostMapping("/logout/{userId}")
    public ResponseEntity<?> logout(@PathVariable Long userId) {
        userService.logout(userId);
        return ResponseEntity.ok().build();
    }

    // 获取在线用户
    @GetMapping("/online")
    public ResponseEntity<?> getOnlineUsers() {
        List<User> onlineUsers = userService.getOnlineUsers();
        return ResponseEntity.ok(onlineUsers);
    }

    // 获取用户信息
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    // 按用户名获取用户
    @GetMapping("/username/{username}")
    public ResponseEntity<?> getUserByUsername(@PathVariable String username) {
        User user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    // 更新用户活跃时间
    @PostMapping("/active/{userId}")
    public ResponseEntity<?> updateUserActiveTime(@PathVariable Long userId) {
        try {
            userService.updateActiveTime(userId);
            return ResponseEntity.ok().build();
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("服务器内部错误");
        }
    }

    // 更新个人资料
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProfile(@PathVariable Long id, @RequestBody User updatedUser) {
        User user = userService.updateProfile(id, updatedUser);
        Map<String, Object> response = new HashMap<>();
        response.put("user", user);
        response.put("message", "资料更新成功");
        return ResponseEntity.ok(response);
    }

    // 密码找回：验证用户名和邮箱，获取重置码
    @PostMapping("/password/reset-verify")
    public ResponseEntity<?> resetPasswordVerify(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String email = request.get("email");
        Map<String, Object> result = userService.resetPasswordVerify(username, email);
        return ResponseEntity.ok(result);
    }

    // 密码找回：验证重置码并设置新密码
    @PostMapping("/password/reset")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String resetCode = request.get("resetCode");
        String newPassword = request.get("newPassword");
        userService.resetPassword(username, resetCode, newPassword);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "密码重置成功，请使用新密码登录");
        return ResponseEntity.ok(response);
    }
}
