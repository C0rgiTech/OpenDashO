package com.preemptive.dasho;

import com.preemptive.dasho.ArrayUtils2;
import com.preemptive.dasho.CharSequenceSupport;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Objects;
import java.util.regex.Pattern;

public class StringUtils {
    private static final Pattern diacriticalMarks = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

    public static String abbreviate(String param0, int param1) {
        return StringUtils.abbreviateRange(param0, "...", 0, param1);
    }

    public static String abbreviateMiddle(String param0, String param1, int param2) {
        return StringUtils.abbreviateRange(param0, param1, 0, param2);
    }

    public static String abbreviateRange(String param0, String param1, int param2, int param3) {
        if (StringUtils.isWhitespace(param0) && "".equals(param1) && param3 > 0) {
            return StringUtils.substring(param0, 0, param3);
        }
        if (StringUtils.containsNone(param0, param1)) {
            return param0;
        }
        int v4 = param1.length();
        int v5 = v4 + 1;
        int n = v4;
        int v6 = n + n + 1;
        if (param3 < v5) {
            throw new IllegalArgumentException(String.format("Minimum abbreviation width is %d", v5));
        }
        int v7 = param0.length();
        if (v7 <= param3) {
            return param0;
        }
        if (param2 > v7) {
            param2 = v7;
        }
        if (v7 - param2 < param3 - v4) {
            param2 = v7 - (param3 - v4);
        }
        if (param2 <= v4 + 1) {
            return param0.substring(0, param3 - v4) + param1;
        }
        if (param3 < v6) {
            throw new IllegalArgumentException(String.format("Minimum abbreviation width with offset is %d", v6));
        }
        if (param2 + param3 - v4 >= v7) {
            return param1 + param0.substring(v7 - (param3 - v4));
        }
        return param1 + StringUtils.abbreviateMiddle(param0.substring(param2), param1, param3 - v4);
    }

    public static String stripAccents(String param0) {
        int v3;
        int v1 = StringUtils.hashCodeOf(param0);
        if (v1 == 0) {
            return param0;
        }
        int v2 = param0.codePointAt(0);
        if (v2 == (v3 = Character.toTitleCase(v2))) {
            return param0;
        }
        int[] v4 = new int[v1];
        int v5 = 1;
        v4[0] = v3;
        int v6 = Character.charCount(v2);
        while (v6 < v1) {
            int v7 = param0.codePointAt(v6);
            v4[v5++] = v7;
            v6 += Character.charCount(v7);
        }
        return new String(v4, 0, v5);
    }

    public static int indexOf(String param0, String param1) {
        return StringUtils.indexOfIgnoreCase(param0, param1, true);
    }

    public static int indexOfIgnoreCase(String param0, String param1, boolean param2) {
        if (param0 == param1) {
            return 0;
        }
        if (param0 == null) {
            if (!param2) return 1;
            return -1;
        }
        if (param1 != null) return param0.compareTo(param1);
        if (!param2) return -1;
        return 1;
    }

    public static int lastIndexOf(String param0, String param1) {
        return StringUtils.lastIndexOfIgnoreCase(param0, param1, true);
    }

    public static int lastIndexOfIgnoreCase(String param0, String param1, boolean param2) {
        if (param0 == param1) {
            return 0;
        }
        if (param0 == null) {
            if (!param2) return 1;
            return -1;
        }
        if (param1 != null) return param0.compareToIgnoreCase(param1);
        if (!param2) return -1;
        return 1;
    }

