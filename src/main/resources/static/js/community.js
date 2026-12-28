/**
 * 喵星研究所 - 社区互动页面交互脚本
 * 与 Java 后端 API 集成版本
 */

// 配置API基础URL
const API_BASE_URL = '/api';
// 全局状态
let currentUser = null;
let currentPage = 0;
const pageSize = 5;

document.addEventListener("DOMContentLoaded", function() {
    console.log("🐱 喵星社区已加载，正在连接后端服务器...");
    
    // 初始化用户
    initializeUser();
    
    // 加载帖子
    loadPosts();
    
    // 绑定事件监听器
    bindEvents();
});

/**
 * 初始化当前用户
 */
/**
 * 更新页面上的用户UI显示
 */
function updateUserUI() {
    const loginBtn = document.querySelector('.login-btn');
    if (!loginBtn) return;

    if (currentUser) {
        // 已登录，显示用户名和头像
        loginBtn.innerHTML = '<img src="' + (currentUser.avatar || 'https://cdn.jsdelivr.net/npm/@fortawesome/fontawesome-free@6.5.2/svgs/solid/cat.svg') + '" style="width:28px;height:28px;border-radius:50%;border:2px solid #d7a34f;object-fit:cover;margin-right:6px;" onerror="this.src=\'https://cdn.jsdelivr.net/npm/@fortawesome/fontawesome-free@6.5.2/svgs/solid/cat.svg\'">' + '<span>' + currentUser.username + '</span>';
        loginBtn.href = 'profile.html';
        loginBtn.classList.add('user-link');
    } else {
        // 未登录，显示登录按钮
        loginBtn.textContent = '登录';
        loginBtn.href = 'login.html';
    }
}

/**
 * 初始化当前用户 - 使用JWT认证
 */
function initializeUser() {
    const savedUser = localStorage.getItem('community_user');
    const token = localStorage.getItem('community_token');
    if (savedUser && token) {
        currentUser = JSON.parse(savedUser);
        updateUserUI();
    } else if (savedUser) {
        currentUser = JSON.parse(savedUser);
        updateUserUI();
    } else {
        currentUser = null;
    }
    if (currentUser) {
        updateUserActiveTime(currentUser.id);
    }
}

function bindEvents() {
    // 发布帖子按钮
    const submitPostBtn = document.getElementById('submitPost');
    if (submitPostBtn) {
        submitPostBtn.addEventListener('click', submitNewPost);
    }
    
    // 搜索功能
    const searchInput = document.querySelector('.search-box input');
    const searchButton = document.querySelector('.search-box button');
    
    if (searchButton) {
        searchButton.addEventListener('click', performSearch);
    }
    
    if (searchInput) {
        searchInput.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                performSearch();
            }
        });
    }
    
    // 排序选择
    const sortSelect = document.querySelector('.sort-select');
    if (sortSelect) {
        sortSelect.addEventListener('change', function() {
            loadPosts(0, this.value);
        });
    }
    
    // 登录/注册按钮
    const loginBtn = document.querySelector('.login-btn');
    if (loginBtn) {
        loginBtn.addEventListener('click', function(e) {
            e.preventDefault();
            if (currentUser) {
                window.location.href = 'community.html';
                return;
            }
            window.location.href = 'login.html';
        });
    }
    
    // 加载更多按钮
    const loadMoreBtn = document.createElement('button');
    loadMoreBtn.id = 'loadMoreBtn';
    loadMoreBtn.className = 'gold-btn';
    loadMoreBtn.textContent = '加载更多';
    loadMoreBtn.style.cssText = `
        display: block;
        margin: 30px auto;
        padding: 12px 40px;
    `;
    
    document.querySelector('.post-list')?.appendChild(loadMoreBtn);
    
    loadMoreBtn.addEventListener('click', function() {
        loadPosts(currentPage + 1);
    });
}

// ==================== API调用函数 ====================

