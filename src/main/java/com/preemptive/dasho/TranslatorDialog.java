package com.preemptive.dasho;

import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.StackTraceTranslatorPanel;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.io.File;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JDialog;
import javax.swing.KeyStroke;

public class TranslatorDialog
extends JDialog {
    private final StackTraceTranslatorPanel translatorPanel;
    private final Action closeAction = new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            TranslatorDialog.this.setVisible(false);
            TranslatorDialog.this.dispose();
        }
    };

    public TranslatorDialog(Frame param1) {
        super(param1, ResourceBundleHelper.getString("Translator.title"), false);
        this.setDefaultCloseOperation(2);
        this.translatorPanel = new StackTraceTranslatorPanel(false);
        this.setContentPane(this.translatorPanel);
        KeyStroke v2 = KeyStroke.getKeyStroke(27, 0, false);
        this.getRootPane().getInputMap(2).put(v2, "ESC");
        this.getRootPane().getActionMap().put("ESC", this.closeAction);
        this.pack();
    }

    @Override
    public void setVisible(boolean param1) {
        if (param1) {
            this.translatorPanel.initComponents();
            this.pack();
            this.setLocationRelativeTo(null);
        }
        super.setVisible(param1);
    }

    public void translateFile(File param1) {
        this.setVisible(true);
        if (param1 != null) {
            this.translatorPanel.loadMappingFile(param1);
        }
    }
}

