package com.aqu.coding.auth.model;

import java.time.Instant;

public record AccountSummary(String universityId, String fullName, Role role, Instant joinedAt) { }
