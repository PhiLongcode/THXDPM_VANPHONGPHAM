package com.giadinh.gk_tkxdpm.domain.entity.user.valueobject;

import com.giadinh.gk_tkxdpm.domain.shared.Identifier;

public final class UserId extends Identifier {

    private UserId(final String value) {
        super(value);
    }

    public static UserId of(final String value) {
        return new UserId(value);
    }

    /**
     * Creates a user id for guest sessions using the session identifier directly.
     */
    public static UserId guest(final String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("sessionId is required for guest users");
        }
        return new UserId(sessionId);
    }
}

