/**
 * 公共分页条（后端分页）
 * 每次翻页或切换每页条数时由页面请求后端，本工具只负责渲染分页条
 * 用法：
 *   var pager = new Pagination({ containerId: 'pagination', onPageChange: function(page) { 按 pager.pageSize 请求第 page 页 } });
 *   pager.setPageResult(res.data); // 传入后端返回的 { list, total, pageNum, pageSize }，渲染分页条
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
}

/**
 * 根据后端返回的分页结果渲染分页条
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
    if (page < 1 || page > totalPages) return;
    this.onPageChange(page);
};

/** 切换每页条数：回到第 1 页重新查询 */
Pagination.prototype.changePageSize = function(size) {
    if (!size || size === this.pageSize) return;
    this.pageSize = size;
    this.onPageChange(1);
};

/** 渲染分页条 */
Pagination.prototype.render = function() {
    var total = this.total;
    var totalPages = Math.max(1, Math.ceil(total / this.pageSize));
    var container = document.getElementById(this.containerId);
    if (!container) return;
    var self = this;
    var html = '<span class="page-info">共 ' + total + ' 条</span>';
    html += '<span class="page-btn' + (this.currentPage <= 1 ? ' disabled' : '') + '" data-page="' + (this.currentPage - 1) + '">‹</span>';
    var startP = Math.max(1, this.currentPage - 3);
    var endP = Math.min(totalPages, startP + 6);
    if (endP - startP < 6) startP = Math.max(1, endP - 6);
    for (var i = startP; i <= endP; i++) {
        html += '<span class="page-btn' + (i === this.currentPage ? ' active' : '') + '" data-page="' + i + '">' + i + '</span>';
    }
    html += '<span class="page-btn' + (this.currentPage >= totalPages ? ' disabled' : '') + '" data-page="' + (this.currentPage + 1) + '">›</span>';

    // 每页条数选择
    html += '<select class="page-size">';
    Pagination.PAGE_SIZES.forEach(function(size) {
        html += '<option value="' + size + '"' + (size === self.pageSize ? ' selected' : '') + '>' + size + ' 条/页</option>';
    });
    html += '</select>';
    container.innerHTML = html;

    // 绑定点击
    container.querySelectorAll('.page-btn').forEach(function(btn) {
        btn.addEventListener('click', function() {
            var p = parseInt(this.getAttribute('data-page'));
            self.goPage(p);
        });
    });
    container.querySelector('.page-size').addEventListener('change', function() {
        self.changePageSize(parseInt(this.value));
    });
};
