-- =====================================================================
-- V9：课程讨论区评论落库（替换学生端旧的 localStorage 假社区）
-- ---------------------------------------------------------------------
-- 背景：/student/course/:code 的讨论区原先只写 localStorage
--       （键名 course_comments_<code>），导致「同一个讨论区，每个浏览器
--       各看各的」，换设备即丢失。这里改为服务端共享存储。
--
-- 接口（见 docs/architecture/api-contract.md 第 1 节）：
--   GET    /edu/courses/{courseId}/comments   留言列表（登录即可）
--   POST   /edu/courses/{courseId}/comments   发表留言（登录即可）
--   DELETE /edu/courses/comments/{commentId}  删除本人留言（管理员可删任意）
--
-- 权限：不新增 edu:* 权限标识，沿用「登录即可」的最小口径，
--       与 /edu/courses/{courseId} 等公共只读接口一致。
-- =====================================================================

SET NAMES utf8mb4;

create table if not exists edu_course_comment (
    comment_id   bigint        not null auto_increment comment '评论ID',
    course_id    bigint        not null                comment '课程ID（edu_course.course_id）',
    sys_user_id  bigint        not null                comment '评论人系统用户ID（edu: sys_user.sys_user_id）',
    author_name  varchar(64)   not null                comment '评论人显示名（发布时昵称快照，改昵称不回填）',
    content      varchar(1000) not null                comment '评论正文（纯文本，渲染时由前端转义）',
    del_flag     char(1)       not null default '0'    comment '删除标志（0存在 2删除）',
    create_by    varchar(64)   default ''              comment '创建者',
    create_time  datetime      null                    comment '创建时间',
    update_by    varchar(64)   default ''              comment '更新者',
    update_time  datetime      null                    comment '更新时间',
    primary key (comment_id),
    key idx_course_comment_course (course_id, del_flag, comment_id),
    key idx_course_comment_user (sys_user_id, del_flag),
    constraint fk_course_comment_course foreign key (course_id)
        references edu_course (course_id) on delete cascade
) engine = InnoDB
  default charset = utf8mb4
  collate = utf8mb4_unicode_ci comment = '课程讨论区评论（服务端共享，跨设备可见）';

-- 校验：应返回 1 行，columns=10
select count(*) as columns_count
from information_schema.columns
where table_schema = database() and table_name = 'edu_course_comment';
