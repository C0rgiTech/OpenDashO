package com.preemptive.dasho.gui.controls;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public abstract class DoubleClickMouseListener
implements MouseListener {
    @Override
    public void mouseClicked(MouseEvent param1) {
    }

    @Override
    public void mousePressed(MouseEvent param1) {
    }

    @Override
    public void mouseReleased(MouseEvent param1) {
    }

    @Override
    public void mouseEntered(MouseEvent param1) {
    }

    @Override
    public void mouseExited(MouseEvent param1) {
    }

    public boolean isDoubleClick(MouseEvent param1) {
        return param1 != null && param1.getClickCount() > 1;
    }
}
