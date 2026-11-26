package com.ruoyi.education.course.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 发表课程留言请求体（POST /edu/courses/{courseId}/comments）
 *
 * <p>作者身份由后端从登录态解析，请求体只允许出现正文。</p>
 *
 * @author ruoyi-education
 */
public class CommentBody
{
    /** 留言正文 */
    @NotBlank(message = "留言内容不能为空")
    @Size(max = 1000, message = "留言内容不能超过 1000 字")
    private String content;

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }
}
