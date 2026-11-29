package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.gui.panels.OptionsPanel;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import javax.swing.JFrame;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;

public class OptionsToolBarMouseListener
implements MouseListener,
MouseMotionListener {
    private final JFrame ownerFrame;
    private final OptionsPanel optionsPanel;
    private final JToolBar toolBar;

    public OptionsToolBarMouseListener(JFrame param1, OptionsPanel param2, JToolBar param3) {
        this.ownerFrame = param1;
        this.optionsPanel = param2;
        this.toolBar = param3;
    }

    @Override
    public void mouseClicked(MouseEvent param1) {
        this.handleMouseEvent(param1);
    }

    @Override
    public void mouseEntered(MouseEvent param1) {
        this.handleMouseEvent(param1);
    }

    @Override
    public void mouseExited(MouseEvent param1) {
        this.handleMouseEvent(param1);
    }

    @Override
    public void mousePressed(MouseEvent param1) {
        this.handleMouseEvent(param1);
    }

    @Override
    public void mouseReleased(MouseEvent param1) {
        this.handleMouseEvent(param1);
    }

    @Override
    public void mouseDragged(MouseEvent param1) {
        this.handleMouseEvent(param1);
    }

    @Override
    public void mouseMoved(MouseEvent param1) {
        this.handleMouseEvent(param1);
    }

    private final void handleMouseEvent(MouseEvent param1) {
        Component v2 = this.ownerFrame.getGlassPane();
        Point v3 = param1.getPoint();
        Point v4 = SwingUtilities.convertPoint(v2, v3, this.optionsPanel);
        Component v5 = null;
        if (v4.x >= 0 && v4.y >= 0) {
            v5 = this.optionsPanel.getComponentAtPoint(v4);
        } else {
            v4 = SwingUtilities.convertPoint(v2, v3, this.toolBar);
            if (!(v4.x < 0 || v4.y < 0 || (v5 = SwingUtilities.getDeepestComponentAt(this.ownerFrame.getContentPane(), v4.x, v4.y)) != null && SwingUtilities.isDescendingFrom(v5, this.toolBar))) {
                v5 = null;
            }
        }
        if (v5 != null) {
            v2.setCursor(Cursor.getDefaultCursor());
            Point v6 = SwingUtilities.convertPoint(v2, v3, v5);
            v5.dispatchEvent(new MouseEvent(v5, param1.getID(), param1.getWhen(), param1.getModifiers(), v6.x, v6.y, param1.getClickCount(), param1.isPopupTrigger()));
        } else {
            v2.setCursor(Cursor.getPredefinedCursor(3));
        }
    }
}
