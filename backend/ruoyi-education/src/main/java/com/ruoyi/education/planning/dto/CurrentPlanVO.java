package com.ruoyi.education.planning.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 当前学期学习规划（学生端课程篮的服务端形态）。
 *
 * <p>对应接口：{@code GET /edu/plans/current} 与 {@code PUT /edu/plans/current/items}。
 * {@code courses} 按规划明细顺序返回，前端可直接作为课程篮渲染。</p>
 *
 * @author ruoyi-education
 */
public class CurrentPlanVO
{
    /** 规划ID */
    private Long planId;

    /** 学期ID */
    private Long termId;

    /** 学期代码，如 2026-27-1 */
    private String termCode;

    /** 规划标题 */
    private String title;

    /** 状态：DRAFT/VALIDATED/SUBMITTED/ARCHIVED */
    private String status;

    /** 校验结论：PASS/WARN/FAIL/空 */
    private String validationState;

    /** 计划总学分 */
    private BigDecimal totalUnits;

    /** 学分上限 */
    private BigDecimal unitLimit;

    /** 课程篮中的课程 */
    private List<BasketCourseVO> courses;

    /** 本次同步中未匹配到课程库的课程代码（避免静默丢弃） */
    private List<String> unmatchedCodes;

    public Long getPlanId()
    {
        return planId;
    }

    public void setPlanId(Long planId)
    {
        this.planId = planId;
    }

    public Long getTermId()
    {
        return termId;
    }

    public void setTermId(Long termId)
    {
        this.termId = termId;
    }

    public String getTermCode()
    {
        return termCode;
    }

    public void setTermCode(String termCode)
    {
        this.termCode = termCode;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getValidationState()
    {
        return validationState;
    }

    public void setValidationState(String validationState)
    {
        this.validationState = validationState;
    }

    public BigDecimal getTotalUnits()
    {
        return totalUnits;
    }

    public void setTotalUnits(BigDecimal totalUnits)
    {
        this.totalUnits = totalUnits;
    }

    public BigDecimal getUnitLimit()
    {
        return unitLimit;
    }

    public void setUnitLimit(BigDecimal unitLimit)
    {
        this.unitLimit = unitLimit;
    }

    public List<BasketCourseVO> getCourses()
    {
        return courses;
    }

    public void setCourses(List<BasketCourseVO> courses)
    {
        this.courses = courses;
    }

    public List<String> getUnmatchedCodes()
    {
        return unmatchedCodes;
    }

    public void setUnmatchedCodes(List<String> unmatchedCodes)
    {
        this.unmatchedCodes = unmatchedCodes;
    }
}
