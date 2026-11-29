package com.preemptive.dasho.gui.controls;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;
import javax.swing.Icon;

public class InsetIcon
implements Icon {
    private final Icon icon;
    private final Insets insets;

    public InsetIcon(Icon param1, int param2) {
        this(param1, new Insets(param2, param2, param2, param2));
    }

    public InsetIcon(Icon param1, Insets param2) {
        if (param1 == null) {
            throw new IllegalArgumentException("icon cannot be null");
        }
        if (param2 == null) {
            throw new IllegalArgumentException("insets cannot be null");
        }
        this.icon = param1;
        this.insets = param2;
    }

    @Override
    public int getIconHeight() {
        return this.icon.getIconHeight() + this.insets.top + this.insets.bottom;
    }

    @Override
    public int getIconWidth() {
        return this.icon.getIconWidth() + this.insets.left + this.insets.right;
    }

    @Override
    public void paintIcon(Component param1, Graphics param2, int param3, int param4) {
        this.icon.paintIcon(param1, param2, param3 + this.insets.left, param4 + this.insets.top);
    }

    public int getLeftInset() {
        return this.insets.left;
    }

    public int getTopInset() {
        return this.insets.top;
    }

    public Icon getIcon() {
        return this.icon;
    }
}
