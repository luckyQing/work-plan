package io.github.luckyqing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.github.luckyqing.entity.UserEntity;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author collin.li
 * @since 2026-07-20
 */
public interface UserMapper extends BaseMapper<UserEntity> {

    /**
     * 分页查询周排期要展示的人员，按用户 ID 升序
     * 有关键词时，只返回在日期范围内有匹配任务（任务名或人员姓名包含关键词）的人员
     *
     * @param page      分页参数，由 MyBatis-Plus 分页插件追加 COUNT 和 LIMIT
     * @param status    只返回该状态的人员（传启用状态）
     * @param userId    只看某个人时传入，否则为 null
     * @param dept      部门，可为空
     * @param keyword   关键词，可为空
     * @param projectId 项目ID，仅在有关键词时参与筛选，可为空
     * @param startDate 周开始日期 yyyy-MM-dd
     * @param endDate   周结束日期 yyyy-MM-dd
     * @return 当前页人员（不含密码）
     */
    IPage<UserEntity> selectSchedulePersons(IPage<UserEntity> page,
                                            @Param("status") Integer status,
                                            @Param("userId") Long userId,
                                            @Param("dept") String dept,
                                            @Param("keyword") String keyword,
                                            @Param("projectId") Long projectId,
                                            @Param("startDate") String startDate,
                                            @Param("endDate") String endDate);
}
