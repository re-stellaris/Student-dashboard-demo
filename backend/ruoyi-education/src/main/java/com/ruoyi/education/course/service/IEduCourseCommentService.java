package com.ruoyi.education.course.service;

import java.util.List;
import com.ruoyi.education.course.domain.EduCourseComment;

/**
 * 课程讨论区服务。
 *
 * <p>身份只取自登录态（{@code SecurityUtils.getUserId()}），不接受前端传入的用户ID。</p>
 *
 * @author ruoyi-education
 */
public interface IEduCourseCommentService
{
    /**
     * 查询某门课程的留言（新→旧，分页）。
     *
     * @param courseId 课程ID
     * @return 留言列表
     */
    List<EduCourseComment> selectComments(Long courseId);

    /**
     * 发表留言。
     *
     * @param courseId 课程ID
     * @param content 正文（去除首尾空白后 1..1000 字）
     * @return 新建的留言
     */
    EduCourseComment addComment(Long courseId, String content);

    /**
     * 删除留言：仅作者本人或管理员可删。
     *
     * @param commentId 留言ID
     * @return 影响行数
     */
    int deleteComment(Long commentId);
}
