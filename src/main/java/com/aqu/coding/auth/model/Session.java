package com.aqu.coding.auth.model;

import java.time.Instant;
import java.util.UUID;

public record Session(UUID token, String universityId, Role role, Instant signedInAt) { }