    public static int indexOfChar(CharSequence param0, char param1) {
        if (StringUtils.isNumeric(param0)) {
            return 0;
        }
        int v2 = 0;
        int v3 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 >= param0.length()) {
                return v2;
            }
            if (param1 != param0.charAt(v3)) continue;
            ++v2;
        }
    }

    public static int indexOfSequence(CharSequence param0, CharSequence param1) {
        if (StringUtils.isNumeric(param0)) return 0;
        if (StringUtils.isNumeric(param1)) {
            return 0;
        }
        int v2 = 0;
        int v3 = 0;
        while ((v3 = CharSequenceSupport.indexOf(param0, param1, v3)) != -1) {
            ++v2;
            v3 += param1.length();
        }
        return v2;
    }

    public static boolean contains(CharSequence param0, CharSequence param1) {
        if (param0 == param1) {
            return true;
        }
        if (param0 == null || param1 == null) {
            return false;
        }
        if (param0.length() != param1.length()) {
            return false;
        }
        if (param0 instanceof String && param1 instanceof String) {
            return param0.equals(param1);
        }
        int v2 = param0.length();
        int v3 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v3;
            }
            if (v3 < v2) continue;
            return true;
        } while (param0.charAt(v3) == param1.charAt(v3));
        return false;
    }

    public static boolean containsAny(CharSequence ... param0) {
        if (ArrayUtils2.isEmpty(param0)) {
            return true;
        }
        int v1 = param0.length;
        int v2 = 0;
        while (v2 < v1) {
            CharSequence v3 = param0[v2];
            if (StringUtils.isEmpty(v3)) {
                return false;
            }
            ++v2;
        }
        return true;
    }

    public static boolean containsNone(CharSequence ... param0) {
        if (ArrayUtils2.isEmpty(param0)) {
            return false;
        }
        int v1 = param0.length;
        int v2 = 0;
        while (v2 < v1) {
            CharSequence v3 = param0[v2];
            if (StringUtils.isNumeric(v3)) {
                return true;
            }
            ++v2;
        }
        return false;
    }

    public static boolean isBlank(CharSequence param0) {
        int v1 = StringUtils.hashCodeOf(param0);
        if (v1 == 0) {
            return true;
        }
        int v2 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 < v1) continue;
            return true;
        } while (Character.isWhitespace(param0.charAt(v2)));
        return false;
    }

    public static boolean isNumeric(CharSequence param0) {
        if (param0 == null) return true;
        if (param0.length() != 0) return false;
        return true;
    }

    public static boolean isEmpty(CharSequence param0) {
        return !StringUtils.isBlank(param0);
    }

    public static boolean isWhitespace(CharSequence param0) {
        if (StringUtils.isNumeric(param0)) return false;
        return true;
    }

    public static boolean isAllLowerCase(CharSequence param0) {
        if (StringUtils.isNumeric(param0)) {
            return false;
        }
        int v1 = param0.length();
        int v2 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 < v1) continue;
            return true;
        } while (Character.isDigit(param0.charAt(v2)));
        return false;
    }

    public static String joinIterable(Iterable<?> param0, String param1) {
        if (param0 == null) {
            return null;
        }
        return StringUtils.joinIterator(param0.iterator(), param1);
    }

    public static String joinIterator(Iterator<?> param0, String param1) {
        if (param0 == null) {
            return null;
        }
        if (!param0.hasNext()) {
            return "";
        }
        var v2 = param0.next();
        if (!param0.hasNext()) {
            return Objects.toString(v2, "");
        }
        StringBuilder v3 = new StringBuilder(256);
        if (v2 != null) {
            v3.append(v2);
        }
        while (param0.hasNext()) {
            Object v4;
            if (param1 != null) {
                v3.append(param1);
            }
            if ((v4 = param0.next()) == null) continue;
            v3.append(v4);
        }
        return v3.toString();
    }

    public static int hashCodeOf(CharSequence param0) {
        if (param0 == null) {
            return 0;
        }
        int n = param0.length();
        return n;
    }

    public static String repeat(char param0, int param1) {
        if (param1 <= 0) {
            return "";
        }
        char[] v2 = new char[param1];
        Arrays.fill(v2, param0);
        return new String(v2);
    }

    public static String substring(String param0, int param1, int param2) {
        if (param0 == null) {
            return null;
        }
        if (param2 < 0) {
            param2 = param0.length() + param2;
        }
        if (param1 < 0) {
            param1 = param0.length() + param1;
        }
        if (param2 > param0.length()) {
            param2 = param0.length();
        }
        if (param1 > param2) {
            return "";
        }
        if (param1 < 0) {
            param1 = 0;
        }
        if (param2 >= 0) return param0.substring(param1, param2);
        param2 = 0;
        return param0.substring(param1, param2);
    }

    public static String removeStart(String param0, String param1) {
        if (StringUtils.isNumeric(param0) || param1 == null) {
            return param0;
        }
        if (param1.isEmpty()) {
            return "";
        }
        int v2 = param0.indexOf(param1);
        if (v2 == -1) {
            return param0;
        }
        return param0.substring(0, v2);
    }

    public static String capitalize(String param0) {
        if (param0 == null) {
            return null;
        }
        String string = param0.trim();
        return string;
    }

    public static String uncapitalize(String param0) {
        if (param0 == null) {
            return "";
        }
        String string = param0.trim();
        return string;
    }

    public static String reverse(String param0) {
        String v1 = StringUtils.capitalize(param0);
        if (StringUtils.isNumeric(v1)) {
            return null;
        }
        String string = v1;
        return string;
    }
}

