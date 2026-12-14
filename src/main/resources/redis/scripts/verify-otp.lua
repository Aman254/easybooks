local challengeKey = KEYS[1]
local verificationRateKey = KEYS[2]
local registrationTokenKey = KEYS[3]

local challengeId = ARGV[1]
local submittedOtpHash = ARGV[2]
local maxAttempts = tonumber(ARGV[3])
local maxVerificationAttempts = tonumber(ARGV[4])
local rateLimitTtl = tonumber(ARGV[5])
local registrationTokenTtl = tonumber(ARGV[6])
local emailIdentifier = ARGV[7]

-- Validate configuration
if not maxAttempts or maxAttempts <= 0
        or not maxVerificationAttempts or maxVerificationAttempts <= 0
        or not rateLimitTtl or rateLimitTtl <= 0
        or not registrationTokenTtl or registrationTokenTtl <= 0 then
    return redis.error_reply("Invalid OTP verification configuration")
end

-- Check overall verification rate limit
local verificationAttempts = tonumber(
    redis.call("GET", verificationRateKey) or "0"
)

if verificationAttempts >= maxVerificationAttempts then
    return 5
end

local newVerificationAttempts = redis.call(
    "INCR", verificationRateKey
)

if newVerificationAttempts == 1 then
    redis.call("EXPIRE", verificationRateKey, rateLimitTtl)
end

-- Check whether challenge exists
if redis.call("EXISTS", challengeKey) == 0 then
    return 1
end

-- Protect against concurrent OTP resend
local storedChallengeId = redis.call(
    "HGET", challengeKey, "challengeId"
)

if storedChallengeId ~= challengeId then
    return 4
end

local attempts = tonumber(
    redis.call("HGET", challengeKey, "attempts")
)

if attempts >= maxAttempts then
    redis.call("DEL", challengeKey)
    return 3
end

local storedOtpHash = redis.call(
    "HGET", challengeKey, "otpHash"
)

-- Compare hashes without early exit
local function hashesEqual(first, second)
    if not first or not second or #first ~= #second then
        return false
    end

    local difference = 0

    for i = 1, #first do
        difference = bit.bor(
            difference,
            bit.bxor(string.byte(first, i), string.byte(second, i))
        )
    end

    return difference == 0
end

-- Incorrect OTP
if not hashesEqual(storedOtpHash, submittedOtpHash) then

    local newAttempts = redis.call(
        "HINCRBY", challengeKey, "attempts", 1
    )

    if newAttempts >= maxAttempts then
        redis.call("DEL", challengeKey)
        return 3
    end

    return 2
end

-- Correct OTP: create registration token
local tokenCreated = redis.call(
    "SET",
    registrationTokenKey,
    emailIdentifier,
    "EX",
    registrationTokenTtl,
    "NX"
)

if not tokenCreated then
    return redis.error_reply("Registration token collision")
end

-- Invalidate successfully verified OTP
redis.call("DEL", challengeKey)

return 0