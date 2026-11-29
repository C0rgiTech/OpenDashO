package com.preemptive.dasho.gui.panels;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

public class ImagePreviewPanel
extends JPanel {
    private final BufferedImage image;
    private final Dimension preferredSize;
    private final double scaleFactor;

    public ImagePreviewPanel(BufferedImage param1, double param2) {
        this.setLayout(null);
        this.image = param1;
        this.scaleFactor = param2;
        this.preferredSize = param1 != null ? new Dimension((int)Math.round((double)param1.getWidth() * param2), (int)Math.round((double)param1.getHeight() * param2)) : new Dimension(0, 0);
    }

    @Override
    public void paintComponent(Graphics param1) {
        super.paintComponent(param1);
        if (this.image != null) {
            Graphics2D v2 = (Graphics2D)param1.create(0, 0, this.preferredSize.width, this.preferredSize.height);
            v2.scale(this.scaleFactor, this.scaleFactor);
            v2.drawImage((Image)this.image, 0, 0, this);
            v2.dispose();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return this.preferredSize;
    }

    @Override
    public Dimension getMaximumSize() {
        return this.preferredSize;
    }

    @Override
    public Dimension getMinimumSize() {
        return this.preferredSize;
    }
}
