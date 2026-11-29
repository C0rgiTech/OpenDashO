package com.preemptive.dasho;

import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.GridBagConstraintsBuilder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Frame;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

public abstract class OkCancelDialog
extends JDialog {
    public final BuilderPanel layout = new BuilderPanel();
    public final JPanel centerPanel = new JPanel();
    public final JButton okButton = new JButton();
    public final JButton cancelButton = new JButton();
    public final JButton helpButton = new JButton();
    public final JPanel buttonPanel = new JPanel();
    private boolean result = false;

    public OkCancelDialog() {
    }

    public OkCancelDialog(Frame param1, String param2, boolean param3) {
        super(param1, param2, param3);
    }

    public final OkCancelDialog create() {
        if (!this.result) {
            Container v1 = this.getContentPane();
            v1.setLayout(new BorderLayout());
            v1.add((Component)this.layout, "Center");
            this.initializeContent(this.layout);
            this.addRow(this.buttonPanel, this.centerPanel);
            this.setDefaultAction(this.getOkAction());
            this.result = true;
        }
        this.pack();
        return this;
    }

    public void addRow(JComponent param1, JComponent param2) {
        int v3 = this.getCloseOperation();
        GridLayout v4 = new GridLayout();
        v4.setRows(1);
        v4.setHgap(v3);
        v4.setVgap(v3);
        param2.setLayout(v4);
        param1.setLayout(new GridBagLayout());
        param1.add((Component)param2, new GridBagConstraintsBuilder(0, 0).anchorWest().expandBoth().insetsAll(v3));
        this.getContentPane().add((Component)param1, "South");
        this.addCenterComponent(param2);
    }

    public abstract Action getOkAction();

    public void setDefaultAction(Action param1) {
        KeyStroke v2 = KeyStroke.getKeyStroke(27, 0, false);
        this.getRootPane().getInputMap(2).put(v2, "ESC");
        this.getRootPane().getActionMap().put("ESC", param1);
    }

    public int getCloseOperation() {
        return this.layout.toPixelSize(1.0);
    }

    public void initializeContent(BuilderPanel param1) {
    }

    public void addCenterComponent(JComponent param1) {
        this.okButton.setText("OK");
        this.cancelButton.setText("Cancel");
        param1.add(this.okButton);
        param1.add(this.cancelButton);
    }
}

