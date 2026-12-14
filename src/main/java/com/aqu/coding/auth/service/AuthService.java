package com.aqu.coding.auth.service;

import com.aqu.coding.auth.config.AuthConfig;
import com.aqu.coding.auth.model.*;
import com.aqu.coding.auth.security.*;
import com.aqu.coding.auth.storage.AccountRepository;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Enforces authentication and RBAC independently of the Swing UI. */
public final class AuthService {
    private final AccountRepository accounts;
    private final SessionManager sessions = new SessionManager();

    public AuthService(AccountRepository accounts) { this.accounts = Objects.requireNonNull(accounts); }

    public synchronized UserAccount register(Role role, String idInput, String nameInput, char[] password,
                                char[] confirmation, char[] passcode, byte[] profilePng) {
        Objects.requireNonNull(role, "role");
        String id = ValidationService.universityId(idInput);
        String name = ValidationService.fullName(nameInput);
        ValidationService.password(password);
        ValidationService.passwordConfirmation(password, confirmation);
        PasscodePolicy.validate(role, passcode);
        validateImage(profilePng);
        if (accounts.find(id).isPresent()) throw new AuthException("This University ID is already registered. Try signing in.");
        byte[] salt = PasswordHasher.generateSalt();
        byte[] hash = PasswordHasher.hash(password, salt);
        UserAccount newAccount = new UserAccount(id, name, role, salt, hash, profilePng, Instant.now());
        try { accounts.create(newAccount); }
        finally { Arrays.fill(hash, (byte) 0); }
        return newAccount;
    }

    public synchronized Session signIn(String rawId, char[] password) {
        String id = ValidationService.universityId(rawId);
        if (password == null || password.length == 0) throw new AuthException("Enter your password.");
        UserAccount user = accounts.find(id).orElse(null);
        // A real hash computation also runs for unknown IDs to reduce account enumeration timing.
        boolean match = user == null ? PasswordHasher.verify(password, DUMMY_SALT, DUMMY_HASH) :
                PasswordHasher.verify(password, user.salt(), user.passwordHash());
        if (user == null || !match) throw new AuthException("Incorrect University ID or password.");
        return sessions.begin(user);
    }

    // Fixed harmless dummy hash to reduce timing differences for an unknown account.
    private static final byte[] DUMMY_SALT = new byte[16];
    private static final byte[] DUMMY_HASH = new byte[AuthConfig.HASH_BYTES];

    public synchronized UserAccount requireUser() {
        Session session = sessions.requireActive();
        UserAccount user = accounts.find(session.universityId())
                .orElseThrow(() -> new AuthException("Account is no longer available. Sign in again."));
        if (user.role() != session.role()) throw new AuthException("Account permissions changed. Please sign in again.");
        return user;
    }

    public synchronized void requireRole(Role role) {
        if (requireUser().role() != role) throw new AuthException("Access denied. This section requires " + role.displayName() + " permissions.");
    }

    /** Only display names for requested leaderboard participants, not account or credential data. */
    public synchronized Map<String, String> leaderboardNames(Set<String> ids) {
        requireUser();
        Map<String, String> names = new HashMap<>();
        for (String id : ids) accounts.find(id).ifPresent(a -> names.put(id, a.fullName()));
        return Map.copyOf(names);
    }

    public synchronized List<AccountSummary> administrationDirectory() {
        requireRole(Role.ADMINISTRATOR);
        return accounts.all().stream()
                .map(a -> new AccountSummary(a.universityId(), a.fullName(), a.role(), a.createdAt()))
                .sorted(Comparator.comparing(AccountSummary::universityId))
                .collect(Collectors.toUnmodifiableList());
    }

    public synchronized void changeAccountRole(String targetId,Role nextRole) {
        requireRole(Role.ADMINISTRATOR);
        Objects.requireNonNull(nextRole,"role");
        String actor=requireUser().universityId();
        String id=ValidationService.universityId(targetId);
        if(actor.equals(id))throw new AuthException("You cannot change your own administrator role.");
        UserAccount target=accounts.find(id).orElseThrow(()->new AuthException("Account not found."));
        if(target.role()==nextRole)return;
        if(target.role()==Role.ADMINISTRATOR && nextRole!=Role.ADMINISTRATOR &&
                accounts.all().stream().filter(a->a.role()==Role.ADMINISTRATOR).count()<=1)
            throw new AuthException("At least one administrator must remain.");
        accounts.changeRole(target.withRole(nextRole));
    }
    public synchronized void changePassword(char[] current, char[] next, char[] confirmation) {
        UserAccount user = requireUser();
        if (current == null || !PasswordHasher.verify(current, user.salt(), user.passwordHash()))
            throw new AuthException("Current password is incorrect.");
        ValidationService.password(next);
        ValidationService.passwordConfirmation(next, confirmation);
        byte[] salt = PasswordHasher.generateSalt();
        byte[] hash = PasswordHasher.hash(next, salt);
        try { accounts.update(user.withPassword(salt, hash)); }
        finally { Arrays.fill(hash, (byte) 0); }
    }

    public synchronized void changeProfilePicture(byte[] image) {
        UserAccount user = requireUser();
        validateImage(image);
        accounts.update(user.withImage(image));
    }

    private static void validateImage(byte[] image) {
        if (image == null) return;
        if (image.length == 0 || image.length > AuthConfig.MAX_PROFILE_BYTES)
            throw new AuthException("Profile image is too large. Choose a smaller photo.");
        try {
            var buffered = ImageIO.read(new ByteArrayInputStream(image));
            if (buffered == null || buffered.getWidth() > 2048 || buffered.getHeight() > 2048)
                throw new AuthException("Choose a valid JPEG or PNG profile image.");
        } catch (IOException ex) {
            throw new AuthException("Profile image could not be read.");
        }
    }

    public synchronized void signOut() { sessions.clear(); }
    public boolean hasSession() { return sessions.active(); }
    public Session activeSession() { return sessions.requireActive(); }
    public boolean isActive(Session session) { return sessions.same(session); }
}
