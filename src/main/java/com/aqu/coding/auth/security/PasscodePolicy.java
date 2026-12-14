package com.aqu.coding.auth.security;

import com.aqu.coding.auth.model.Role;
import com.aqu.coding.auth.config.AuthConfig;
import com.aqu.coding.auth.service.AuthException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Role selection is authoritative: a passcode never silently upgrades a user's role. */
public final class PasscodePolicy {
    private PasscodePolicy() { }

    public static void validate(Role role, char[] passcode) {
        boolean entered = passcode != null && passcode.length > 0;
        if (role == Role.USER) {
            if (entered) throw new AuthException("Student / User accounts don't need a passcode. Leave it blank.");
            return;
        }
        if (!entered) throw new AuthException("A valid role passcode is required to create a " + role.displayName() + " account.");
        String expected = role == Role.COACH ? AuthConfig.COACH_PASSCODE : AuthConfig.ADMIN_PASSCODE;
        byte[] supplied = new String(passcode).getBytes(StandardCharsets.UTF_8);
        byte[] accepted = expected.getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(supplied, accepted)) {
            throw new AuthException("Incorrect role passcode. Please check it and try again.");
        }
    }
}
