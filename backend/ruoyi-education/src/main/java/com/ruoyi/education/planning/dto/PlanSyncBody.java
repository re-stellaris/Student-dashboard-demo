package com.ruoyi.education.planning.dto;

import java.util.List;
import jakarta.validation.constraints.Size;

/**
 * 课程篮同步入参（PUT /edu/plans/current/items）。
 *
 * <p>学生端仪表盘的「课程篮」原先只写 localStorage（{@code cuhksz_portfolio}），
 * 换设备即丢；这里把它落成当前学期的学习规划草稿。</p>
 *
 * @author ruoyi-education
 */
public class PlanSyncBody
{
    /** 目标学期；为空时取当前学期（edu_term.is_current） */
    private Long termId;

    /** 课程代码列表（与 edu_course.code 对应，按前端顺序保存） */
    @Size(max = 60, message = "一次最多同步 60 门课程")
    private List<String> courseCodes;

    public Long getTermId()
    {
        return termId;
    }

    public void setTermId(Long termId)
    {
        this.termId = termId;
    }

    public List<String> getCourseCodes()
    {
        return courseCodes;
    }

    public void setCourseCodes(List<String> courseCodes)
    {
        this.courseCodes = courseCodes;
    }
}
