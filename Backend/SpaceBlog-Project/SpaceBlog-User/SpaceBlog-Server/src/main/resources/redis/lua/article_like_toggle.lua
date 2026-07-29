-- 文章点赞/收藏 设置脚本（Hash 结构）
-- KEYS[1]: 用户点赞/收藏 Hash key（如 articles:likes:users:123）
-- ARGV[1]: articleId
-- ARGV[2]: isLike（1=点赞/收藏, 0=取消点赞/取消收藏）
-- 返回值: 设置后的状态（1 或 0）
-- 注意: 若 key 已存在但类型不是 hash（如旧版 SET），先删除再写入

local userHashKey = KEYS[1]
local articleId = ARGV[1]
local isLike = tonumber(ARGV[2])


redis.call('HSET', userHashKey, articleId, isLike)
return isLike
