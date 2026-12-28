/**
 * 喵星研究所 - 登录/注册交互脚本
 */
const API_BASE = '/api/users';

document.addEventListener('DOMContentLoaded', function () {
    initLoginForm();
    initRegisterForm();
});

function initLoginForm() {
    const form = document.getElementById('loginForm');
    if (!form) return;

    const errEl = document.getElementById('loginError');

    form.addEventListener('submit', async function (e) {
        e.preventDefault();

        const username = document.getElementById('loginUsername').value.trim();
        const passField = document.getElementById('loginPassword');
        const password = passField.value;

        if (!username || !password) {
            showError(errEl, '请填写用户名和密码');
            return;
        }

        const btn = form.querySelector('.auth-btn');
        setLoading(btn, true);
        hideError(errEl);

        try {
            const res = await fetch(`${API_BASE}/login`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });

            const data = await res.json();

            if (!res.ok) {
                throw new Error(data.message || '登录失败');
            }

            // 保存用户信息与 token
            localStorage.setItem('community_user', JSON.stringify(data.user));
            localStorage.setItem('community_token', data.token);

            // 跳转到首页
            window.location.href = 'index.html';

        } catch (err) {
            showError(errEl, err.message);
            setLoading(btn, false);
        }
    });

    // 密码显隐切换
    bindPasswordToggle();
}

function initRegisterForm() {
    const form = document.getElementById('registerForm');
    if (!form) return;

    const errEl = document.getElementById('regError');
    const successEl = document.getElementById('regSuccess');

    form.addEventListener('submit', async function (e) {
        e.preventDefault();

        const username = document.getElementById('regUsername').value.trim();
        const email = document.getElementById('regEmail').value.trim();
        const password = document.getElementById('regPassword').value;

        if (!username || !email || !password) {
            showError(errEl, '请完整填写所有字段');
            return;
        }
        if (username.length < 2) {
            showError(errEl, '用户名至少2个字符');
            return;
        }
        if (password.length < 6) {
            showError(errEl, '密码至少6个字符');
            return;
        }

        const btn = form.querySelector('.auth-btn');
        setLoading(btn, true);
        hideError(errEl);
        hideSuccess(successEl);

        try {
            const res = await fetch(`${API_BASE}/register`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, email, password })
            });

            const data = await res.json();

            if (!res.ok) {
                throw new Error(data.message || '注册失败');
            }

            localStorage.setItem('community_user', JSON.stringify(data.user));
            localStorage.setItem('community_token', data.token);

            showSuccess(successEl, '注册成功！即将跳转到首页...');

            setTimeout(() => {
                window.location.href = 'index.html';
            }, 1500);

        } catch (err) {
            showError(errEl, err.message);
            setLoading(btn, false);
        }
    });

    bindPasswordToggle();
}

function bindPasswordToggle() {
    document.querySelectorAll('.toggle-password').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const wrapper = this.parentElement;
            const input = wrapper.querySelector('input');
            const icon = this.querySelector('i');

            if (input.type === 'password') {
                input.type = 'text';
                icon.className = 'fa-regular fa-eye-slash';
            } else {
                input.type = 'password';
                icon.className = 'fa-regular fa-eye';
            }
        });
    });
}

function setLoading(btn, loading) {
    if (loading) {
        btn.disabled = true;
        btn.querySelector('span').textContent = '处理中...';
    } else {
        btn.disabled = false;
        btn.querySelector('span').textContent = btn.closest('#loginForm') ? '登录' : '注册';
    }
}

function showError(el, msg) {
    if (!el) return;
    el.textContent = msg;
    el.style.display = 'block';
}

function hideError(el) {
    if (!el) return;
    el.style.display = 'none';
}

function showSuccess(el, msg) {
    if (!el) return;
    el.textContent = msg;
    el.style.display = 'block';
}

function hideSuccess(el) {
    if (!el) return;
    el.style.display = 'none';
}

document.addEventListener('input', function(e) { var err = e.target.closest('form')?.querySelector('.error-message'); if (err) err.style.display = 'none'; });

