/**
 * 公共布局脚本
 *
 * 架构：index.html 是外壳（左侧导航 + 右侧 iframe），各业务页面在 iframe 中加载。
 * 点击菜单只切换 iframe 的页面，外壳不刷新，菜单接口只在外壳加载时调用一次。
 * 当前页面记录在 URL hash 中（index.html#week-view.html），刷新、前进、后退都能保持。
 *
 * - 在外壳 index.html 中：渲染侧边栏并负责路由
 * - 在 iframe 内的业务页面中：什么都不做
 * - 业务页面被直接打开时：跳转到 index.html#当前页面
 */
(function() {
    var currentPage = location.pathname.split('/').pop() || 'index.html';

    // 业务页面运行在外壳 iframe 中，侧边栏由外壳提供
    if (window.self !== window.top) return;

    var currentUser = JSON.parse(localStorage.getItem('currentUser') || 'null');
    var token = localStorage.getItem('token');
    if (!token) { location.href = 'login.html'; return; }

    // 业务页面被直接打开（书签、旧链接），交给外壳加载
    if (currentPage !== 'index.html') {
        location.replace('index.html#' + currentPage);
        return;
    }

    // 完整菜单定义（前端维护顺序和图标）
    var ALL_MENUS = [
        { path: 'dashboard.html',        icon: '🏠', label: '工作台' },
        { path: 'week-view.html',        icon: '📅', label: '周排期' },
        { path: 'demand-manage.html',    icon: '📋', label: '需求管理' },
        { path: 'user-manage.html',      icon: '👥', label: '人员管理' },
        { path: 'role-manage.html',      icon: '🔑', label: '角色管理' },
        { path: 'permission-manage.html', icon: '🛡️', label: '权限管理' },
        { path: 'config-manage.html',    icon: '⚙️', label: '字典配置' }
    ];

    var DEFAULT_PAGE = 'week-view.html';
    var collapsed = localStorage.getItem('sidebarCollapsed') === 'true';
    function toggleIcon(c) { return c ? '›' : '‹'; }

    var sidebar = document.createElement('div');
    sidebar.className = 'sidebar' + (collapsed ? ' collapsed' : '');
    sidebar.innerHTML =
        '<div class="sidebar-inner">' +
            '<div class="logo"><span class="logo-icon">📊</span><span class="logo-text">任务排期管理</span></div>' +
            '<div class="nav-menu" id="sidebarNavMenu"></div>' +
            '<div class="user-area">' +
                '<span class="user-icon">👤</span>' +
                '<span class="user-name user-name-btn" title="修改密码">' + (currentUser ? currentUser.realName : '') + '</span>' +
                '<button class="logout-btn" title="退出登录">退出</button>' +
            '</div>' +
        '</div>' +
        '<div class="toggle-btn" title="收缩/展开导航">' + toggleIcon(collapsed) + '</div>';
    document.body.insertBefore(sidebar, document.body.firstChild);

    // ===== 右侧内容区：iframe =====
    var mainContent = document.createElement('div');
    mainContent.className = 'main-content shell-content';
    var frame = document.createElement('iframe');
    frame.className = 'content-frame';
    frame.name = 'contentFrame';
    mainContent.appendChild(frame);
    document.body.appendChild(mainContent);

    // 页面标题跟随 iframe 内页面
    frame.addEventListener('load', function() {
        try { document.title = frame.contentDocument.title || document.title; } catch (e) { /* 忽略 */ }
    });

    // 允许在 iframe 中打开的页面：只允许菜单里定义的页面，防止 hash 注入任意地址
    var allowedPaths = ALL_MENUS.map(function(m) { return m.path; });

    function routeFromHash() {
        var path;
        try { path = decodeURIComponent(location.hash.replace(/^#/, '')); } catch (e) { return null; }
        return allowedPaths.indexOf(path) >= 0 ? path : null;
    }

    function defaultPath() {
        if (allowedPaths.indexOf(DEFAULT_PAGE) >= 0) return DEFAULT_PAGE;
        return allowedPaths[0] || null;
    }

    function setActive(path) {
        var items = document.querySelectorAll('#sidebarNavMenu .nav-item');
        for (var i = 0; i < items.length; i++) {
            items[i].classList.toggle('active', items[i].getAttribute('data-path') === path);
        }
    }

    // 根据 hash 加载右侧页面；hash 无效时回到默认页
    function loadRoute() {
        var path = routeFromHash();
        if (!path) {
            var fallback = defaultPath();
            if (!fallback) { frame.removeAttribute('src'); return; }
            location.replace('#' + fallback);   // 不产生历史记录，触发 hashchange 后再加载
            return;
        }
        if (frame.getAttribute('src') !== path) frame.setAttribute('src', path);
        setActive(path);
    }

    window.addEventListener('hashchange', loadRoute);

    function renderMenus(paths) {
        var navMenu = document.getElementById('sidebarNavMenu');
        // 根据后端返回的菜单路径过滤，只显示有权限的菜单
        var visibleMenus = ALL_MENUS.filter(function(m) {
            return paths.indexOf(m.path) >= 0;
        });
        allowedPaths = visibleMenus.map(function(m) { return m.path; });
        if (visibleMenus.length === 0) {
            navMenu.innerHTML = '<div style="color:rgba(255,255,255,0.3);font-size:13px;padding:16px;text-align:center;">暂无菜单权限</div>';
            frame.removeAttribute('src');
            return;
        }
        navMenu.innerHTML = visibleMenus.map(function(m) {
            return '<a class="nav-item" href="#' + m.path + '" data-path="' + m.path + '">' +
                '<span class="nav-icon">' + m.icon + '</span>' +
                '<span class="nav-label">' + m.label + '</span></a>';
        }).join('');
        // 当前页面无权限时会回到默认页
        loadRoute();
    }

    // 点击当前已打开的菜单：只重新加载右侧页面
    document.getElementById('sidebarNavMenu').addEventListener('click', function(e) {
        var item = e.target.closest('.nav-item');
        if (!item) return;
        var path = item.getAttribute('data-path');
        if (routeFromHash() === path) {
            e.preventDefault();
            frame.contentWindow.location.reload();
        }
    });

    // 先按 hash 加载右侧页面，不等待菜单接口
    loadRoute();

    // 异步加载用户菜单权限，提取 permPath 列表做匹配（只在外壳加载时调用一次）
    fetch('api/permission/menus', {
        headers: { 'Authorization': 'Bearer ' + token }
    }).then(function(r) { return r.json(); }).then(function(res) {
        // 401 登录失效、428 需要先修改密码：回登录页
        if (res.code === 401 || res.code === 428) {
            localStorage.removeItem('token');
            localStorage.removeItem('currentUser');
            location.href = 'login.html';
            return;
        }
        if (res.code === 200 && res.data) {
            var paths = res.data.map(function(m) { return m.permPath; }).filter(Boolean);
            renderMenus(paths);
        } else {
            // 接口异常，降级显示基础菜单
            renderMenus(['dashboard.html', 'week-view.html']);
        }
    }).catch(function() {
        renderMenus(['dashboard.html', 'week-view.html']);
    });

    // 收缩/展开
    sidebar.querySelector('.toggle-btn').addEventListener('click', function() {
        collapsed = !collapsed;
        sidebar.classList.toggle('collapsed');
        this.textContent = toggleIcon(collapsed);
        localStorage.setItem('sidebarCollapsed', collapsed);
        window.dispatchEvent(new Event('resize'));
    });

    // 登出
    sidebar.querySelector('.logout-btn').addEventListener('click', function() {
        fetch('api/auth/logout', { method: 'POST', headers: { 'Authorization': 'Bearer ' + token } }).catch(function(){});
        localStorage.removeItem('token');
        localStorage.removeItem('currentUser');
        location.href = 'login.html';
    });

    // 修改密码
    sidebar.querySelector('.user-name-btn').addEventListener('click', function() { showChangePwdModal(); });

    // ===== 修改密码弹窗 =====
    var modal = document.createElement('div');
    modal.id = 'changePwdModal';
    modal.className = 'layout-modal-overlay';
    modal.innerHTML =
        '<div class="layout-modal">' +
            '<div class="layout-modal-header"><span>修改密码</span><span class="layout-modal-close" onclick="hideChangePwdModal()">×</span></div>' +
            '<div class="layout-modal-body">' +
                '<div class="layout-form-group"><label>原密码</label><input type="password" id="cpOldPwd" placeholder="请输入原密码"></div>' +
                '<div class="layout-form-group"><label>新密码</label><input type="password" id="cpNewPwd" placeholder="至少6位"></div>' +
                '<div class="layout-form-group"><label>确认新密码</label><input type="password" id="cpConfirmPwd" placeholder="再次输入新密码"></div>' +
                '<div id="cpErrMsg" style="color:#ff4d4f;font-size:13px;min-height:18px;margin-top:4px;"></div>' +
            '</div>' +
            '<div class="layout-modal-footer">' +
                '<button class="layout-btn" onclick="hideChangePwdModal()">取消</button>' +
                '<button class="layout-btn layout-btn-primary" onclick="submitChangePwd()">确认修改</button>' +
            '</div>' +
        '</div>';
    document.body.appendChild(modal);

    window.showChangePwdModal = function() {
        document.getElementById('cpOldPwd').value = '';
        document.getElementById('cpNewPwd').value = '';
        document.getElementById('cpConfirmPwd').value = '';
        document.getElementById('cpErrMsg').textContent = '';
        document.getElementById('changePwdModal').classList.add('active');
    };
    window.hideChangePwdModal = function() {
        document.getElementById('changePwdModal').classList.remove('active');
    };
    window.submitChangePwd = function() {
        var oldPwd = document.getElementById('cpOldPwd').value;
        var newPwd = document.getElementById('cpNewPwd').value;
        var confirmPwd = document.getElementById('cpConfirmPwd').value;
        var errEl = document.getElementById('cpErrMsg');
        if (!oldPwd) { errEl.textContent = '请输入原密码'; return; }
        if (!newPwd || newPwd.length < 6) { errEl.textContent = '新密码长度不能少于6位'; return; }
        if (newPwd !== confirmPwd) { errEl.textContent = '两次输入的新密码不一致'; return; }
        errEl.textContent = '';
        fetch('api/user/changePassword', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', 'Authorization': 'Bearer ' + token },
            body: JSON.stringify({ oldPassword: oldPwd, newPassword: newPwd, confirmPassword: confirmPwd })
        }).then(function(r) { return r.json(); }).then(function(res) {
            if (res.code === 200) {
                hideChangePwdModal();
                alert('密码修改成功，请重新登录');
                localStorage.removeItem('token');
                localStorage.removeItem('currentUser');
                location.href = 'login.html';
            } else {
                errEl.textContent = res.msg || '修改失败';
            }
        }).catch(function() { errEl.textContent = '网络错误，请重试'; });
    };
})();
