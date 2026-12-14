local challengeKey = KEYS[1]
local cooldownKey = KEYS[2]
local emailRateKey = KEYS[3]
local ipRateKey = KEYS[4]

local challengeId = ARGV[1]
local otpHash = ARGV[2]
local otpTtl = tonumber(ARGV[3])
local cooldownTtl = tonumber(ARGV[4])
local maxEmailRequests = tonumber(ARGV[5])
local maxIpRequests = tonumber(ARGV[6])
local rateLimitTtl = tonumber(ARGV[7])

-- Validate configuration before modifying Redis
if not otpTtl or otpTtl <= 0
    or not cooldownTtl or cooldownTtl <= 0
    or not maxEmailRequests or maxEmailRequests <= 0
    or not maxIpRequests or maxIpRequests <= 0
    or not rateLimitTtl or rateLimitTtl <= 0 then
    return redis.error_reply("Invalid OTP configuration")
end

-- Check IP request limit
local ipRequests = tonumber(
    redis.call("GET", ipRateKey) or "0"
)

if ipRequests >= maxIpRequests then
    return 3
end

-- Count incoming requests from this IP
local newIpRequests = redis.call("INCR", ipRateKey)

if newIpRequests == 1 then
    redis.call("EXPIRE", ipRateKey, rateLimitTtl)
end

-- Check resend cooldown
if redis.call("EXISTS", cooldownKey) == 1 then
    return 1
end

-- Check email request limit
local emailRequests = tonumber(
    redis.call("GET", emailRateKey) or "0"
)

if emailRequests >= maxEmailRequests then
    return 2
end

-- Increment email request counter
local newEmailRequests = redis.call("INCR", emailRateKey)

if newEmailRequests == 1 then
    redis.call("EXPIRE", emailRateKey, rateLimitTtl)
end

-- Replace previous OTP challenge
redis.call("DEL", challengeKey)

redis.call(
    "HSET",
    challengeKey,
    "challengeId", challengeId,
    "otpHash", otpHash,
    "attempts", "0"
)

-- Set challenge expiration
redis.call("EXPIRE", challengeKey, otpTtl)

-- Set resend cooldown
redis.call(
    "SET",
    cooldownKey,
    "1",
    "EX",
    cooldownTtl
)

return 0