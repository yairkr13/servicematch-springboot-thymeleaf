package com.yair_omer.ex4.servicematch.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

@Service
public class RateLimitService {

    // Limits
    private static final int MAX_PER_MINUTE = 1;
    private static final int MAX_PER_HOUR   = 5;

    private static final Duration WINDOW_MINUTE = Duration.ofMinutes(1);
    private static final Duration WINDOW_HOUR   = Duration.ofHours(1);

    private final ConcurrentHashMap<String, Deque<LocalDateTime>> userRequests = new ConcurrentHashMap<>();

    /** Returns true and records the request when allowed; returns false if blocked. */
    public boolean isAllowed(String username) {
        LocalDateTime now = LocalDateTime.now();
        Deque<LocalDateTime> q = userRequests.computeIfAbsent(username, k -> new ConcurrentLinkedDeque<>());
        prune(q, now);

        // Per minute
        long perMinute = countSince(q, now.minus(WINDOW_MINUTE));
        if (perMinute >= MAX_PER_MINUTE) {
            return false;
        }

        // Per hour
        long perHour = q.size();
        if (perHour >= MAX_PER_HOUR) {
            return false;
        }

        // Allowed
        q.addLast(now);
        return true;
    }

    /** Returns seconds until the next allowed request if currently blocked; 0 if allowed now. */
    public long getSecondsUntilNextAllowed(String username) {
        LocalDateTime now = LocalDateTime.now();
        Deque<LocalDateTime> q = userRequests.computeIfAbsent(username, k -> new ConcurrentLinkedDeque<>());
        prune(q, now);

        long waitMin  = secondsUntilUnderLimit(q, now, WINDOW_MINUTE, MAX_PER_MINUTE);
        long waitHour = secondsUntilUnderLimit(q, now, WINDOW_HOUR,   MAX_PER_HOUR);
        return Math.max(waitMin, waitHour);
    }

    /** Remove entries older than 1 hour (largest window). */
    private void prune(Deque<LocalDateTime> q, LocalDateTime now) {
        LocalDateTime cutoff = now.minus(WINDOW_HOUR);
        while (!q.isEmpty() && q.peekFirst().isBefore(cutoff)) {
            q.removeFirst();
        }
    }

    private long countSince(Deque<LocalDateTime> q, LocalDateTime sinceTime) {
        long count = 0;
        for (LocalDateTime t : q) {
            if (!t.isBefore(sinceTime)) count++;
        }
        return count;
    }

    private long secondsUntilUnderLimit(Deque<LocalDateTime> q,
                                        LocalDateTime now,
                                        Duration window,
                                        int maxAllowed) {
        LocalDateTime windowStart = now.minus(window);
        List<LocalDateTime> within = new ArrayList<>();
        for (LocalDateTime t : q) {
            if (!t.isBefore(windowStart)) {
                within.add(t);
            }
        }

        if (within.size() < maxAllowed) {
            return 0L;
        }

        within.sort(Comparator.naturalOrder());
        int idx = within.size() - maxAllowed; // oldest among the last 'maxAllowed'
        LocalDateTime oldestRelevant = within.get(idx);
        LocalDateTime nextAllowedAt = oldestRelevant.plus(window);
        long seconds = Duration.between(now, nextAllowedAt).getSeconds();
        return Math.max(0L, seconds);
    }
}
