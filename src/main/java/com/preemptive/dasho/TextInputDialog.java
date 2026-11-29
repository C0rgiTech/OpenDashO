package com.preemptive.dasho;

import com.preemptive.dasho.AbstractPropertyModel;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.MainWindow;
import com.preemptive.dasho.OkCancelDialog;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.UiMetrics;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JTextField;
import javax.swing.border.MatteBorder;

public final class TextInputDialog
extends OkCancelDialog {
    private final Action okAction = new AbstractAction(ResourceBundleHelper.getVersion()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            TextInputDialog.this.setVisible(false);
            TextInputDialog.this.dispose();
        }
    };
    private final AbstractPropertyModel editItem;
    private JTextField textField;

    public TextInputDialog(MainWindow param1, AbstractPropertyModel param2) {
        super(param1, ResourceBundleHelper.getString(param2.getEditorName() + ".title"), true);
        this.editItem = param2;
        this.textField = param2.getValueEditor();
        ResourceBundleHelper.localizeAction(param2.getEditorName() + ".OKAction", this.okAction);
        this.setDefaultCloseOperation(2);
        this.addWindowListener(new WindowAdapter(){

            @Override
            public void windowOpened(WindowEvent param1) {
                if (TextInputDialog.this.textField != null) {
                    TextInputDialog.this.textField.requestFocusInWindow();
                    TextInputDialog.this.textField.selectAll();
                }
            }
        });
    }

    @Override
    public Action getOkAction() {
        return this.okAction;
    }

    @Override
    public void setVisible(boolean param1) {
        if (param1) {
            this.create();
            this.setLocationRelativeTo(this.getParent());
            this.pack();
            if (this.textField != null) {
                this.setFocusable(true);
            }
        }
        super.setVisible(param1);
    }

    @Override
    public void initializeContent(BuilderPanel param1) {
        this.editItem.setPropertyModel(param1);
        param1.setBorder(new MatteBorder(0, 0, 1, 0, Color.black));
    }

    @Override
    public void addRow(JComponent param1, JComponent param2) {
        super.addRow(param1, param2);
        param1.setOpaque(false);
        param2.setOpaque(false);
    }

    @Override
    public void addCenterComponent(JComponent param1) {
        this.okButton.setAction(this.okAction);
        this.okButton.setOpaque(false);
        param1.add(this.okButton);
        param1.getRootPane().setDefaultButton(this.okButton);
    }

    @Override
    public int getCloseOperation() {
        return UiMetrics.getLineHeightOf(this);
    }
}

