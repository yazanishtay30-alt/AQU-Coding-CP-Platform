package com.aqu.coding.auth.config;

import java.nio.file.Path;

/** Single point of configuration. The two fallbacks are prototype-only credentials. */
public final class AuthConfig {
    private AuthConfig() { }

    // Override these prototype values with environment variables before a shared deployment.
    public static final String ADMIN_PASSCODE = System.getenv().getOrDefault("AQU_ADMIN_PASSCODE", "0000");
    public static final String COACH_PASSCODE = System.getenv().getOrDefault("AQU_COACH_PASSCODE", "676767");
    public static final int PASSWORD_ITERATIONS = 210_000;
    public static final int HASH_BYTES = 32;
    public static final int MAX_PROFILE_BYTES = 1_000_000;
    public static final Path LEARNING_DATABASE_PATH = Path.of(System.getProperty("user.home"), ".aqu-coding-auth", "learning.bin");
    public static final Path DRAFT_DIRECTORY = Path.of(System.getProperty("user.home"), ".aqu-coding-auth", "drafts");
    public static final Path CP_PROGRESS_DIRECTORY = Path.of(System.getProperty("user.home"), ".aqu-coding-auth", "cp-progress");
    public static final Path DATABASE_PATH = Path.of(System.getProperty("user.home"), ".aqu-coding-auth", "accounts.bin");
}
