package com.ruoyi.education.course.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import com.ruoyi.education.course.domain.EduCourseComment;

/**
 * 课程讨论区评论 Mapper（edu_course_comment）。
 *
 * @author ruoyi-education
 */
public interface EduCourseCommentMapper
{
    /**
     * 按课程查询留言（新→旧）。分页由服务层紧贴本查询开启。
     *
     * @param courseId 课程ID
     * @return 留言列表
     */
    @Select("select comment_id as commentId, course_id as courseId, sys_user_id as sysUserId, "
            + "author_name as authorName, content, create_time as createTime "
            + "from edu_course_comment where course_id = #{courseId} and del_flag = '0' "
            + "order by comment_id desc")
    List<EduCourseComment> selectByCourseId(@Param("courseId") Long courseId);

    /**
     * 查询单条留言（用于归属校验）。
     *
     * @param commentId 留言ID
     * @return 留言（不存在或已删除时返回 null）
     */
    @Select("select comment_id as commentId, course_id as courseId, sys_user_id as sysUserId "
            + "from edu_course_comment where comment_id = #{commentId} and del_flag = '0'")
    EduCourseComment selectById(@Param("commentId") Long commentId);

    /**
     * 统计课程是否存在（课程已下架/删除时不允许再留言）。
     *
     * @param courseId 课程ID
     * @return 1 表示存在
     */
    @Select("select count(1) from edu_course where course_id = #{courseId} and del_flag = '0'")
    int countCourse(@Param("courseId") Long courseId);

    /**
     * 新增留言。
     *
     * @param comment 留言
     * @return 影响行数
     */
    @Insert("insert into edu_course_comment (course_id, sys_user_id, author_name, content, del_flag, "
            + "create_by, create_time) values (#{courseId}, #{sysUserId}, #{authorName}, #{content}, '0', "
            + "#{createBy}, sysdate())")
    @Options(useGeneratedKeys = true, keyProperty = "commentId")
    int insert(EduCourseComment comment);

    /**
     * 逻辑删除留言。
     *
     * @param commentId 留言ID
     * @param updateBy 操作人
     * @return 影响行数
     */
    @Update("update edu_course_comment set del_flag = '2', update_by = #{updateBy}, update_time = sysdate() "
            + "where comment_id = #{commentId} and del_flag = '0'")
    int softDelete(@Param("commentId") Long commentId, @Param("updateBy") String updateBy);
}
