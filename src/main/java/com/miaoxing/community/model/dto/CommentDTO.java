package com.miaoxing.community.model.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class CommentDTO {

    @NotBlank(message = "评论内容不能为空")
    @Size(min = 1, max = 1000, message = "评论长度在1-1000字符之间")
    private String content;

    @NotNull(message = "帖子ID不能为空")
    private Long postId;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    // 手动添加getter和setter
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Long getPostId() { return postId; }  // 确保有这个getter
    public void setPostId(Long postId) { this.postId = postId; }

    public Long getUserId() { return userId; }  // 确保有这个getter
    public void setUserId(Long userId) { this.userId = userId; }
}