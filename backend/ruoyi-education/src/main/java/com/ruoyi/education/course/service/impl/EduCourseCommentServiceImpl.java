package com.ruoyi.education.course.service.impl;

import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.PageUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.education.course.domain.EduCourseComment;
import com.ruoyi.education.course.mapper.EduCourseCommentMapper;
import com.ruoyi.education.course.service.IEduCourseCommentService;

/**
 * 课程讨论区实现。
 *
 * <p>分页必须紧贴列表查询：前面的课程存在性校验也是一次数据库查询，
 * 若先 {@code startPage()} 再校验，PageHelper 的 LIMIT 会被拼到 count 查询上。</p>
 *
 * @author ruoyi-education
 */
@Service
public class EduCourseCommentServiceImpl implements IEduCourseCommentService
{
    /** 正文最大长度（与表结构一致） */
    private static final int MAX_CONTENT_LENGTH = 1000;

    private final EduCourseCommentMapper commentMapper;

    public EduCourseCommentServiceImpl(EduCourseCommentMapper commentMapper)
    {
        this.commentMapper = commentMapper;
    }

    @Override
    public List<EduCourseComment> selectComments(Long courseId)
    {
        if (courseId == null)
        {
            throw new ServiceException("课程ID不能为空");
        }
        if (commentMapper.countCourse(courseId) == 0)
        {
            throw new ServiceException("课程不存在");
        }
        Long currentUserId = SecurityUtils.getUserId();
        PageUtils.startPage();
        List<EduCourseComment> comments = commentMapper.selectByCourseId(courseId);
        if (comments != null)
        {
            boolean admin = SecurityUtils.isAdmin(currentUserId);
            for (EduCourseComment comment : comments)
            {
                comment.setMine(admin || currentUserId.equals(comment.getSysUserId()));
            }
        }
        return comments;
    }

    @Override
    public EduCourseComment addComment(Long courseId, String content)
    {
        if (courseId == null)
        {
            throw new ServiceException("课程ID不能为空");
        }
        String text = content == null ? "" : content.trim();
        if (text.isEmpty())
        {
            throw new ServiceException("留言内容不能为空");
        }
        if (text.length() > MAX_CONTENT_LENGTH)
        {
            throw new ServiceException("留言内容不能超过 " + MAX_CONTENT_LENGTH + " 字");
        }
        if (commentMapper.countCourse(courseId) == 0)
        {
            throw new ServiceException("课程不存在");
        }
        EduCourseComment comment = new EduCourseComment();
        comment.setCourseId(courseId);
        comment.setSysUserId(SecurityUtils.getUserId());
        comment.setAuthorName(currentDisplayName());
        comment.setContent(text);
        comment.setCreateBy(SecurityUtils.getUsername());
        commentMapper.insert(comment);
        comment.setMine(Boolean.TRUE);
        return comment;
    }

    @Override
    public int deleteComment(Long commentId)
    {
        if (commentId == null)
        {
            throw new ServiceException("留言ID不能为空");
        }
        EduCourseComment existing = commentMapper.selectById(commentId);
        if (existing == null)
        {
            throw new ServiceException("留言不存在或已删除");
        }
        Long currentUserId = SecurityUtils.getUserId();
        if (!SecurityUtils.isAdmin(currentUserId) && !currentUserId.equals(existing.getSysUserId()))
        {
            // 越权与不存在返回同一提示，避免探测
            throw new ServiceException("无权删除该留言");
        }
        return commentMapper.softDelete(commentId, SecurityUtils.getUsername());
    }

    /**
     * 取当前登录用户的显示名：优先昵称，退回账号名。
     *
     * @return 显示名
     */
    private String currentDisplayName()
    {
        Authentication authentication = SecurityUtils.getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser)
        {
            SysUser user = loginUser.getUser();
            if (user != null && StringUtils.isNotEmpty(user.getNickName()))
            {
                return user.getNickName();
            }
        }
        return SecurityUtils.getUsername();
    }
}
