/**
 * 喵星研究所 - 全局登录状态管理
 * 所有页面引入此脚本即可自动更新导航栏的登录状态
 */
(function () {
    function updateLoginState() {
        var savedUser = localStorage.getItem('community_user');
        var headerRight = document.getElementById('headerRight');
        if (!headerRight) return;

        if (savedUser) {
            try {
                var user = JSON.parse(savedUser);
                headerRight.innerHTML =
                    '<div class="search-box">' +
                    '<input type="text" placeholder="搜索猫咪相关内容">' +
                    '<button><i class="fa-solid fa-magnifying-glass"></i></button>' +
                    '</div>' +
                    '<a href="profile.html" class="login-btn user-link">' +
                    '<img src="' + (user.avatar || '/images/default-avatar.svg') + '" style="width:28px;height:28px;border-radius:50%;border:2px solid #d7a34f;object-fit:cover;" onerror="this.src=\'https://cdn.jsdelivr.net/npm/@fortawesome/fontawesome-free@6.5.2/svgs/solid/cat.svg\'">' +
                    '<span>' + user.username + '</span>' +
                    '</a>' +
                    '<a href="javascript:void(0)" class="login-btn" id="logoutBtn" style="font-size:14px;">退出</a>';

                var logoutBtn = document.getElementById('logoutBtn');
                if (logoutBtn) {
                    logoutBtn.addEventListener('click', function () {
                        if (user.id) {
                            fetch('/api/users/logout/' + user.id, { method: 'POST' }).catch(function () {});
                        }
                        localStorage.removeItem('community_user');
                        localStorage.removeItem('community_token');
                        window.location.href = 'login.html';
                    });
                }
            } catch (e) {
                // JSON解析失败，保持默认状态
            }
        }
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', updateLoginState);
    } else {
        updateLoginState();
    }
})();
