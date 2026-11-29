package com.preemptive.dasho;

import com.preemptive.dasho.OptInPanel;
import com.preemptive.dasho.ProductInfo;
import com.preemptive.dasho.SwingSupport;
import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JDialog;
import javax.swing.JFrame;

public final class OptInDialog
extends JDialog {
    private final OptInPanel optInPanel;

    public OptInDialog(JFrame param1, ProductInfo param2, String param3) {
        super(param1);
        this.setModal(true);
        this.setTitle(param3);
        this.setMinimumSize(new Dimension(500, 300));
        this.setDefaultCloseOperation(2);
        this.optInPanel = new OptInPanel(param2);
        this.setContentPane(this.optInPanel);
        this.optInPanel.addPropertyChangeListener("OptInPanel.Action", new PropertyChangeListener(){

            @Override
            public void propertyChange(PropertyChangeEvent param1) {
                switch ((Integer)param1.getNewValue()) {
                    case 1: 
                    case 2: {
                        OptInDialog.this.dispose();
                        return;
                    }
                }
                throw new IllegalStateException();
            }
        });
    }

    @Override
    public void setVisible(boolean param1) {
        if (param1) {
            this.pack();
            this.pack();
            this.setSize(SwingSupport.clampHeight(this.getPreferredSize(), SwingSupport.ScreenFraction.MOST));
            this.setLocationRelativeTo(this.getOwner());
            this.optInPanel.applySelection();
        }
        super.setVisible(param1);
    }
}

