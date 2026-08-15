package com.ecocycle.util;

import com.ecocycle.model.User;

/**
 * Holds the currently logged-in user for the lifetime of the app window.
 * A simple singleton is enough since only one user is logged in at a time
 * in this desktop application.
 */
public final class Session {

    private static User currentUser;

    private Session() {
    }

    public static void login(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }

    public static User getCurrentUser() {
        return currentUser;
    }
}
