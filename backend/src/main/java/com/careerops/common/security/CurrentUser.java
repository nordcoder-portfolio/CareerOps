package com.careerops.common.security;

import com.careerops.user.UserRole;
import java.util.UUID;

public record CurrentUser(
        UUID id,
        String email,
        UserRole role
) {
}
