package com.preemptive.dasho.gui.controls;

import java.awt.Dimension;
import java.awt.Point;
import javax.swing.JComponent;
import javax.swing.JPopupMenu;

public class ContextPopupMenu
extends JPopupMenu {
    private final JComponent targetComponent;
    private final int preferredWidth;

    public ContextPopupMenu(JComponent param1) {
        this(param1, 3);
    }

    public ContextPopupMenu(JComponent param1, int param2) {
        if (param1 == null) {
            throw new IllegalArgumentException("target");
        }
        if (param2 >= 0 && param2 <= 4) {
            this.targetComponent = param1;
            this.preferredWidth = param2;
            return;
        }
        throw new IllegalArgumentException("invalid position: " + param2);
    }

    public void showAboveComponent() {
        Point v1 = this.targetComponent.getLocation();
        Dimension v2 = this.targetComponent.getSize();
        Dimension v3 = this.getPreferredSize();
        switch (this.preferredWidth) {
            case 2: {
                this.show(this.targetComponent.getParent(), v1.x + v2.width, v1.y);
                return;
            }
            case 4: {
                this.show(this.targetComponent.getParent(), v1.x - v3.width, v1.y);
                return;
            }
            case 3: {
                this.show(this.targetComponent.getParent(), v1.x, v1.y + v2.height);
                return;
            }
            case 1: {
                this.show(this.targetComponent.getParent(), v1.x, v1.y - v3.height);
                return;
            }
            case 0: {
                this.show(this.targetComponent.getParent(), v1.x, v1.y);
                return;
            }
        }
        throw new IllegalArgumentException("invalid position: " + this.preferredWidth);
    }
}
