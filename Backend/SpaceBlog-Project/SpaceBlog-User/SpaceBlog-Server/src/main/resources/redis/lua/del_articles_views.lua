-- lua
-- ARGV[1] = set key pattern, e.g. "article:views:users:*"
-- ARGV[2] = scan COUNT 每次扫描数量（可选，默认1000）
-- ARGV[3] = 是否删除 articles:views:delta（"1" 则删除，否则不删除）
local pattern = ARGV[1] or "article:views:users:*"
local scanCount = tonumber(ARGV[2]) or 1000

local deleted = 0

-- 可选删除 hash key
if redis.call("EXISTS", "articles:views:delta:") == 1 then
        redis.call("DEL", "articles:views:delta:")
        deleted = deleted + 1
end

-- 使用 SCAN 批量删除匹配的 set key，避免阻塞
local cursor = "0"
repeat
    local res = redis.call("SCAN", cursor, "MATCH", pattern, "COUNT", scanCount)
    cursor = res[1]
    local keys = res[2]
    if keys and #keys > 0 then
        for i = 1, #keys do
            redis.call("DEL", keys[i])
            deleted = deleted + 1
        end
    end
until cursor == "0"

return deleted
