package com.ruoyi.education.planning.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import com.ruoyi.education.planning.dto.BasketCourseVO;

/**
 * 课程篮（当前学期计划）只读查询。
 *
 * <p>只服务于 {@code /edu/plans/current}：把学生端课程篮的课程代码换成可展示的课程卡片，
 * 以及解析“当前学期”。不参与规则引擎，也不做任何写入。</p>
 *
 * @author ruoyi-education
 */
public interface PlanBasketMapper
{
    /**
     * 按课程代码批量查询课程卡片。
     *
     * @param codes 课程代码（非空，去重后调用）
     * @return 课程卡片
     */
    @Select("<script>select c.course_id as courseId, c.code, "
            + "ifnull(nullif(c.title_zh, ''), c.title_en) as title, c.credits as units, "
            + "c.school, c.category, c.level, c.offered_terms as offeredTerms, "
            + "c.outline_status as outlineStatus "
            + "from edu_course c where c.del_flag = '0' and c.code in "
            + "<foreach collection='codes' item='code' open='(' separator=',' close=')'>#{code}</foreach>"
            + "</script>")
    List<BasketCourseVO> selectCoursesByCodes(@Param("codes") List<String> codes);

    /**
     * 当前学期ID（edu_term.is_current = '1' 优先，否则取最新学期代码）。
     *
     * @return 学期ID，未配置时返回 null
     */
    @Select("select term_id from edu_term where status = '0' "
            + "order by (is_current = '1') desc, term_code desc limit 1")
    Long selectCurrentTermId();

    /**
     * 学期代码。
     *
     * @param termId 学期ID
     * @return 学期代码
     */
    @Select("select term_code from edu_term where term_id = #{termId}")
    String selectTermCode(@Param("termId") Long termId);
}
