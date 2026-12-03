package com.ruoyi.education.course.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.ruoyi.education.course.domain.EduCourse;
import com.ruoyi.education.course.mapper.EduCourseMapper;

/**
 * 课程代码归一化回归测试。
 *
 * <p>学生端课程详情的链接用的是 SIS 的展示写法（{@code CSC 1001}），而
 * {@code edu_course.code} 存的是紧凑形式（{@code CSC1001}）。查询端不做归一化时
 * {@code /edu/courses/byCode/CSC%201001} 会被判成「课程不存在」，详情页于是整页空白
 * —— 这正是 2026-11 修复的缺陷。</p>
 *
 * <p>这里用手写的 {@link Proxy} 桩替代 Mockito：断言只关心「查询入参归一化后能不能命中」，
 * 不需要引入 mock 框架（也让 surefire 在无 agent 的环境里能跑）。</p>
 *
 * @author ruoyi
 */
class EduCourseCodeLookupTest
{
    /** 库里真实存储的写法 */
    private static final String DB_CODE = "CSC1001";

    private EduCourseServiceImpl serviceWith(EduCourseMapper courseMapper) throws Exception
    {
        EduCourseServiceImpl service = new EduCourseServiceImpl();
        Field field = EduCourseServiceImpl.class.getDeclaredField("courseMapper");
        field.setAccessible(true);
        field.set(service, courseMapper);
        return service;
    }

    /**
     * 模拟 edu_course：只有={@code CSC1001} 能命中，其余代码返回 null。
     */
    private EduCourseMapper mapperWithDbCodeOnly()
    {
        return stubMapper(code -> DB_CODE.equals(code) ? courseOf(DB_CODE) : null, 0);
    }

    private EduCourse courseOf(String code)
    {
        EduCourse course = new EduCourse();
        course.setCourseId(100580L);
        course.setCode(code);
        return course;
    }

    private EduCourseMapper stubMapper(Function<String, EduCourse> selectByCode, int countByCode)
    {
        return (EduCourseMapper) Proxy.newProxyInstance(
            EduCourseMapper.class.getClassLoader(),
            new Class<?>[] { EduCourseMapper.class },
            (proxy, method, args) -> {
                switch (method.getName())
                {
                    case "selectCourseByCode":
                        return selectByCode.apply((String) args[0]);
                    case "countCourseByCode":
                        return countByCode;
                    case "insertCourse":
                        return 1;
                    default:
                        break;
                }
                Class<?> returnType = method.getReturnType();
                if (returnType == int.class)
                {
                    return 0;
                }
                if (returnType == boolean.class)
                {
                    return false;
                }
                if (List.class.isAssignableFrom(returnType))
                {
                    return new ArrayList<>();
                }
                return null;
            });
    }

    @Test
    @DisplayName("带空格的展示写法能解析到紧凑代码")
    void spacedCodeResolvesToCompactCode() throws Exception
    {
        EduCourse course = serviceWith(mapperWithDbCodeOnly()).selectCourseByCode("CSC 1001");
        assertEquals(DB_CODE, course.getCode());
    }

    @Test
    @DisplayName("大小写与多余空白都被忽略")
    void caseAndSurroundingWhitespaceIgnored() throws Exception
    {
        EduCourse course = serviceWith(mapperWithDbCodeOnly()).selectCourseByCode("  csc   1001 ");
        assertEquals(DB_CODE, course.getCode());
    }

    @Test
    @DisplayName("确实不存在的代码仍然返回 null，不吞掉未命中")
    void unknownCodeStillReturnsNull() throws Exception
    {
        assertNull(serviceWith(stubMapper(code -> null, 0)).selectCourseByCode("NOPE 9999"));
    }

    @Test
    @DisplayName("写入时把代码归一成紧凑大写，避免库里出现两条同码记录")
    void insertStoresCompactCode() throws Exception
    {
        EduCourse form = new EduCourse();
        form.setCode(" csc 1001 ");
        serviceWith(stubMapper(code -> null, 0)).insertCourse(form);
        assertEquals(DB_CODE, form.getCode());
    }
}
