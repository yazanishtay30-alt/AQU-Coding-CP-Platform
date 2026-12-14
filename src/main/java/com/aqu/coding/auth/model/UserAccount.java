package com.aqu.coding.auth.model;

import java.time.Instant;
import java.util.Objects;

public final class UserAccount {
    private final String universityId;
    private final String fullName;
    private final Role role;
    private final byte[] salt;
    private final byte[] passwordHash;
    private final byte[] profileImage;
    private final Instant createdAt;

    public UserAccount(String universityId, String fullName, Role role, byte[] salt,
                       byte[] passwordHash, byte[] profileImage, Instant createdAt) {
        this.universityId = Objects.requireNonNull(universityId);
        this.fullName = Objects.requireNonNull(fullName);
        this.role = Objects.requireNonNull(role);
        this.salt = Objects.requireNonNull(salt).clone();
        this.passwordHash = Objects.requireNonNull(passwordHash).clone();
        this.profileImage = profileImage == null ? null : profileImage.clone();
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public String universityId() { return universityId; }
    public String fullName() { return fullName; }
    public Role role() { return role; }
    public byte[] salt() { return salt.clone(); }
    public byte[] passwordHash() { return passwordHash.clone(); }
    public byte[] profileImage() { return profileImage == null ? null : profileImage.clone(); }
    public Instant createdAt() { return createdAt; }

    public UserAccount withRole(Role nextRole) {
        return new UserAccount(universityId, fullName, nextRole, salt, passwordHash, profileImage, createdAt);
    }
    public UserAccount withImage(byte[] image) {
        return new UserAccount(universityId, fullName, role, salt, passwordHash, image, createdAt);
    }

    public UserAccount withPassword(byte[] newSalt, byte[] newHash) {
        return new UserAccount(universityId, fullName, role, newSalt, newHash, profileImage, createdAt);
    }

    @Override public boolean equals(Object other) {
        return other instanceof UserAccount a && universityId.equals(a.universityId);
    }
    @Override public int hashCode() { return universityId.hashCode(); }
}
