package com.miaoxing.community.model.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class PostDTO {

    @NotBlank(message = "标题不能为空")
    @Size(min = 1, max = 100, message = "标题长度在1-100字符之间")
    private String title;

    @NotBlank(message = "内容不能为空")
    @Size(min = 1, max = 5000, message = "内容长度在1-5000字符之间")
    private String content;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    private String category;
    private String tags;

    // 手动添加getter和setter
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Long getUserId() { return userId; }  // 确保有这个getter
    public void setUserId(Long userId) { this.userId = userId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
}