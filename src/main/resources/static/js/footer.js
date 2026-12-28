// ===== Footer 共享逻辑 =====
(function() {
    var toastTimer = null;
    var toast = document.getElementById('footerToast');
    if (!toast) {
        toast = document.createElement('div');
        toast.className = 'footer-toast';
        toast.id = 'footerToast';
        document.body.appendChild(toast);
    }

    window.showFooterToast = function(text) {
        toast.textContent = text + ' 功能即将上线，敬请期待 ~';
        toast.classList.add('show');
        if (toastTimer) clearTimeout(toastTimer);
        toastTimer = setTimeout(function() {
            toast.classList.remove('show');
        }, 2500);
    };
})();
