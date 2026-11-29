package com.preemptive.dasho.gui.controls;

import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPopupMenu;
import javax.swing.JTree;

public class PopupMenuMouseListener
extends MouseAdapter {
    private final JPopupMenu popupMenu;

    public PopupMenuMouseListener(JPopupMenu param1) {
        this.popupMenu = param1;
    }

    @Override
    public final void mousePressed(MouseEvent param1) {
        this.mousePressed2(param1);
    }

    @Override
    public final void mouseReleased(MouseEvent param1) {
        this.mousePressed2(param1);
    }

    private final void mousePressed2(MouseEvent param1) {
        Component v2;
        if (param1.isPopupTrigger() && (v2 = param1.getComponent()).isEnabled()) {
            JComponent v3;
            int v4;
            if (v2 instanceof JList && (v4 = ((JList)(v3 = (JList)v2)).locationToIndex(param1.getPoint())) >= 0) {
                ((JList)v3).setSelectedIndex(v4);
                ((JList)v3).ensureIndexIsVisible(v4);
            }
            if (v2 instanceof JTree && (v4 = ((JTree)(v3 = (JTree)v2)).getRowForLocation(param1.getX(), param1.getY())) >= 0) {
                ((JTree)v3).setSelectionRow(v4);
            }
        } else {
            return;
        }
        this.showPopup(this.popupMenu, v2, param1.getX(), param1.getY());
    }

    public void showPopup(JPopupMenu param1, Component param2, int param3, int param4) {
        param1.show(param2, param3, param4);
    }
}
