package com.preemptive.dasho.gui.controls;

import com.preemptive.dasho.gui.panels.HelpContentView;
import com.preemptive.dasho.gui.panels.TextInputDialog;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeListener;
import javax.swing.AbstractAction;

public abstract class AbstractHelpAction
extends AbstractAction {
    private HelpContentView view;
    private PropertyChangeListener listener;

    public AbstractHelpAction(HelpContentView param1, PropertyChangeListener param2) {
        this.view = param1;
        this.listener = param2;
    }

    @Override
    public void actionPerformed(ActionEvent param1) {
        if (this.access$getRowCount() >= 0) {
            AbstractPropertyModel v2 = this.access$createEditor();
            v2.addPropertyChangeListener(this.listener);
            new TextInputDialog(this.view.getMainWindow(), v2).setVisible(true);
            v2.removePropertyChangeListener(this.listener);
            this.view.updateActions();
            this.access$updateButtons();
        }
    }

    @Override
    public void setEnabled(boolean param1) {
        super.setEnabled(param1 & this.access$getRowCount() >= 0);
    }

    public abstract AbstractPropertyModel access$createEditor();

    public abstract int access$getRowCount();

    public abstract void access$updateButtons();
}