/**
 * 获取帖子列表
 */
async function loadPosts(page = 0, sort = 'latest') {
    try {
        showLoading(true);
        
        let url = `${API_BASE_URL}/posts?page=${page}&size=${pageSize}&sortDir=desc`;
        
        if (sort === 'mostLiked') {
            url += '&sortBy=likeCount';
        } else if (sort === 'mostCommented') {
            url += '&sortBy=commentCount';
        } else {
            url += '&sortBy=createdAt';
        }
        
        const response = await fetch(url);
        
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const data = await response.json();
        
        if (page === 0) {
            // 第一页，清空现有内容
            clearPostList();
        }
        
        if (data.posts && data.posts.length > 0) {
            data.posts.forEach(post => {
                addPostToDOM(post);
            });
            
            currentPage = data.currentPage;
            
            // 更新加载更多按钮
            const loadMoreBtn = document.getElementById('loadMoreBtn');
            if (loadMoreBtn) {
                if (data.currentPage >= data.totalPages - 1) {
                    loadMoreBtn.style.display = 'none';
                } else {
                    loadMoreBtn.style.display = 'block';
                    loadMoreBtn.textContent = `加载更多 (${data.currentPage + 1}/${data.totalPages})`;
                }
            }
        } else if (page === 0) {
            // 第一页但没有帖子
            showNoPostsMessage();
        }
        
        showLoading(false);
        
    } catch (error) {
        console.error('加载帖子失败:', error);
        showToast('加载帖子失败，请检查后端服务器是否运行', 'error');
        showLoading(false);
        
        // 如果API调用失败，显示回退消息
        if (page === 0) {
            showNoPostsMessage();
        }
    }
}

/**
 * 发布新帖子
 */
async function submitNewPost() {
    const postContent = document.getElementById('postContent');
    const content = postContent.value.trim();
    
    if (!content) {
        showToast('请输入帖子内容！', 'warning');
        return;
    }
    
    if (!currentUser) {
        showToast('请先登录！', 'warning');
        return;
    }
    
    try {
        const postData = {
            title: content.length > 50 ? content.substring(0, 47) + '...' : content,
            content: content,
            userId: currentUser.id,
            category: '日常分享',
            tags: '#日常分享'
        };
        
        const response = await fetch(`${API_BASE_URL}/posts`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(postData)
        });
        
        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || '发布失败');
        }
        
        const newPost = await response.json();
        
        // 添加到DOM顶部
        addPostToDOM(newPost, true);
        
        // 清空输入框
        postContent.value = '';
        
        showToast('帖子发布成功！', 'success');
        
    } catch (error) {
        console.error('发布帖子失败:', error);
        showToast(`发布失败: ${error.message}`, 'error');
    }
}

/**
 * 发布评论
 */
async function submitComment(postId, content) {
    if (!currentUser) {
        showToast('请先登录！', 'warning');
        return false;
    }
    
    try {
        const commentData = {
            content: content,
            postId: postId,
            userId: currentUser.id
        };
        
        const response = await fetch(`${API_BASE_URL}/comments`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(commentData)
        });
        
        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || '评论失败');
        }
        
        const newComment = await response.json();
        
        // 更新帖子的评论数
        updatePostCommentCount(postId, 1);
        
        return newComment;
        
    } catch (error) {
        console.error('发布评论失败:', error);
        showToast(`评论失败: ${error.message}`, 'error');
        return false;
    }
}

/**
 * 点赞帖子
 */
