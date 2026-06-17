package com.example.bootleg.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// per evitare brute force sul login

@Service
public class LoginAttemptService {

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    private static final int MAX_ATTEMPTS = 5;
    private static final long BLOCK_TIME_SECONDS = 60;


    public void loginFailed(String key) {
        attempts.compute(key, (k, attempt) -> {
            if (attempt == null) {
                return new Attempt(1, Instant.now());
            }

            attempt.count++;
            attempt.lastAttempt = Instant.now();
            return attempt;
        });
    }


    public void loginSucceeded(String key) {
        attempts.remove(key);
    }


    public boolean isBlocked(String key) {
        Attempt attempt = attempts.get(key);

        if (attempt == null) return false;

        if (attempt.count >= MAX_ATTEMPTS) {
            long secondsSinceLast = Instant.now().getEpochSecond() - attempt.lastAttempt.getEpochSecond();

            if (secondsSinceLast < BLOCK_TIME_SECONDS) {
                return true;
            } else {
                attempts.remove(key);
                return false;
            }
        }

        return false;
    }


    static class Attempt {
        int count;
        Instant lastAttempt;

        Attempt(int count, Instant lastAttempt) {
            this.count = count;
            this.lastAttempt = lastAttempt;
        }
    }


}

