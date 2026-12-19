-- 已有数据库在更新两端后端前执行一次，新建数据库只需 advertisement_module.sql。
ALTER TABLE x_advertisement ADD COLUMN sort_order INT NOT NULL DEFAULT 0 COMMENT '显示顺序，数值越小越靠前';
-- 回滚时先恢复两端旧版本，备份排序值后再执行以下语句。
-- ALTER TABLE x_advertisement DROP COLUMN sort_order;
