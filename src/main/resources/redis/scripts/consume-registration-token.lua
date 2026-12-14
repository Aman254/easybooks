local tokenKey = KEYS[1]
local expectedEmailIdentifier = ARGV[1]

local storedEmailIdentifier = redis.call(
    "GET",
    tokenKey
)

-- Token does not exist or has expired
if not storedEmailIdentifier then
    return 0
end

-- Token belongs to a different email
if storedEmailIdentifier ~= expectedEmailIdentifier then
    return 0
end

-- Consume the token
redis.call("DEL", tokenKey)

return 1