package com.ruoyi.education.course.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 课程讨论区评论对象 edu_course_comment
 *
 * <p>评论按课程共享：同一门课的留言对所有登录用户可见，跨设备一致。
 * 旧的 localStorage 版本（{@code course_comments_<code>}）已被 V9 取代。</p>
 *
 * <p>非持久化字段：{@code mine} —— 当前登录用户是否为作者，仅供前端决定是否显示删除按钮。</p>
 *
 * @author ruoyi-education
 */
public class EduCourseComment extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 评论ID */
    private Long commentId;

    /** 课程ID */
    private Long courseId;

    /** 评论人系统用户ID */
    private Long sysUserId;

    /** 评论人显示名（发布时昵称快照） */
    private String authorName;

    /** 评论正文 */
    private String content;

    /** 非持久化：当前登录用户是否为作者 */
    private Boolean mine;

    public Long getCommentId()
    {
        return commentId;
    }

    public void setCommentId(Long commentId)
    {
        this.commentId = commentId;
    }

    public Long getCourseId()
    {
        return courseId;
    }

    public void setCourseId(Long courseId)
    {
        this.courseId = courseId;
    }

    public Long getSysUserId()
    {
        return sysUserId;
    }

    public void setSysUserId(Long sysUserId)
    {
        this.sysUserId = sysUserId;
    }

    public String getAuthorName()
    {
        return authorName;
    }

    public void setAuthorName(String authorName)
    {
        this.authorName = authorName;
    }

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    public Boolean getMine()
    {
        return mine;
    }

    public void setMine(Boolean mine)
    {
        this.mine = mine;
    }
}
