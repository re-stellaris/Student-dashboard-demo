package com.ruoyi.education.course.controller;

import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.education.course.domain.EduCourseComment;
import com.ruoyi.education.course.dto.CommentBody;
import com.ruoyi.education.course.service.IEduCourseCommentService;

/**
 * 课程讨论区接口。
 *
 * <p>替代学生端旧的 localStorage 版本：留言落库后同一门课对所有登录用户可见。</p>
 *
 * @author ruoyi-education
 */
@RestController
@RequestMapping("/edu/courses")
public class EduCourseCommentController extends BaseController
{
    private final IEduCourseCommentService commentService;

    public EduCourseCommentController(IEduCourseCommentService commentService)
    {
        this.commentService = commentService;
    }

    /**
     * 查询课程留言（登录即可，新的在前）。
     */
    @GetMapping("/{courseId}/comments")
    public TableDataInfo list(@PathVariable("courseId") Long courseId)
    {
        List<EduCourseComment> list = commentService.selectComments(courseId);
        return getDataTable(list);
    }

    /**
     * 发表课程留言。
     */
    @Log(title = "课程留言", businessType = BusinessType.INSERT)
    @PostMapping("/{courseId}/comments")
    public AjaxResult add(@PathVariable("courseId") Long courseId, @Validated @RequestBody CommentBody body)
    {
        return success(commentService.addComment(courseId, body.getContent()));
    }

    /**
     * 删除本人留言（管理员可删任意留言）。
     */
    @Log(title = "课程留言", businessType = BusinessType.DELETE)
    @DeleteMapping("/comments/{commentId}")
    public AjaxResult remove(@PathVariable("commentId") Long commentId)
    {
        return toAjax(commentService.deleteComment(commentId));
    }
}
