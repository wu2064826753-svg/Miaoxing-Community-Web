package com.miaoxing.community.service;

import com.miaoxing.community.exception.ResourceNotFoundException;
import com.miaoxing.community.model.Feedback;
import com.miaoxing.community.model.User;
import com.miaoxing.community.repository.FeedbackRepository;
import com.miaoxing.community.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private UserRepository userRepository;

    // 提交反馈
    public Feedback createFeedback(Feedback feedback, Long userId) {
        if (userId != null) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + userId));
            feedback.setUser(user);
        }
        feedback.setStatus("PENDING");
        Feedback saved = feedbackRepository.save(feedback);
        saved.setUserInfo();
        return saved;
    }

    // 获取所有反馈（管理员）
    public Page<Feedback> getAllFeedback(Pageable pageable) {
        Page<Feedback> feedbacks = feedbackRepository.findAll(pageable);
        feedbacks.forEach(Feedback::setUserInfo);
        return feedbacks;
    }

    // 按状态获取反馈
    public Page<Feedback> getFeedbackByStatus(String status, Pageable pageable) {
        Page<Feedback> feedbacks = feedbackRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
        feedbacks.forEach(Feedback::setUserInfo);
        return feedbacks;
    }

    // 获取用户的反馈
    public Page<Feedback> getFeedbackByUser(Long userId, Pageable pageable) {
        Page<Feedback> feedbacks = feedbackRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        feedbacks.forEach(Feedback::setUserInfo);
        return feedbacks;
    }

    // 管理员标记已查看
    public Feedback markAsViewed(Long id, String adminReply) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("反馈不存在: " + id));
        feedback.setStatus("VIEWED");
        if (adminReply != null && !adminReply.isEmpty()) {
            feedback.setAdminReply(adminReply);
        }
        Feedback saved = feedbackRepository.save(feedback);
        saved.setUserInfo();
        return saved;
    }

    // 删除反馈
    public void deleteFeedback(Long id) {
        Feedback feedback = feedbackRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("反馈不存在: " + id));
        feedbackRepository.delete(feedback);
    }

    // 统计待处理反馈数
    public long countPending() {
        return feedbackRepository.countByStatus("PENDING");
    }
}
