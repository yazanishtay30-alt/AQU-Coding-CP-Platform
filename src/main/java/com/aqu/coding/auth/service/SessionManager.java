package com.aqu.coding.auth.service;

import com.aqu.coding.auth.model.Session;
import com.aqu.coding.auth.model.UserAccount;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

public final class SessionManager {
    private final AtomicReference<Session> current = new AtomicReference<>();

    public Session begin(UserAccount user) {
        Session session = new Session(UUID.randomUUID(), user.universityId(), user.role(), Instant.now());
        current.set(session);
        return session;
    }
    public Session requireActive() {
        Session session = current.get();
        if (session == null) throw new AuthException("Your session has ended. Please sign in again.");
        return session;
    }
    public void clear() { current.set(null); }
    public boolean active() { return current.get() != null; }
    public boolean same(Session session) { return session != null && session.equals(current.get()); }
}
