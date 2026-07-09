-- KEYS[1] = 用户已浏览文章集合 key
-- KEYS[2] = 文章浏览量 key
-- ARGV[1] = articleId
-- ARGV[2] = delta (通常是 1)

local added = redis.call('SADD', KEYS[1], ARGV[1])
if added == 1 then
    redis.call('INCRBY', KEYS[2], ARGV[2])
end
return added