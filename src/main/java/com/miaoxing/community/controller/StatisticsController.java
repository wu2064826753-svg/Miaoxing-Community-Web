package com.miaoxing.community.controller;

import com.miaoxing.community.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "*", maxAge = 3600)
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    // 总体统计概览
    @GetMapping("/overview")
    public ResponseEntity<?> getOverview() {
        return ResponseEntity.ok(statisticsService.getOverview());
    }

    // 帖子分类统计
    @GetMapping("/post-categories")
    public ResponseEntity<?> getPostCategoryStats() {
        return ResponseEntity.ok(statisticsService.getPostCategoryStats());
    }

    // 热门帖子排行
    @GetMapping("/hot-posts")
    public ResponseEntity<?> getHotPosts(@RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(statisticsService.getHotPosts(limit));
    }

    // 活跃用户排行
    @GetMapping("/active-users")
    public ResponseEntity<?> getActiveUsers(@RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(statisticsService.getActiveUsers(limit));
    }

    // 发帖趋势
    @GetMapping("/post-trend")
    public ResponseEntity<?> getPostTrend() {
        return ResponseEntity.ok(statisticsService.getPostTrend());
    }

    // 全部统计数据（一次返回所有统计）
    @GetMapping("/all")
    public ResponseEntity<?> getAllStatistics() {
        return ResponseEntity.ok(Map.of(
                "overview", statisticsService.getOverview(),
                "postCategories", statisticsService.getPostCategoryStats(),
                "hotPosts", statisticsService.getHotPosts(5),
                "activeUsers", statisticsService.getActiveUsers(5),
                "postTrend", statisticsService.getPostTrend()
        ));
    }
}
