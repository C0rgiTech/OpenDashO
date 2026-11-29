package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Color;
import java.awt.Component;
import java.awt.Frame;
import java.awt.GridBagLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.MatteBorder;

public abstract class PaddingPanel
extends JPanel {
    public final int padding;
    public JPanel contentPanel = new JPanel();

    public PaddingPanel() {
        super(new GridBagLayout());
        Frame[] v1 = Frame.getFrames();
        this.padding = v1.length > 0 && v1[0].getFont() != null ? UiMetrics.getLineHeightOf(v1[0]) : 8;
    }

    public static JComponent applyOpaqueBorder(JComponent param0) {
        param0.setOpaque(false);
        return param0;
    }

    public JPanel createPanel() {
        this.contentPanel.setOpaque(false);
        JPanel v1 = new JPanel(new GridBagLayout());
        v1.setBorder(new MatteBorder(1, 0, 0, 0, Color.BLACK));
        v1.setOpaque(false);
        v1.add((Component)this.contentPanel, new GridBagConstraintsBuilder(0, 0).anchorSouth().expandX().insetsAll(this.padding));
        return v1;
    }
}
