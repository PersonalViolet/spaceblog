-- Lua脚本：使用Hash存储数据，Sorted Set维护时间顺序
-- KEYS[1]: 数据Hash键
-- KEYS[2]: 时间戳Sorted Set键
-- ARGV[1]: 字段名
-- ARGV[2]: 字段值
-- ARGV[3]: 最大条目数
-- ARGV[4]: 当前时间戳（毫秒）

local data_key = KEYS[1]
local time_key = KEYS[2]
local field = ARGV[1]
local value = ARGV[2]
local max_count = tonumber(ARGV[3])
local timestamp = tonumber(ARGV[4])

-- 1. 检查字段是否已存在
local exists = redis.call('HEXISTS', data_key, field)

if exists == 1 then
    -- 字段已存在，更新时间和值
    redis.call('HSET', data_key, field, value)
    redis.call('ZADD', time_key, timestamp, field)
else
    -- 字段不存在，检查是否超限
    local current_count = redis.call('ZCARD', time_key)

    if current_count >= max_count then
        -- 获取最旧的字段（分数最小的）
        local old_fields = redis.call('ZRANGE', time_key, 0, 0, 'WITHSCORES')
        if #old_fields > 0 then
            local old_field = old_fields[1]
            -- 从Hash和Sorted Set中删除
            redis.call('HDEL', data_key, old_field)
            redis.call('ZREM', time_key, old_field)
        end
    end

    -- 添加新字段
    redis.call('HSET', data_key, field, value)
    redis.call('ZADD', time_key, timestamp, field)
end

-- 返回当前字段数量
return redis.call('ZCARD', time_key)