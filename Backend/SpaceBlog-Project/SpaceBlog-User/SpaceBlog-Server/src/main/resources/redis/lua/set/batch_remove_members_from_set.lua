--local key = KEYS[1]
--local key_type = redis.call('TYPE', key).ok
--
---- 检查key是否存在且类型为set
--if key_type == 'none' then
--    return 0
--elseif key_type ~= 'set' then
--    return redis.error_reply('WRONGTYPE Operation against a key holding the wrong kind of value')
--end
--
---- 兼容 Lua 5.1 和 Lua 5.2+
--local unpack = unpack or table.unpack
--
--local result = 0
--
---- 如果 ARGV 不为空，则执行批量删除
--if #ARGV > 0 then
--    result = redis.call('SREM', key, unpack(ARGV))
--end
--
--return result
--
--
-- 安全批量删除，包含key存在性检查
-- KEYS[1]: Set的key
-- ARGV[1..n]: 要删除的元素列表
--
local key = KEYS[1]
local key_type = redis.call('TYPE', key).ok

-- 检查key是否存在且类型为set
if key_type == 'none' then
    return 0
elseif key_type ~= 'set' then
    return redis.error_reply('WRONGTYPE Operation against a key holding the wrong kind of value')
end

-- 兼容 Lua 5.1 和 Lua 5.2+
local unpack = unpack or table.unpack

local result = 0

-- 如果 ARGV 不为空，则执行批量删除
if #ARGV > 0 then
    result = redis.call('SREM', key, unpack(ARGV))
end

return result




