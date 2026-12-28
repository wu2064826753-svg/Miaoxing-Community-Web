package com.miaoxing.community.controller;

import com.miaoxing.community.model.Comment;
import com.miaoxing.community.model.dto.CommentDTO;
import com.miaoxing.community.model.dto.LikeDTO;
import com.miaoxing.community.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CommentController {

    @Autowired
    private CommentService commentService;

    // 创建评论
    @PostMapping
    public ResponseEntity<?> createComment(@Valid @RequestBody CommentDTO commentDTO) {
        Comment comment = commentService.createComment(commentDTO);
        return ResponseEntity.ok(comment);
    }

    // 获取帖子的评论
    @GetMapping("/post/{postId}")
    public ResponseEntity<?> getCommentsByPostId(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Comment> comments = commentService.getCommentsByPostId(postId, pageable);

        Map<String, Object> response = new HashMap<>();
        response.put("comments", comments.getContent());
        response.put("currentPage", comments.getNumber());
        response.put("totalItems", comments.getTotalElements());
        response.put("totalPages", comments.getTotalPages());

        return ResponseEntity.ok(response);
    }

    // 点赞评论
    @PostMapping("/like")
    public ResponseEntity<?> likeComment(@Valid @RequestBody LikeDTO likeDTO) {
        Comment comment = commentService.likeComment(likeDTO.getPostId(), likeDTO.getUserId());
        return ResponseEntity.ok(comment);
    }

    // 删除评论
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComment(@PathVariable Long id, @RequestParam Long userId) {
        commentService.deleteComment(id, userId);
        return ResponseEntity.ok().build();
    }

}