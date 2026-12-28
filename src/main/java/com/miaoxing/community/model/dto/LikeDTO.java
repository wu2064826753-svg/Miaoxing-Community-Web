package com.miaoxing.community.model.dto;

import javax.validation.constraints.NotNull;

public class LikeDTO {

    @NotNull(message = "帖子ID不能为空")
    private Long postId;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    // 1. 手动添加构造方法
    public LikeDTO() {
    }

    public LikeDTO(Long postId, Long userId) {
        this.postId = postId;
        this.userId = userId;
    }

    // 2. 手动添加getter和setter方法（这是解决错误的关键！）
    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    // 3. 可选：添加toString、equals、hashCode方法
    @Override
    public String toString() {
        return "LikeDTO{postId=" + postId + ", userId=" + userId + "}";
    }
}