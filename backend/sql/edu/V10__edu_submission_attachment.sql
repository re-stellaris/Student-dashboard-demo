-- =====================================================================
-- V10：作业提交附件的一致性字段
-- ---------------------------------------------------------------------
-- 背景：edu_submission.attachment_url 只存了 URL，文件本体落在
--       ruoyi.profile 目录（本地是 .local/upload，被 .gitignore 排除）。
--       换机器 / 重克隆仓库 / docker 卷没挂上时，库里的链接全部 404，
--       而且没有任何地方能发现「文件已经不在了」。
--
-- 做法：
--   1. 提交时校验文件真实存在，并把字节数与 SHA-256 落库，便于事后对账；
--   2. 读取时按文件存在性回填 attachmentAvailable（非持久化字段），
--      前端据此显示「附件缺失」而不是给出一个死链。
--
-- 幂等：MySQL 8 的 add column 不支持 if not exists，
--       因此用 information_schema 判断后再执行 DDL。
-- =====================================================================

SET NAMES utf8mb4;

set @has_size := (select count(*)
                  from information_schema.columns
                  where table_schema = database()
                    and table_name = 'edu_submission'
                    and column_name = 'attachment_size');
set @ddl := if(@has_size = 0,
    'alter table edu_submission add column attachment_size bigint null comment ''附件字节数（提交时校验写入）'' after attachment_url',
    'select 1');
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

set @has_sha := (select count(*)
                 from information_schema.columns
                 where table_schema = database()
                   and table_name = 'edu_submission'
                   and column_name = 'attachment_sha256');
set @ddl := if(@has_sha = 0,
    'alter table edu_submission add column attachment_sha256 char(64) null comment ''附件 SHA-256（提交时校验写入）'' after attachment_size',
    'select 1');
prepare stmt from @ddl;
execute stmt;
deallocate prepare stmt;

-- 校验：应返回 2 行
select column_name, data_type
from information_schema.columns
where table_schema = database()
  and table_name = 'edu_submission'
  and column_name in ('attachment_size', 'attachment_sha256')
order by column_name;
