package com.preemptive.dasho.gui.controls;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.geom.Rectangle2D;
import javax.swing.Icon;

public class CompoundIcon
implements Icon {
    private final Icon firstIcon;
    private final Icon secondIcon;
    private final int gap;
    private final int padding;

    public CompoundIcon(Icon param1, Icon param2) {
        this(param1, param2, 0, 0);
    }

    public CompoundIcon(Icon param1, Icon param2, int param3, int param4) {
        if (param1 == null || param2 == null) {
            throw new IllegalArgumentException();
        }
        this.firstIcon = param1;
        this.secondIcon = param2;
        this.gap = param3;
        this.padding = param4;
    }

    public static CompoundIcon createHorizontal(Icon param0, Icon param1) {
        return new CompoundIcon(param0, param1, param0.getIconWidth() - param1.getIconWidth(), 0);
    }

    public static CompoundIcon createVertical(Icon param0, Icon param1) {
        return new CompoundIcon(param0, param1, param0.getIconWidth() - param1.getIconWidth(), param0.getIconHeight() - param1.getIconHeight());
    }

    public static CompoundIcon createStacked(Icon param0, Icon param1) {
        return new CompoundIcon(param0, param1, 0, param0.getIconHeight() - param1.getIconHeight());
    }

    @Override
    public int getIconHeight() {
        return this.firstIcon.getIconHeight();
    }

    @Override
    public int getIconWidth() {
        return this.firstIcon.getIconWidth();
    }

    @Override
    public void paintIcon(Component param1, Graphics param2, int param3, int param4) {
        Rectangle v5 = param2.getClipBounds();
        Rectangle v6 = new Rectangle(param3, param4, this.firstIcon.getIconWidth(), this.firstIcon.getIconHeight());
        Rectangle2D.intersect(v5, v6, v6);
        if (v6.width > 0 && v6.height > 0) {
            param2.setClip(v6);
            this.firstIcon.paintIcon(param1, param2, param3, param4);
            this.secondIcon.paintIcon(param1, param2, param3 + this.gap, param4 + this.padding);
            param2.setClip(v5);
        }
    }
}
