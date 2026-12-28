package com.miaoxing.community.controller;

import com.miaoxing.community.model.Feedback;
import com.miaoxing.community.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = "*", maxAge = 3600)
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    // 提交反馈/留言
    @PostMapping
    public ResponseEntity<?> createFeedback(@RequestBody Feedback feedback,
                                            @RequestParam(required = false) Long userId) {
        Feedback created = feedbackService.createFeedback(feedback, userId);
        Map<String, Object> response = new HashMap<>();
        response.put("feedback", created);
        response.put("message", "反馈提交成功");
        return ResponseEntity.ok(response);
    }

    // 获取所有反馈（管理员）
    @GetMapping
    public ResponseEntity<?> getAllFeedback(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Feedback> feedbacks;

        if (status != null && !status.isEmpty()) {
            feedbacks = feedbackService.getFeedbackByStatus(status, pageable);
        } else {
            feedbacks = feedbackService.getAllFeedback(pageable);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("feedbacks", feedbacks.getContent());
        response.put("currentPage", feedbacks.getNumber());
        response.put("totalItems", feedbacks.getTotalElements());
        response.put("totalPages", feedbacks.getTotalPages());

        return ResponseEntity.ok(response);
    }

    // 获取用户的反馈
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserFeedback(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Feedback> feedbacks = feedbackService.getFeedbackByUser(userId, pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("feedbacks", feedbacks.getContent());
        response.put("currentPage", feedbacks.getNumber());
        response.put("totalItems", feedbacks.getTotalElements());
        response.put("totalPages", feedbacks.getTotalPages());

        return ResponseEntity.ok(response);
    }

    // 管理员标记已查看/回复
    @PutMapping("/{id}/view")
    public ResponseEntity<?> markAsViewed(@PathVariable Long id,
                                          @RequestParam(required = false) String adminReply) {
        Feedback feedback = feedbackService.markAsViewed(id, adminReply);
        return ResponseEntity.ok(feedback);
    }

    // 删除反馈
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable Long id) {
        feedbackService.deleteFeedback(id);
        return ResponseEntity.ok().build();
    }
}
