/**
 * 喵星研究所 - 品种收藏管理器
 * 基于 localStorage 持久化，无需后端支持
 * 全局对象: window.Favorites
 */
(function () {
    var STORAGE_KEY = 'community_favorites';

    /* ===== 读取/写入 localStorage ===== */
    function loadAll() {
        try {
            var raw = localStorage.getItem(STORAGE_KEY);
            return raw ? JSON.parse(raw) : [];
        } catch (e) {
            return [];
        }
    }

    function saveAll(list) {
        try {
            localStorage.setItem(STORAGE_KEY, JSON.stringify(list));
        } catch (e) {
            console.warn('收藏保存失败', e);
        }
    }

    /* ===== 公开 API ===== */
    var Favorites = {
        /**
         * 获取所有收藏品种
         * @returns {Array} 收藏列表，按添加时间倒序
         */
        getAll: function () {
            var list = loadAll();
            return list.sort(function (a, b) {
                return (b.addedAt || 0) - (a.addedAt || 0);
            });
        },

        /**
         * 获取收藏数量
         */
        getCount: function () {
            return loadAll().length;
        },

        /**
         * 判断某品种是否已收藏
         * @param {number|string} breedId
         */
        isFavorite: function (breedId) {
            var id = String(breedId);
            return loadAll().some(function (item) {
                return String(item.id) === id;
            });
        },

        /**
         * 添加收藏
         * @param {Object} breed - 品种对象，至少包含 id
         */
        add: function (breed) {
            if (!breed || !breed.id) return false;
            var id = String(breed.id);
            var list = loadAll();
            if (list.some(function (item) { return String(item.id) === id; })) {
                return false; // 已存在
            }
            list.push({
                id: breed.id,
                name: breed.name || '',
                englishName: breed.englishName || '',
                origin: breed.origin || '',
                hairType: breed.hairType || '',
                bodyType: breed.bodyType || '',
                lifespan: breed.lifespan || '',
                imageUrl: breed.imageUrl || '',
                temperament: breed.temperament || '',
                tags: breed.tags || '',
                addedAt: Date.now()
            });
            saveAll(list);
            this._notify();
            return true;
        },

        /**
         * 移除收藏
         * @param {number|string} breedId
         */
        remove: function (breedId) {
            var id = String(breedId);
            var list = loadAll();
            var filtered = list.filter(function (item) {
                return String(item.id) !== id;
            });
            if (filtered.length !== list.length) {
                saveAll(filtered);
                this._notify();
                return true;
            }
            return false;
        },

        /**
         * 切换收藏状态
         * @param {Object} breed - 品种对象
         * @returns {boolean} 切换后的状态（true=已收藏）
         */
        toggle: function (breed) {
            if (!breed || !breed.id) return false;
            if (this.isFavorite(breed.id)) {
                this.remove(breed.id);
                return false;
            } else {
                this.add(breed);
                return true;
            }
        },

        /**
         * 清空所有收藏
         */
        clear: function () {
            saveAll([]);
            this._notify();
        },

        /* ===== 事件通知 ===== */
        _listeners: [],

        /**
         * 注册收藏变化监听器
         * @param {Function} callback - 回调函数，接收当前收藏列表
         */
        onChange: function (callback) {
            if (typeof callback === 'function') {
                this._listeners.push(callback);
            }
        },

        _notify: function () {
            var list = this.getAll();
            this._listeners.forEach(function (fn) {
                try { fn(list); } catch (e) { console.warn(e); }
            });
        }
    };

    window.Favorites = Favorites;
})();
