/**
 * 喵星研究所 - 全局搜索逻辑
 * 让所有页面顶栏搜索框统一可用
 * 策略：
 *   - 在 breeds.html → 触发页面内品种搜索框过滤
 *   - 在 knowledge.html → 触发页面内文章搜索框过滤
 *   - 在 community.html → 触发页面内帖子搜索
 *   - 在其他页面 → 跳转到 breeds.html?search=关键词
 */
(function () {
    function bindSearch() {
        var headerRight = document.getElementById('headerRight');
        if (!headerRight) return;

        // 用事件委托，因为 auth-state.js 可能重建 DOM
        headerRight.addEventListener('click', function (e) {
            var btn = e.target.closest('.search-box button');
            if (btn) {
                e.preventDefault();
                doSearch();
                return;
            }
            // 点击搜索框内图标也触发
            if (e.target.closest('.search-box') && e.target.tagName === 'I') {
                e.preventDefault();
                doSearch();
                return;
            }
        });

        // 回车搜索
        headerRight.addEventListener('keydown', function (e) {
            if (e.key === 'Enter') {
                var input = e.target.closest('.search-box input');
                if (input) {
                    e.preventDefault();
                    doSearch();
                }
            }
        });
    }

    function getSearchKeyword() {
        var input = document.querySelector('.search-box input');
        if (input) return input.value.trim();
        return '';
    }

    function doSearch() {
        var keyword = getSearchKeyword();
        if (!keyword) return; // 空关键词不操作

        var page = getCurrentPage();

        switch (page) {
            case 'breeds.html':
                triggerLocalSearch('breedSearch', keyword);
                break;
            case 'knowledge.html':
                triggerLocalSearch('knowledgeSearch', keyword);
                break;
            case 'community.html':
                triggerCommunitySearch(keyword);
                break;
            default:
                // 其他页面跳转到品种百科页搜索
                window.location.href = 'breeds.html?search=' + encodeURIComponent(keyword);
                break;
        }
    }

    function getCurrentPage() {
        var path = window.location.pathname.split('/').pop();
        return path || 'index.html';
    }

    function triggerLocalSearch(inputId, keyword) {
        var input = document.getElementById(inputId);
        if (input) {
            input.value = keyword;
            // 触发 input 事件让页面过滤逻辑生效
            input.dispatchEvent(new Event('input', { bubbles: true }));
            // 滚动到搜索区域
            input.scrollIntoView({ behavior: 'smooth', block: 'center' });
            input.focus();
        }
    }

    function triggerCommunitySearch(keyword) {
        // community.js 中有 performSearch 函数
        var headerInput = document.querySelector('.search-box input');
        if (headerInput) headerInput.value = keyword;

        // 尝试调用 community.js 的搜索函数
        if (typeof window.performSearch === 'function') {
            window.performSearch(keyword);
        } else {
            // 退化方案：查找社区搜索按钮并触发
            var searchBtn = document.querySelector('.community-search-btn');
            if (searchBtn) searchBtn.click();
        }
    }

    // 读取 URL 参数 ?search= 并预填到页面搜索框
    function prefillFromURL() {
        var params = new URLSearchParams(window.location.search);
        var searchParam = params.get('search');
        if (searchParam) {
            var page = getCurrentPage();
            var inputId = null;

            if (page === 'breeds.html') inputId = 'breedSearch';
            else if (page === 'knowledge.html') inputId = 'knowledgeSearch';

            if (inputId) {
                // 延迟执行，等页面数据加载完成
                setTimeout(function () {
                    var input = document.getElementById(inputId);
                    if (input) {
                        input.value = searchParam;
                        input.dispatchEvent(new Event('input', { bubbles: true }));
                        input.scrollIntoView({ behavior: 'smooth', block: 'center' });
                    }
                }, 800);
            }
        }
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function () {
            bindSearch();
            prefillFromURL();
        });
    } else {
        bindSearch();
        prefillFromURL();
    }

    // auth-state.js 在 DOMContentLoaded 后重建 headerRight，
    // 延迟重新绑定确保事件委托生效
    document.addEventListener('DOMContentLoaded', function () {
        setTimeout(bindSearch, 100);
    });
})();
