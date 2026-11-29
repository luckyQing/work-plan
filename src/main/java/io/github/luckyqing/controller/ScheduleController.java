package io.github.luckyqing.controller;

import io.github.luckyqing.common.PageResult;
import io.github.luckyqing.common.R;
import io.github.luckyqing.vo.schedule.SchedulePersonRespVO;
import io.github.luckyqing.vo.schedule.ScheduleReqVO;
import io.github.luckyqing.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 排期视图接口
 * 提供周排期数据查询
 */
@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    @Autowired
    private ScheduleService scheduleService;

    /**
     * 分页获取周排期视图数据（按人员分页，pageSize 默认 20、最大 500）
     * 支持按部门、项目、关键词筛选，以及"只看自己"模式
     *
     * @param reqVO   查询参数
     * @param request HTTP请求（获取当前登录用户ID）
     * @return 当前页人员排期及总人数
     */
    @GetMapping("/week/page")
    public R<PageResult<SchedulePersonRespVO>> weekViewPage(@Valid ScheduleReqVO reqVO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return R.ok(scheduleService.pageWeekSchedule(reqVO, userId));
    }
}
