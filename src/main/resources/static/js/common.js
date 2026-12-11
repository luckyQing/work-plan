/**
 * 业务页面公共脚本：登录信息、接口请求、401 处理、字典加载、HTML 转义
 *
 * 引入方式：在页面自己的 <script> 之前引入
 *   <script src="js/common.js"></script>
 *
 * 提供的全局变量和方法：
 *   token / currentUser          当前登录 token 和用户信息
 *   api(url, method, body)       请求接口，返回 Promise<{code,msg,data}>；401 时清除登录信息并跳转登录页
 *   toLogin()                    清除登录信息并跳转登录页
 *   dictData                     字典缓存 { 类别: [{configValue, configLabel, ...}] }，loadDict() 后可用
 *   loadDict([callback])         加载全部字典，返回 Promise<dictData>
 *   fillSelect(selId, type, defaultVal)  用字典填充下拉框
 *   getDictLabel(type, value)    字典值转显示名称，找不到时返回原值
 *   escapeHtml(s)                转义 HTML 特殊字符，拼接 innerHTML 时使用
 */

var token = localStorage.getItem('token');
var currentUser = JSON.parse(localStorage.getItem('currentUser') || 'null');

/** 清除登录信息并跳转登录页；在外壳 iframe 中时整页跳转，不把登录页嵌在右侧 */
function toLogin() {
    localStorage.removeItem('token');
    localStorage.removeItem('currentUser');
    (window.top || window).location.href = 'login.html';
}

if (!token) { toLogin(); }

/**
 * 请求接口
 * @param url    相对路径，如 'api/user/page?pageNum=1'
 * @param method 默认 GET
 * @param body   请求体对象，自动转 JSON
 * @return Promise，resolve 后端返回的 {code, msg, data}；登录失效时 reject
 */
function api(url, method, body) {
    var opts = { method: method || 'GET', headers: { 'Content-Type': 'application/json' } };
    if (token) opts.headers['Authorization'] = 'Bearer ' + token;
    if (body) opts.body = JSON.stringify(body);
    return fetch(url, opts).then(function(r) { return r.json(); }).then(function(data) {
        if (data.code === 401) { toLogin(); throw new Error('未登录'); }
        // 428：需要先修改密码（如登录后被管理员重置），回登录页走修改密码流程
        if (data.code === 428) { toLogin(); throw new Error('需要先修改密码'); }
        return data;
    });
}

/* ===== 字典 ===== */

var dictData = {};

/**
 * 加载全部字典到 dictData
 * @param callback 可选，加载完成后调用（失败时也会调用，此时 dictData 为空对象）
 * @return Promise<dictData>
 */
function loadDict(callback) {
    return api('api/config/all').then(function(res) {
        if (res.code === 200) dictData = res.data || {};
        if (callback) callback(dictData);
        return dictData;
    });
}

/** 用某类字典填充下拉框，defaultVal 对应的项默认选中 */
function fillSelect(selId, type, defaultVal) {
    var sel = document.getElementById(selId);
    if (!sel || !dictData[type]) return;
    var html = '';
    dictData[type].forEach(function(d) {
        html += '<option value="' + escapeHtml(d.configValue) + '"' + (d.configValue == defaultVal ? ' selected' : '') + '>'
            + escapeHtml(d.configLabel) + '</option>';
    });
    sel.innerHTML = html;
}

/** 字典值转显示名称；找不到时返回原值，空值返回空串 */
function getDictLabel(type, value) {
    var list = dictData[type] || [];
    for (var i = 0; i < list.length; i++) {
        if (list[i].configValue == value) return list[i].configLabel;
    }
    return value == null ? '' : value;
}

/* ===== 工具 ===== */

/** 转义 HTML 特殊字符 */
function escapeHtml(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, function(c) {
        return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
}
