package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.app.PlatformUtils;
import java.awt.Color;
import javax.swing.KeyStroke;
import javax.swing.UIManager;

public final class LookAndFeelHelper {
    public static Color getColor(String param0) {
        return LookAndFeelHelper.stripAlpha(UIManager.getColor(param0));
    }

    public static Color stripAlpha(Color param0) {
        if (param0 == null) {
            return null;
        }
        Color color = new Color(param0.getRed(), param0.getGreen(), param0.getBlue());
        return color;
    }

    public static void setAntialiasing(boolean param0) {
        if (System.getProperty("swing.aatext") == null) {
            System.setProperty("swing.aatext", Boolean.toString(param0));
        }
    }

    public static String getLookAndFeelProperty() {
        return System.getProperty("swing.defaultlaf");
    }

    public static void installSystemLookAndFeel() {
        if (LookAndFeelHelper.getLookAndFeelProperty() != null) return;
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            return;
        }
        catch (Exception v0) {
            throw new RuntimeException(v0);
        }
    }

    public static boolean isSystemLookAndFeel() {
        return UIManager.getLookAndFeel().getClass().getName().equals(UIManager.getSystemLookAndFeelClassName());
    }

    public static void installMacMenuBar() {
        if (PlatformUtils.getInstance().isMacOs()) {
            System.setProperty("apple.laf.useScreenMenuBar", "true");
        }
    }

    public static KeyStroke getAcceleratorKeyStroke() {
        return KeyStroke.getKeyStroke(PlatformUtils.getInstance().isMacOs() ? 156 : 112, 0);
    }
}
