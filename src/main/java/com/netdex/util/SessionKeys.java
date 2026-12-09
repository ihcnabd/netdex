// src/main/java/com/netdex/util/SessionKeys.java
package com.netdex.util;

/**
 * Names of the values stored in the session. A constant instead of the text "currentUser" repeated in
 * LoginServlet, AuthFilter and the pages: a typo becomes a compile error instead of a silent bug.
 */
public final class SessionKeys {

    public static final String CURRENT_USER = "currentUser";

    private SessionKeys() {
    }
}
