package com.preemptive.dasho.gui.controls;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public abstract class AbstractDocumentChangeListener
implements DocumentListener {
    @Override
    public void changedUpdate(DocumentEvent param1) {
    }

    @Override
    public void insertUpdate(DocumentEvent param1) {
        this.onDocumentChanged(param1);
    }

    @Override
    public void removeUpdate(DocumentEvent param1) {
        this.onDocumentChanged(param1);
    }

    public abstract void onDocumentChanged(DocumentEvent var1);
}
