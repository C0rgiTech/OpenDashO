package com.preemptive.dasho.gui.controls;

import java.io.IOException;

import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.FontMetrics;
import java.io.InputStream;

public class UiMetrics {
    private static Font DEFAULT_FONT = null;

    private UiMetrics() {
    }

    public static FontMetrics getFontMetrics(Component param0) {
        if (param0 == null) {
            throw new IllegalStateException("component cannot be null");
        }
        Font v1 = param0.getFont();
        if (v1 != null) {
            return param0.getFontMetrics(v1);
        }
        Container v2 = param0.getParent();
        if (v2 != null) {
            return UiMetrics.getFontMetrics(v2);
        }
        throw new IllegalStateException("Can't get font for component " + param0.getClass().getName() + "[name=\"" + param0.getName() + "\"]");
    }

    public static int getLineHeight(FontMetrics param0) {
        int n;
        int v1 = param0.charWidth('\u2003');
        int v2 = param0.charWidth('\u2014');
        if (v1 > 0) {
            if (v2 <= 0) {
                n = v1;
                return n;
            }
        } else {
            int n2;
            if (v2 <= 0) {
                n2 = param0.getHeight();
                return n2;
            }
            n2 = v2;
            return n2;
        }
        n = Math.max((v1 + v2) / 2, 1);
        return n;
    }

    public static int getLineHeightOf(Component param0) {
        return UiMetrics.getLineHeight(UiMetrics.getFontMetrics(param0));
    }

    public static int getCharWidth(Component param0) {
        return Math.max(UiMetrics.getLineHeightOf(param0) / 2, 1);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static synchronized Font getFont() {
        if (DEFAULT_FONT != null) return DEFAULT_FONT;
        InputStream v0 = new UiMetrics().getClass().getResourceAsStream("/com/preemptive/resources/fontawesome-webfont.ttf");
        try {
            DEFAULT_FONT = Font.createFont(0, v0);
            DEFAULT_FONT = DEFAULT_FONT.deriveFont(0, 18.0f);
        }
        catch (Exception exception) {
            return DEFAULT_FONT;
        }
        if (v0 != null) {
            try {
                v0.close();
            }
            catch (IOException v1) {
                return DEFAULT_FONT;
            }
        }
        return DEFAULT_FONT;
    }
}
