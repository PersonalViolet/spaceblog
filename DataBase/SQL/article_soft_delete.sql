-- 已有数据库在部署两端后端前执行一次。历史文章默认未删除。
ALTER TABLE x_article ADD COLUMN deleted_at DATETIME DEFAULT NULL COMMENT '作者软删除时间（UTC）';
-- 回滚前备份已删除文章 ID 和删除时间，先将这些文章设为私密并隐藏，防止旧版公开。
-- UPDATE x_article SET status = 0, is_show = 0 WHERE deleted_at IS NOT NULL;
-- 回退两端应用后执行 ALTER TABLE x_article DROP COLUMN deleted_at;
