package com.preemptive.dasho;

import com.preemptive.dasho.InsetIcon;
import java.awt.Component;
import java.awt.Graphics;
import javax.swing.GrayFilter;
import javax.swing.Icon;
import javax.swing.ImageIcon;

public class CompositeIcon
implements Icon {
    private final int iconWidth;
    private final int iconHeight;
    private final Icon primaryIcon;
    private final Icon overlayIcon;

    public CompositeIcon(Icon param1) {
        this(param1, 2, 2);
    }

    public CompositeIcon(InsetIcon param1) {
        this(param1.getIcon(), param1.getLeftInset(), param1.getTopInset());
    }

    public CompositeIcon(Icon param1, int param2, int param3) {
        if (param1 == null) {
            throw new IllegalArgumentException("icon cannot be null");
        }
        this.primaryIcon = param1;
        this.overlayIcon = new ImageIcon(GrayFilter.createDisabledImage(((ImageIcon)param1).getImage()));
        this.iconWidth = param2;
        this.iconHeight = param3;
    }

    @Override
    public int getIconHeight() {
        return this.primaryIcon.getIconWidth() + this.iconWidth;
    }

    @Override
    public int getIconWidth() {
        return this.primaryIcon.getIconHeight() + this.iconHeight;
    }

    @Override
    public void paintIcon(Component param1, Graphics param2, int param3, int param4) {
        this.overlayIcon.paintIcon(param1, param2, param3 + this.iconWidth, param4 + this.iconHeight);
        this.primaryIcon.paintIcon(param1, param2, param3, param4);
    }
}

