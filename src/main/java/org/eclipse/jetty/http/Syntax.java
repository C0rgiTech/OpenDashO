package org.eclipse.jetty.http;

import java.util.Objects;

public final class Syntax {
    public static void requireValidToken(String param0, String param1) {
        block7: {
            char v4;
            int v3 = 0;
            int v2;
            block6: {
                Objects.requireNonNull(param1, "msg cannot be null");
                if (param0 == null) {
                    return;
                }
                v2 = param0.length();
                if (v2 == 0) {
                    return;
                }
                v3 = 0;
                if (!true) break block6;
                if (v3 >= v2) return;
                v4 = param0.charAt(v3);
                if (v4 <= '\u001f') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain control characters");
                if (v4 == '\u007f') break block7;
            }
            do {
                if (v4 == '(') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == ')') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == '<') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == '>') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == '@') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == ',') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == ';') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == ':') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == '\\') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == '\"') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == '/') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == '[') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == ']') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == '?') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == '=') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == '{') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == '}') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                if (v4 == ' ') {
                    throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain separator character: [" + v4 + "]");
                }
                if (v4 >= '\u0080') {
                    throw new IllegalArgumentException(param1 + ": RFC2616 tokens characters restricted to US-ASCII: 0x" + Integer.toHexString(v4));
                }
                ++v3;
                if (v3 >= v2) return;
                v4 = param0.charAt(v3);
                if (v4 <= '\u001f') throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain control characters");
            } while (v4 != '\u007f');
        }
        throw new IllegalArgumentException(param1 + ": RFC2616 tokens may not contain control characters");
    }

    public static void requireValidCookieValue(String param0) {
        char v3 = '\0';
        if (param0 == null) {
            return;
        }
        int v1 = param0.length();
        if (v1 == 0) {
            return;
        }
        int v2 = 0;
        boolean bl = true;
        do {
            block8: {
                block7: {
                    if (!bl || (bl = false)) break block7;
                    if (param0.charAt(0) != '\"') break block8;
                    if (v1 <= 1) throw new IllegalArgumentException("RFC6265 Cookie values must have balanced DQUOTES (if used)");
                    if (param0.charAt(v1 - 1) != '\"') {
                        throw new IllegalArgumentException("RFC6265 Cookie values must have balanced DQUOTES (if used)");
                    }
                    v2 = 1;
                    v1 += -1;
                    if (true) break block8;
                }
                if (v3 >= '\u0080') {
                    throw new IllegalArgumentException("RFC6265 Cookie values characters restricted to US-ASCII: 0x" + Integer.toHexString(v3));
                }
                ++v2;
            }
            if (v2 >= v1) return;
            v3 = param0.charAt(v2);
            if (v3 <= '\u001f') throw new IllegalArgumentException("RFC6265 Cookie values may not contain control characters");
            if (v3 == '\u007f') {
                throw new IllegalArgumentException("RFC6265 Cookie values may not contain control characters");
            }
            if (v3 == ' ') throw new IllegalArgumentException("RFC6265 Cookie values may not contain character: [" + v3 + "]");
            if (v3 == '\"') throw new IllegalArgumentException("RFC6265 Cookie values may not contain character: [" + v3 + "]");
            if (v3 == ';') throw new IllegalArgumentException("RFC6265 Cookie values may not contain character: [" + v3 + "]");
        } while (v3 != '\\');
        throw new IllegalArgumentException("RFC6265 Cookie values may not contain character: [" + v3 + "]");
    }
}