async function likePost(postId, likeButton) {
    if (!currentUser) {
        showToast('请先登录！', 'warning');
        return;
    }
    
    try {
        const likeData = {
            postId: postId,
            userId: currentUser.id
        };
        
        const isLiked = likeButton.classList.contains('liked');
        const endpoint = isLiked ? 'cancel-like' : 'like';
        
        const response = await fetch(`${API_BASE_URL}/posts/${endpoint}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(likeData)
        });
        
        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || '操作失败');
        }
        
        const updatedPost = await response.json();
        
        // 更新UI
        const likeCountSpan = likeButton.querySelector('span');
        const likeIcon = likeButton.querySelector('i');
        
        if (isLiked) {
            // 取消点赞
            likeButton.classList.remove('liked');
            likeIcon.className = 'far fa-heart';
            likeCountSpan.textContent = parseInt(likeCountSpan.textContent) - 1;
            showToast('已取消点赞', 'info');
        } else {
            // 点赞
            likeButton.classList.add('liked');
            likeIcon.className = 'fas fa-heart';
            likeCountSpan.textContent = parseInt(likeCountSpan.textContent) + 1;
            showToast('点赞成功！', 'success');
        }
        
    } catch (error) {
        console.error('点赞操作失败:', error);
        showToast(`操作失败: ${error.message}`, 'error');
    }
}

/**
 * 获取评论
 */
async function loadComments(postId, page = 0) {
    try {
        const response = await fetch(`${API_BASE_URL}/comments/post/${postId}?page=${page}&size=10`);
        
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const data = await response.json();
        return data;
        
    } catch (error) {
        console.error('获取评论失败:', error);
        return { comments: [], currentPage: 0, totalPages: 0 };
    }
}

/**
 * 搜索帖子
 */
async function performSearch(customKeyword) {
    const keyword = customKeyword || (function() {
        const searchInput = document.querySelector('.search-box input');
        return searchInput ? searchInput.value.trim() : '';
    })();
    
    if (!keyword) {
        showToast('请输入搜索关键词', 'warning');
        return;
    }
    
    try {
        showLoading(true);
        
        const response = await fetch(`${API_BASE_URL}/posts/search?keyword=${encodeURIComponent(keyword)}&page=0&size=10`);
        
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        
        const data = await response.json();
        
        // 清空现有内容
        clearPostList();
        
        if (data.posts && data.posts.length > 0) {
            data.posts.forEach(post => {
                addPostToDOM(post);
            });
            
            showToast(`找到 ${data.totalItems} 条结果`, 'success');
        } else {
            showNoPostsMessage(`没有找到关于"${keyword}"的帖子`);
        }
        
        showLoading(false);
        
    } catch (error) {
        console.error('搜索失败:', error);
        showToast('搜索失败，请稍后重试', 'error');
        showLoading(false);
    }
}

/**
 * 更新用户活跃时间
 */
async function updateUserActiveTime(userId) {
    try {
        await fetch(`${API_BASE_URL}/users/active/${userId}`, {
            method: 'POST'
        });
    } catch (error) {
        console.error('更新用户活跃时间失败:', error);
    }
}

// ==================== DOM操作函数 ====================

/**
 * 添加帖子到DOM
 */
function addPostToDOM(post, prepend = false) {
    const postContainer = document.querySelector('.post-list');
    if (!postContainer) return;
    
    const postElement = createPostElement(post);
    
    if (prepend && postContainer.firstChild) {
        postContainer.insertBefore(postElement, postContainer.firstChild);
    } else {
        // 插入到加载更多按钮之前
        const loadMoreBtn = document.getElementById('loadMoreBtn');
        if (loadMoreBtn) {
            postContainer.insertBefore(postElement, loadMoreBtn);
        } else {
            postContainer.appendChild(postElement);
        }
    }
    
    // 添加动画
    postElement.style.opacity = '0';
    postElement.style.transform = 'translateY(20px)';
    setTimeout(() => {
        postElement.style.opacity = '1';
        postElement.style.transform = 'translateY(0)';
        postElement.style.transition = '0.5s ease';
    }, 10);
}

/**
 * 创建帖子元素
 */
function createPostElement(post) {
    const postElement = document.createElement('article');
    postElement.className = 'post-card';
    postElement.dataset.postId = post.id;
    
    const formattedTime = formatTime(post.createdAt);
    
    postElement.innerHTML = `
        <div class="post-header">
            <img src="${post.userAvatar || 'https://randomuser.me/api/portraits/women/32.jpg'}" 
                 class="post-avatar" alt="${post.userName}的头像">
            <div class="post-user-info">
                <h5>${post.userName || '匿名用户'}</h5>
                <span class="post-time">${formattedTime} · ${post.category || '日常分享'}</span>
            </div>
        </div>
        
        <div class="post-content">
            <p>${escapeHtml(post.content)}</p>
        </div>
        
        <div class="post-stats">
            <button class="btn-like ${post.liked ? 'liked' : ''}">
                <i class="${post.liked ? 'fas' : 'far'} fa-heart"></i>
                <span>${post.likeCount || 0}</span>
            </button>
            <button class="btn-comment">
                <i class="far fa-comment"></i>
                <span>${post.commentCount || 0}</span>
            </button>
            <button class="btn-share">
                <i class="far fa-share-square"></i>
                分享
            </button>
        </div>
        
        <div class="comment-section" style="display: none; margin-top: 20px;">
            <div class="comment-input" style="display: flex; gap: 10px; margin-bottom: 15px;">
                <input type="text" class="comment-text" placeholder="写下你的评论..." style="flex: 1; padding: 8px 12px; border-radius: 20px; border: 1px solid rgba(255,212,120,0.2); background: #121b2d; color: white;">
                <button class="submit-comment gold-btn" style="padding: 8px 20px;">发送</button>
            </div>
            <div class="comments-list"></div>
        </div>
    `;
    
    // 绑定事件
    const likeBtn = postElement.querySelector('.btn-like');
    const commentBtn = postElement.querySelector('.btn-comment');
    const shareBtn = postElement.querySelector('.btn-share');
    const commentSection = postElement.querySelector('.comment-section');
    const commentInput = postElement.querySelector('.comment-text');
    const submitCommentBtn = postElement.querySelector('.submit-comment');
    
    likeBtn.addEventListener('click', function() {
        likePost(post.id, this);
    });
    
    commentBtn.addEventListener('click', function() {
        const isVisible = commentSection.style.display === 'block';
        commentSection.style.display = isVisible ? 'none' : 'block';
        
        if (!isVisible) {
            loadAndDisplayComments(post.id, postElement.querySelector('.comments-list'));
        }
    });
    
    shareBtn.addEventListener('click', function() {
        sharePost(post);
    });
    
    submitCommentBtn.addEventListener('click', async function() {
        const content = commentInput.value.trim();
        if (!content) {
            showToast('评论内容不能为空', 'warning');
            return;
        }
        
        const newComment = await submitComment(post.id, content);
        if (newComment) {
            commentInput.value = '';
            showToast('评论发布成功！', 'success');
            
            // 重新加载评论
            loadAndDisplayComments(post.id, postElement.querySelector('.comments-list'));
            
            // 更新评论计数
            const commentCountSpan = commentBtn.querySelector('span');
            commentCountSpan.textContent = parseInt(commentCountSpan.textContent) + 1;
        }
    });
    
    // 按Enter发送评论
    commentInput.addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            submitCommentBtn.click();
        }
    });
    
    return postElement;
}

/**
 * 加载并显示评论
 */
async function loadAndDisplayComments(postId, commentsContainer) {
    try {
        const data = await loadComments(postId);
        
        if (data.comments && data.comments.length > 0) {
            commentsContainer.innerHTML = data.comments.map(comment => `
                <div class="comment-item" style="padding: 10px 0; border-bottom: 1px solid rgba(255,212,120,0.1);">
                    <div style="display: flex; align-items: center; gap: 10px; margin-bottom: 5px;">
                        <img src="${comment.userAvatar || 'https://randomuser.me/api/portraits/women/32.jpg'}" 
                             style="width: 30px; height: 30px; border-radius: 50%;">
                        <strong style="color: #ffd58d; font-size: 14px;">${comment.userName}</strong>
                        <span style="color: #b6a78b; font-size: 12px;">${formatTime(comment.createdAt)}</span>
                    </div>
                    <p style="color: #e6d4ad; font-size: 14px; margin: 0; padding-left: 40px;">${escapeHtml(comment.content)}</p>
                </div>
            `).join('');
        } else {
            commentsContainer.innerHTML = '<p style="color: #b6a78b; text-align: center; padding: 20px;">还没有评论，快来抢沙发吧！</p>';
        }
    } catch (error) {
        console.error('加载评论失败:', error);
        commentsContainer.innerHTML = '<p style="color: #ff6b6b; text-align: center; padding: 20px;">加载评论失败</p>';
    }
}

/**
 * 更新帖子评论数
 */
function updatePostCommentCount(postId, increment) {
    const postElement = document.querySelector(`.post-card[data-post-id="${postId}"]`);
    if (postElement) {
        const commentCountSpan = postElement.querySelector('.btn-comment span');
        if (commentCountSpan) {
            commentCountSpan.textContent = parseInt(commentCountSpan.textContent) + increment;
        }
    }
}

/**
 * 清空帖子列表
 */
function clearPostList() {
    const postContainer = document.querySelector('.post-list');
    if (postContainer) {
        const postCards = postContainer.querySelectorAll('.post-card');
        postCards.forEach(card => {
            if (!card.classList.contains('sample-post')) { // 保留示例帖子
                card.remove();
            }
        });
    }
    
    currentPage = 0;
}

/**
 * 显示无帖子消息
 */
function showNoPostsMessage(message = '暂无帖子，快来发布第一条吧！') {
    const postContainer = document.querySelector('.post-list');
    if (!postContainer) return;
    
    const noPostsMsg = document.createElement('div');
    noPostsMsg.className = 'no-posts-message';
    noPostsMsg.innerHTML = `
        <div style="text-align: center; padding: 50px 20px; color: #b6a78b;">
            <i class="fas fa-cat" style="font-size: 48px; margin-bottom: 20px; color: #d7a34f;"></i>
            <h3 style="color: #ffd58d; margin-bottom: 10px;">${message}</h3>
            <p>成为第一个分享喵星日常的人吧！</p>
        </div>
    `;
    
    postContainer.appendChild(noPostsMsg);
}

// ==================== 工具函数 ====================

/**
 * 显示加载状态
 */
function showLoading(show) {
    let loadingIndicator = document.getElementById('loadingIndicator');
    
    if (show) {
        if (!loadingIndicator) {
            loadingIndicator = document.createElement('div');
            loadingIndicator.id = 'loadingIndicator';
            loadingIndicator.innerHTML = `
                <div style="
                    position: fixed;
                    top: 50%;
                    left: 50%;
                    transform: translate(-50%, -50%);
                    background: rgba(0,0,0,0.8);
                    padding: 20px 30px;
                    border-radius: 10px;
                    z-index: 9999;
                    display: flex;
                    flex-direction: column;
                    align-items: center;
                    gap: 15px;
                ">
                    <div class="spinner" style="
                        width: 40px;
                        height: 40px;
                        border: 4px solid rgba(255,213,125,0.3);
                        border-radius: 50%;
                        border-top-color: #d7a34f;
                        animation: spin 1s linear infinite;
                    "></div>
                    <p style="color: #ffd58d; margin: 0;">加载中...</p>
                </div>
            `;
            
            const style = document.createElement('style');
            style.textContent = `
                @keyframes spin {
                    0% { transform: rotate(0deg); }
                    100% { transform: rotate(360deg); }
                }
            `;
            document.head.appendChild(style);
            
            document.body.appendChild(loadingIndicator);
        }
    } else if (loadingIndicator) {
        loadingIndicator.remove();
    }
}

/**
 * 显示提示消息
 */
function showToast(message, type = 'info') {
    // 移除现有的toast
    const existingToasts = document.querySelectorAll('.community-toast');
    existingToasts.forEach(toast => toast.remove());
    
    // 创建新的toast
    const toast = document.createElement('div');
    toast.className = `community-toast toast-${type}`;
    toast.textContent = message;
    
    // 样式
    const bgColor = {
        'success': '#2ecc71',
        'error': '#e74c3c',
        'warning': '#f39c12',
        'info': '#3498db'
    }[type] || '#3498db';
    
    toast.style.cssText = `
        position: fixed;
        top: 100px;
        right: 20px;
        padding: 12px 20px;
        background: ${bgColor};
        color: white;
        border-radius: 8px;
        box-shadow: 0 4px 12px rgba(0,0,0,0.2);
        z-index: 9999;
        opacity: 0;
        transform: translateX(100px);
        transition: 0.3s;
        max-width: 300px;
    `;
    
    document.body.appendChild(toast);
    
    // 显示
    setTimeout(() => {
        toast.style.opacity = '1';
        toast.style.transform = 'translateX(0)';
    }, 10);
    
    // 3秒后消失
    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateX(100px)';
        setTimeout(() => {
            if (toast.parentNode) {
                toast.parentNode.removeChild(toast);
            }
        }, 300);
    }, 3000);
}

/**
 * 格式化时间
 */
function formatTime(dateTime) {
    if (!dateTime) return '刚刚';
    
    const date = new Date(dateTime);
    const now = new Date();
    const diff = Math.floor((now - date) / 1000); // 秒数差
    
    if (diff < 60) {
        return '刚刚';
    } else if (diff < 3600) {
        return Math.floor(diff / 60) + '分钟前';
    } else if (diff < 86400) {
        return Math.floor(diff / 3600) + '小时前';
    } else if (diff < 2592000) {
        return Math.floor(diff / 86400) + '天前';
    } else {
        return date.toLocaleDateString('zh-CN', {
            month: 'short',
            day: 'numeric'
        });
    }
}

/**
 * HTML转义
 */
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * 分享帖子
 */
function sharePost(post) {
    if (navigator.share) {
        navigator.share({
            title: `${post.userName} 在喵星社区的分享`,
            text: post.content.length > 100 ? post.content.substring(0, 100) + '...' : post.content,
            url: window.location.href
        })
        .then(() => showToast('分享成功！', 'success'))
        .catch(err => {
            console.log('分享失败:', err);
            copyPostLink(post);
        });
    } else {
        copyPostLink(post);
    }
}

/**
 * 复制帖子链接
 */
function copyPostLink(post) {
    const shareUrl = `${window.location.origin}?post=${post.id}`;
    navigator.clipboard.writeText(shareUrl)
        .then(() => showToast('链接已复制到剪贴板！', 'success'))
        .catch(err => {
            prompt('复制链接分享：', shareUrl);
        });
}

/**
 * 显示用户登录模态框
 */
/**
 * 显示用户登录弹窗 - 重定向到登录页面
 */
function showUserLoginModal() {
    window.location.href = 'login.html';
}

// ==================== 初始化卡片动画 ====================
const observer = new IntersectionObserver(entries => {
    entries.forEach(entry => {
        if (entry.isIntersecting) {
            entry.target.style.opacity = '1';
            entry.target.style.transform = 'translateY(0)';
        }
    });
}, { threshold: 0.1 });

// 观察现有卡片
document.addEventListener('DOMContentLoaded', function() {
    const cards = document.querySelectorAll('.post-card, .sidebar-card, .post-box');
    cards.forEach(card => {
        card.style.opacity = '0';
        card.style.transform = 'translateY(20px)';
        card.style.transition = '0.6s ease';
        observer.observe(card);
    });
});

// 暴露到全局，供 search.js 调用
window.performSearch = performSearch;