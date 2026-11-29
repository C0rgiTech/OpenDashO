package com.preemptive.dasho;

import com.preemptive.dasho.IconLoader;
import java.awt.Image;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.ImageIcon;

public class ApplicationIcons {
    private static final List<String> ICON_RESOURCES = Arrays.asList("dashoicon-16.png", "dashoicon-32.png", "dashoicon-128.png", "dashoicon-256.png");

    public static List<Image> loadIcons() {
        ArrayList<Image> v0 = new ArrayList<Image>();
        for (String v2 : ICON_RESOURCES) {
            ImageIcon v3 = IconLoader.loadIcon(v2);
            if (v3 == null) continue;
            v0.add(v3.getImage());
        }
        return v0;
    }
}

