package com.miaoxing.community.service;

import com.miaoxing.community.exception.ResourceNotFoundException;
import com.miaoxing.community.model.Comment;
import com.miaoxing.community.model.Post;
import com.miaoxing.community.model.User;
import com.miaoxing.community.model.dto.CommentDTO;
import com.miaoxing.community.repository.CommentRepository;
import com.miaoxing.community.repository.PostRepository;
import com.miaoxing.community.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
@Transactional
public class CommentService {
    private static final Logger log = LoggerFactory.getLogger(CommentService.class);

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    // 创建评论
    public Comment createComment(CommentDTO commentDTO) {
        Post post = postRepository.findById(commentDTO.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException("帖子不存在: " + commentDTO.getPostId()));

        User user = userRepository.findById(commentDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + commentDTO.getUserId()));

        Comment comment = new Comment();
        comment.setContent(commentDTO.getContent());
        comment.setPost(post);
        comment.setUser(user);

        Comment savedComment = commentRepository.save(comment);
        savedComment.setUserInfo();  // 设置用户信息

        // 更新帖子的评论数
        Long commentCount = commentRepository.countByPostId(post.getId());
        post.setCommentCount(commentCount.intValue());
        postRepository.save(post);

        log.info("用户 {} 评论了帖子: {}", user.getUsername(), post.getTitle());
        return savedComment;
    }

    // 获取帖子的评论
    public Page<Comment> getCommentsByPostId(Long postId, Pageable pageable) {
        Page<Comment> comments = commentRepository.findByPostIdOrderByCreatedAtDesc(postId, pageable);
        comments.forEach(Comment::setUserInfo);
        return comments;
    }

    // 点赞评论
    public Comment likeComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("评论不存在: " + commentId));

        comment.setLikeCount(comment.getLikeCount() + 1);
        Comment savedComment = commentRepository.save(comment);
        savedComment.setUserInfo();

        log.info("用户 {} 点赞了评论: {}", userId, commentId);
        return savedComment;
    }

    // 获取用户的所有评论
    public Page<Comment> getCommentsByUserId(Long userId, Pageable pageable) {
        Page<Comment> comments = commentRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        comments.forEach(Comment::setUserInfo);
        return comments;
    }

    // 删除评论
    public void deleteComment(Long id, Long userId) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("评论不存在: " + id));

        // 检查权限
        if (!comment.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权删除此评论");
        }

        Post post = comment.getPost();
        commentRepository.delete(comment);

        // 更新帖子的评论数
        Long commentCount = commentRepository.countByPostId(post.getId());
        post.setCommentCount(commentCount.intValue());
        postRepository.save(post);

        log.info("评论被删除: {}", id);
    }
}