/**
 * 公共分页条（后端分页）
 * 每次翻页或切换每页条数时由页面请求后端，本工具只负责分页条
 * 分页条结构只创建一次，之后每次查询只更新"共 N 条"和页码按钮，每页条数下拉框保持不变
 * 用法：
 *   var pager = new Pagination({ containerId: 'pagination', onPageChange: function(page) { 按 pager.pageSize 请求第 page 页 } });
 *   pager.setPageResult(res.data); // 传入后端返回的 { list, total, pageNum, pageSize }，更新分页条
 *   pager.currentPage              // 当前页码，刷新当前页时使用
 *   pager.pageSize                 // 当前每页条数，请求时带上
 */

/** 每页条数可选项，与后端 PageReqVO 的上限（500）保持一致 */
Pagination.PAGE_SIZES = [10, 20, 50, 100, 500];
/** 默认每页条数 */
Pagination.DEFAULT_PAGE_SIZE = 10;

function Pagination(opts) {
    this.containerId = opts.containerId || 'pagination';
    this.pageSize = opts.pageSize || Pagination.DEFAULT_PAGE_SIZE;
    this.onPageChange = opts.onPageChange || function() {};
    this.total = 0;
    this.currentPage = 1;
    this.els = null; // 分页条内的元素，首次渲染时创建
}

/**
 * 根据后端返回的分页结果更新分页条
 * 后端 JacksonConfig 把 long 序列化成字符串（如 "20"），这里统一转成数字，
 * 否则下拉框选中判断、页码高亮和"下一页"计算（"1" + 1 = "11"）都会出错
 */
Pagination.prototype.setPageResult = function(pageResult) {
    pageResult = pageResult || {};
    this.total = Number(pageResult.total) || 0;
    this.currentPage = Number(pageResult.pageNum) || 1;
    var size = Number(pageResult.pageSize);
    if (size) this.pageSize = size;
    this.render();
};

/** 跳转到指定页：交给页面请求，返回后再调用 setPageResult */
Pagination.prototype.goPage = function(page) {
    var totalPages = Math.max(1, Math.ceil(this.total / this.pageSize));
    if (page < 1 || page > totalPages || page === this.currentPage) return;
    this.onPageChange(page);
};

/** 切换每页条数：回到第 1 页重新查询 */
Pagination.prototype.changePageSize = function(size) {
    if (!size || size === this.pageSize) return;
    this.pageSize = size;
    this.onPageChange(1);
};

/** 首次渲染：创建分页条结构并绑定事件（只执行一次） */
Pagination.prototype.init = function() {
    var container = document.getElementById(this.containerId);
    if (!container) return false;
    var self = this;

    var info = document.createElement('span');
    info.className = 'page-info';

    var btns = document.createElement('span');
    btns.className = 'page-btns';
    // 事件委托：页码按钮每次重绘，监听只绑在外层一次
    btns.addEventListener('click', function(e) {
        var btn = e.target.closest('.page-btn');
        if (!btn || btn.classList.contains('disabled')) return;
        self.goPage(parseInt(btn.getAttribute('data-page'), 10));
    });

    var select = document.createElement('select');
    select.className = 'page-size';
    Pagination.PAGE_SIZES.forEach(function(size) {
        var opt = document.createElement('option');
        opt.value = size;
        opt.textContent = size + ' 条/页';
        select.appendChild(opt);
    });
    select.addEventListener('change', function() {
        self.changePageSize(parseInt(this.value, 10));
    });

    container.innerHTML = '';
    container.appendChild(info);
    container.appendChild(btns);
    container.appendChild(select);
    this.els = { info: info, btns: btns, select: select };
    return true;
};

/** 更新分页条：只改总条数和页码按钮，下拉框只同步选中值 */
Pagination.prototype.render = function() {
    if (!this.els && !this.init()) return;
    var totalPages = Math.max(1, Math.ceil(this.total / this.pageSize));
    var cur = this.currentPage;

    this.els.info.textContent = '共 ' + this.total + ' 条';

    var html = '<span class="page-btn' + (cur <= 1 ? ' disabled' : '') + '" data-page="' + (cur - 1) + '">‹</span>';
    var startP = Math.max(1, cur - 3);
    var endP = Math.min(totalPages, startP + 6);
    if (endP - startP < 6) startP = Math.max(1, endP - 6);
    for (var i = startP; i <= endP; i++) {
        html += '<span class="page-btn' + (i === cur ? ' active' : '') + '" data-page="' + i + '">' + i + '</span>';
    }
    html += '<span class="page-btn' + (cur >= totalPages ? ' disabled' : '') + '" data-page="' + (cur + 1) + '">›</span>';
    this.els.btns.innerHTML = html;

    if (this.els.select.value !== String(this.pageSize)) this.els.select.value = String(this.pageSize);
};
