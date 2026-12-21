package com.place2book.internal.controller.Auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

/**
 * Reads the name of the user who is logged in with SSO
 * Controllers get the user with {@code @AuthenticationPrincipal OidcUser user}
 */
public final class CurrentUser {

    static final int MAX_NAME_LENGTH = 100;

    private CurrentUser() {
    }

    /**
     * Returns the name shown in the system, e.g. on notes: the display name from SSO,
     * otherwise the login (e-mail)
     *
     * @throws ResponseStatusException 401 if nobody is logged in
     */
    public static String name(OidcUser user) {
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "You must be logged in");
        }
        String name = firstWithText(user.getFullName(), user.getPreferredUsername(), user.getName());
        return name.length() > MAX_NAME_LENGTH ? name.substring(0, MAX_NAME_LENGTH) : name;
    }

    /**
     * Returns the first value that isn't blank
     */
    private static String firstWithText(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "The logged in user has no name");
    }
}
