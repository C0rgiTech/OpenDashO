package com.preemptive.dasho;

import com.preemptive.dasho.StringUtils;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class HtmlTextUtils {
    public static final String LINE_SEPARATOR = System.lineSeparator();
    private static final Pattern LINK_PATTERN = Pattern.compile("(.*)<a\\s*href=[\"'](.*)[\"']>(.*)</a>(.*)", 2);
    private static final Pattern NBSP_PATTERN = Pattern.compile("\\s?(&nbsp;[\\s]?)+[\\s]?", 2);
    private static final Pattern PROTOCOL_RELATIVE_PATTERN = Pattern.compile("(?<!(?:https?|ftp|file):)//.*");

    public static String nullToEmpty(String param0) {
        return param0 == null ? "" : param0;
    }

    public static String emptyToNull(String param0) {
        if (StringUtils.isNumeric(param0)) {
            return null;
        }
        String string = param0;
        return string;
    }

    public static String stripProtocolPrefix(String param0) {
        String string;
        if (param0 == null) {
            return null;
        }
        Matcher v1 = PROTOCOL_RELATIVE_PATTERN.matcher(param0);
        if (v1.find()) {
            string = param0.substring(0, v1.start());
            return string;
        }
        string = param0;
        return string;
    }

    public static String leadingWhitespace(String param0) {
        if (param0 == null) {
            return "";
        }
        String v1 = param0.trim();
        if (v1.equals("")) {
            return param0;
        }
        int v2 = param0.indexOf(v1);
        if (v2 <= 0) return "";
        String string = param0.substring(0, v2);
        return string;
    }

    public static String linkToPlainText(String param0) {
        if (param0 == null) {
            return null;
        }
        Matcher v1 = LINK_PATTERN.matcher(param0);
        if (!v1.matches()) {
            return param0;
        }
        return v1.group(1) + v1.group(3) + " (" + v1.group(2) + ')' + v1.group(4);
    }

    public static String collapseSpaces(String param0) {
        if (param0 == null) {
            return null;
        }
        Matcher v1 = NBSP_PATTERN.matcher(param0);
        if (v1.find()) {
            return v1.replaceAll(" ");
        }
        return param0;
    }

    public static boolean hasNonLatinCharacter(String param0) {
        for (char v4 : param0.toCharArray()) {
            if (v4 <= '\u00ff') continue;
            return true;
        }
        return false;
    }
}

