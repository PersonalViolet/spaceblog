-- Lua 脚本：处理评论投票逻辑
local mainKey = KEYS[1]       -- 进行add的键
local srem1Key = KEYS[2]    -- 进行srem的键
local srem2Key = KEYS[3]  -- 进行srem的键
local commentId = ARGV[1]     -- 评论 ID

-- 添加到main集合
redis.call('SADD', mainKey, commentId)

-- 从两个集合中移除
redis.call('SREM', srem1Key, commentId)
redis.call('SREM', srem2Key, commentId)

-- 返回操作结果（可选）
return 1  -- 表示成功执行
