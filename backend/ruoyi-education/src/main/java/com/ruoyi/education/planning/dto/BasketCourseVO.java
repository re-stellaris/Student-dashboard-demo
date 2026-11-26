package com.ruoyi.education.planning.dto;

import java.math.BigDecimal;

/**
 * 课程篮中的一门课（学生端仪表盘展示用）。
 *
 * <p>字段与 {@code EduCourse} 的可展示子集对齐，便于前端直接把规划明细渲染成课程篮卡片；
 * {@code offeredTerms} / {@code outlineStatus} 保持原始文本，展示口径由前端决定。</p>
 *
 * @author ruoyi-education
 */
public class BasketCourseVO
{
    /** 课程ID */
    private Long courseId;

    /** 课程代码 */
    private String code;

    /** 课程名（中文优先，缺失时用英文） */
    private String title;

    /** 学分 */
    private BigDecimal units;

    /** 开课学院 */
    private String school;

    /** 课程类别 */
    private String category;

    /** 课程层级 */
    private Integer level;

    /** 历史开课学期（换行分隔的原始文本） */
    private String offeredTerms;

    /** 大纲状态（saved_outline / ghost_outline_unavailable） */
    private String outlineStatus;

    public Long getCourseId()
    {
        return courseId;
    }

    public void setCourseId(Long courseId)
    {
        this.courseId = courseId;
    }

    public String getCode()
    {
        return code;
    }

    public void setCode(String code)
    {
        this.code = code;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public BigDecimal getUnits()
    {
        return units;
    }

    public void setUnits(BigDecimal units)
    {
        this.units = units;
    }

    public String getSchool()
    {
        return school;
    }

    public void setSchool(String school)
    {
        this.school = school;
    }

    public String getCategory()
    {
        return category;
    }

    public void setCategory(String category)
    {
        this.category = category;
    }

    public Integer getLevel()
    {
        return level;
    }

    public void setLevel(Integer level)
    {
        this.level = level;
    }

    public String getOfferedTerms()
    {
        return offeredTerms;
    }

    public void setOfferedTerms(String offeredTerms)
    {
        this.offeredTerms = offeredTerms;
    }

    public String getOutlineStatus()
    {
        return outlineStatus;
    }

    public void setOutlineStatus(String outlineStatus)
    {
        this.outlineStatus = outlineStatus;
    }
}
