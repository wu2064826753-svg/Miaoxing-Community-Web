package com.miaoxing.community.service;

import com.miaoxing.community.exception.ResourceNotFoundException;
import com.miaoxing.community.model.Post;
import com.miaoxing.community.model.User;
import com.miaoxing.community.model.dto.PostDTO;
import com.miaoxing.community.repository.PostRepository;
import com.miaoxing.community.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
@Transactional
public class PostService {
    private static final Logger log = LoggerFactory.getLogger(PostService.class);

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    // 创建帖子
    public Post createPost(PostDTO postDTO) {
        User user = userRepository.findById(postDTO.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在: " + postDTO.getUserId()));

        Post post = new Post();
        post.setTitle(postDTO.getTitle());
        post.setContent(postDTO.getContent());
        post.setUser(user);
        post.setCategory(postDTO.getCategory());
        post.setTags(postDTO.getTags());

        Post savedPost = postRepository.save(post);
        savedPost.setUserInfo();  // 设置用户信息

        log.info("用户 {} 创建了新帖子: {}", user.getUsername(), post.getTitle());
        return savedPost;
    }

    // 获取帖子详情
    public Post getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("帖子不存在: " + id));

        // 增加浏览次数
        post.setViewCount(post.getViewCount() + 1);
        postRepository.save(post);

        post.setUserInfo();  // 设置用户信息
        return post;
    }

    // 获取帖子列表
    public Page<Post> getAllPosts(Pageable pageable) {
        Page<Post> posts = postRepository.findAllByOrderByCreatedAtDesc(pageable);
        // 为每个帖子设置用户信息
        posts.forEach(Post::setUserInfo);
        return posts;
    }

    // 按分类获取帖子
    public Page<Post> getPostsByCategory(String category, Pageable pageable) {
        Page<Post> posts = postRepository.findByCategoryOrderByCreatedAtDesc(category, pageable);
        posts.forEach(Post::setUserInfo);
        return posts;
    }

    // 按标签获取帖子
    public Page<Post> getPostsByTag(String tag, Pageable pageable) {
        Page<Post> posts = postRepository.findByTag(tag, pageable);
        posts.forEach(Post::setUserInfo);
        return posts;
    }

    // 搜索帖子
    public Page<Post> searchPosts(String keyword, Pageable pageable) {
        Page<Post> posts = postRepository.search(keyword, pageable);
        posts.forEach(Post::setUserInfo);
        return posts;
    }

    // 点赞帖子
    public Post likePost(Long postId, Long userId) {
        Post post = getPostById(postId);

        // 这里应该检查用户是否已经点赞过
        // 简化版：直接增加点赞数
        post.setLikeCount(post.getLikeCount() + 1);
        Post savedPost = postRepository.save(post);
        savedPost.setUserInfo();

        log.info("用户 {} 点赞了帖子: {}", userId, post.getTitle());
        return savedPost;
    }

    // 取消点赞
    public Post cancelLike(Long postId, Long userId) {
        Post post = getPostById(postId);

        if (post.getLikeCount() > 0) {
            post.setLikeCount(post.getLikeCount() - 1);
        }

        Post savedPost = postRepository.save(post);
        savedPost.setUserInfo();

        log.info("用户 {} 取消点赞帖子: {}", userId, post.getTitle());
        return savedPost;
    }

    // 获取置顶帖子
    public List<Post> getTopPosts() {
        List<Post> posts = postRepository.findByIsTopTrueOrderByCreatedAtDesc();
        posts.forEach(Post::setUserInfo);
        return posts;
    }

    // 获取精华帖子
    public Page<Post> getEssencePosts(Pageable pageable) {
        Page<Post> posts = postRepository.findByIsEssenceTrueOrderByCreatedAtDesc(pageable);
        posts.forEach(Post::setUserInfo);
        return posts;
    }

    // 删除帖子
    public void deletePost(Long id, Long userId) {
        Post post = getPostById(id);

        // 检查权限
        if (!post.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权删除此帖子");
        }

        postRepository.delete(post);
        log.info("帖子被删除: {}", id);
    }

    public PostRepository getPostRepository() {
        return postRepository;
    }

    public void setPostRepository(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public UserRepository getUserRepository() {
        return userRepository;
    }

    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
}