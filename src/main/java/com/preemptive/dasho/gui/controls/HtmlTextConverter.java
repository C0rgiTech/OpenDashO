package com.preemptive.dasho.gui.controls;

import java.awt.Color;
import java.util.regex.Pattern;

public final class HtmlTextConverter {
    private static final Pattern tagPattern = Pattern.compile("<");
    private static final Pattern newlinePattern = Pattern.compile(">");
    private static final Pattern colorPattern = Pattern.compile("&");

    public static String escapeText(String param0) {
        param0 = colorPattern.matcher(param0).replaceAll("&amp;");
        param0 = tagPattern.matcher(param0).replaceAll("&lt;");
        return newlinePattern.matcher(param0).replaceAll("&gt;");
    }

    public static String colorizeText(String param0, Color param1) {
        return "<font color=\"#" + HtmlTextConverter.toColorMarkup(param1) + "\">" + param0 + "</font>";
    }

    public static String toColorMarkup(Color param0) {
        return Integer.toHexString(param0.getRGB() & 0xFFFFFF);
    }
}
