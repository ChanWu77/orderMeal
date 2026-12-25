-- KEYS[1]: The Redis key for the dish stock (e.g., "dish:stock:1")
-- ARGV[1]: The quantity to deduct (e.g., 1)

local stock = tonumber(redis.call('get', KEYS[1]))
local qty = tonumber(ARGV[1])

-- 1. Key does not exist in Redis
if stock == nil then
    return -1
end

-- 2. Invalid quantity or insufficient stock
if qty == nil or qty <= 0 or stock < qty then
    return 0
end

-- 3. Atomically deduct stock and return remaining stock (or 1 for success)
local remaining = redis.call('decrby', KEYS[1], qty)
return remaining
