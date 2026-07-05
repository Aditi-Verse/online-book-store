package com.bookstore.util;

import com.bookstore.entity.User;
import com.bookstore.enums.Role;
import com.bookstore.exception.UnauthorizedException;
import org.springframework.stereotype.Component;

/**
 * Custom authentication utility to check roles using headers X-User-Id and X-User-Role.
 * Emulates role-based access control (RBAC) without JWT/Spring Security.
 */
@Component
public class AuthUtil {

    public static final String USER_ID_HEADER = "X-User-Id";
    public static final String USER_ROLE_HEADER = "X-User-Role";

    /**
     * Validates if user has ADMIN role.
     */
    public void validateAdmin(String roleHeader) {
        if (roleHeader == null || !Role.ADMIN.name().equalsIgnoreCase(roleHeader.trim())) {
            throw new UnauthorizedException("Access Denied: Admin role required.");
        }
    }

    /**
     * Validates if user has CUSTOMER role.
     */
    public void validateCustomer(String roleHeader) {
        if (roleHeader == null || !Role.CUSTOMER.name().equalsIgnoreCase(roleHeader.trim())) {
            throw new UnauthorizedException("Access Denied: Customer role required.");
        }
    }

    /**
     * Validates user is logged in (has a valid role).
     */
    public void validateLoggedIn(String roleHeader) {
        if (roleHeader == null || 
            (!Role.ADMIN.name().equalsIgnoreCase(roleHeader.trim()) && 
             !Role.CUSTOMER.name().equalsIgnoreCase(roleHeader.trim()))) {
            throw new UnauthorizedException("Access Denied: User must be logged in.");
        }
    }

    /**
     * Validates if the operation is requested by the owner of the resource OR an admin.
     */
    public void validateOwnerOrAdmin(Long resourceUserId, String userIdHeader, String roleHeader) {
        validateLoggedIn(roleHeader);
        if (Role.ADMIN.name().equalsIgnoreCase(roleHeader.trim())) {
            return;
        }
        if (userIdHeader == null || !userIdHeader.trim().equals(String.valueOf(resourceUserId))) {
            throw new UnauthorizedException("Access Denied: You are not authorized to access this resource.");
        }
    }

    /**
     * Extracts and validates user ID from header.
     */
    public Long getRequiredUserId(String userIdHeader) {
        if (userIdHeader == null || userIdHeader.trim().isEmpty()) {
            throw new UnauthorizedException("Access Denied: X-User-Id header is missing.");
        }
        try {
            return Long.parseLong(userIdHeader.trim());
        } catch (NumberFormatException e) {
            throw new UnauthorizedException("Access Denied: Invalid X-User-Id header format.");
        }
    }
}
