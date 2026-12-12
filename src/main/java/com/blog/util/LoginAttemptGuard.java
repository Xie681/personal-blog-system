package com.blog.util;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.LongSupplier;

/** 单实例的内存限流：同一来源+账号5次/5分钟，同一来源30次/5分钟。 */
public final class LoginAttemptGuard {
    private static final long WINDOW = 300_000L;
    private static final int MAX_KEYS = 10_000;
    private final Map<String, Window> accounts = new HashMap<>();
    private final Map<String, Window> sources = new HashMap<>();
    private final LongSupplier clock;

    private static final class Window {
        final long expiresAt;
        int count;
        Window(long now) { expiresAt = now + WINDOW; }
    }

    public LoginAttemptGuard() { this(System::currentTimeMillis); }
    public LoginAttemptGuard(LongSupplier clock) { this.clock = clock; }

    private String key(String source, String username) {
        return source + "\n" + username.strip().toLowerCase(Locale.ROOT);
    }

    /** 返回0代表放行；正数代表还需等待的秒数。检查与计数原子执行。 */
    public synchronized long reserve(String source, String username) {
        long now = clock.getAsLong();
        accounts.values().removeIf(w -> w.expiresAt <= now);
        sources.values().removeIf(w -> w.expiresAt <= now);
        String key = key(source, username);
        Window account = accounts.get(key), ip = sources.get(source);
        long wait = Math.max(waitMillis(account, 5, now), waitMillis(ip, 30, now));
        if (wait > 0) return (wait + 999) / 1000;
        // 有界内存；不通过淘汰现有记录来绕过限流。
        if ((account == null && accounts.size() >= MAX_KEYS)
                || (ip == null && sources.size() >= MAX_KEYS)) return 300;
        accounts.computeIfAbsent(key, k -> new Window(now)).count++;
        sources.computeIfAbsent(source, k -> new Window(now)).count++;
        return 0;
    }

    private long waitMillis(Window w, int limit, long now) {
        return w != null && w.count >= limit ? Math.max(0, w.expiresAt - now) : 0;
    }

    /** 成功认证后清除该来源+账号的失败记录；来源总次数仍保留。 */
    public synchronized void success(String source, String username) {
        accounts.remove(key(source, username));
    }
}
