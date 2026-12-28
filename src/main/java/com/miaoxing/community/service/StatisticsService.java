package com.miaoxing.community.service;

import com.miaoxing.community.model.Post;
import com.miaoxing.community.model.User;
import com.miaoxing.community.repository.CommentRepository;
import com.miaoxing.community.repository.FeedbackRepository;
import com.miaoxing.community.repository.PostRepository;
import com.miaoxing.community.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    // 获取总体统计数据
    public Map<String, Object> getOverview() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalPosts", postRepository.count());
        stats.put("totalComments", commentRepository.count());
        stats.put("totalFeedbacks", feedbackRepository.count());
        stats.put("pendingFeedbacks", feedbackRepository.countByStatus("PENDING"));
        stats.put("onlineUsers", userRepository.findByIsOnlineTrue().size());

        // 计算总点赞数和总浏览数
        List<Post> allPosts = postRepository.findAll();
        int totalLikes = allPosts.stream().mapToInt(p -> p.getLikeCount() != null ? p.getLikeCount() : 0).sum();
        int totalViews = allPosts.stream().mapToInt(p -> p.getViewCount() != null ? p.getViewCount() : 0).sum();
        stats.put("totalLikes", totalLikes);
        stats.put("totalViews", totalViews);

        return stats;
    }

    // 按分类统计帖子数
    public List<Map<String, Object>> getPostCategoryStats() {
        List<Post> allPosts = postRepository.findAll();
        Map<String, Long> categoryCount = allPosts.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getCategory() != null ? p.getCategory() : "未分类",
                        Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        categoryCount.forEach((category, count) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("category", category);
            item.put("count", count);
            result.add(item);
        });
        return result;
    }

    // 热门帖子排行（按点赞数）
    public List<Map<String, Object>> getHotPosts(int limit) {
        List<Post> posts = postRepository.findAll(
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "likeCount")))
                .getContent();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Post post : posts) {
            Map<String, Object> item = new HashMap<>();
            item.put("title", post.getTitle());
            item.put("likeCount", post.getLikeCount());
            item.put("commentCount", post.getCommentCount());
            item.put("viewCount", post.getViewCount());
            result.add(item);
        }
        return result;
    }

    // 活跃用户排行（按发帖数）
    public List<Map<String, Object>> getActiveUsers(int limit) {
        List<Post> allPosts = postRepository.findAll();
        Map<Long, Long> userPostCount = allPosts.stream()
                .filter(p -> p.getUser() != null)
                .collect(Collectors.groupingBy(
                        p -> p.getUser().getId(),
                        Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        userPostCount.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(limit)
                .forEach(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    User user = userRepository.findById(entry.getKey()).orElse(null);
                    if (user != null) {
                        item.put("username", user.getUsername());
                        item.put("avatar", user.getAvatar());
                        item.put("postCount", entry.getValue());
                        result.add(item);
                    }
                });
        return result;
    }

    // 近7天每日发帖趋势
    public List<Map<String, Object>> getPostTrend() {
        List<Post> allPosts = postRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        Map<String, Long> dailyCount = new HashMap<>();

        for (Post post : allPosts) {
            if (post.getCreatedAt() != null) {
                String dateKey = post.getCreatedAt().toLocalDate().toString();
                dailyCount.merge(dateKey, 1L, Long::sum);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        dailyCount.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .limit(7)
                .forEach(entry -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("date", entry.getKey());
                    item.put("count", entry.getValue());
                    result.add(item);
                });

        return result;
    }
}
