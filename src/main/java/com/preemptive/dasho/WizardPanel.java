package com.preemptive.dasho;

import com.preemptive.dasho.ApplicationIcons;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.WizardContainer;
import com.preemptive.dasho.WizardState;
import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Container;
import java.awt.Image;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.util.List;
import javax.swing.JOptionPane;

public interface WizardPanel
extends ActionListener {
    @NonNull
    public WizardContainer getWizardContainer();

    @NonNull
    public Window getDialogWindow();

    default public void setStatusText(String param1) {
        WizardContainer v2 = this.getWizardContainer();
        this.setTitle(param1 + " Activation");
        this.setContentPane(v2);
        List<Image> v3 = ApplicationIcons.loadIcons();
        if (!v3.isEmpty()) {
            this.setIconImages(v3);
        }
        v2.layoutComponents();
    }

    default public void activate() {
        this.setDefaultCloseOperation(0);
        this.reset();
        this.pack();
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    default public boolean isComplete() {
        return this.getWizardContainer().isActivated();
    }

    default public void deactivate() {
        WizardContainer v1 = this.getWizardContainer();
        if (this.getWizardContainer().getState() != WizardState.FINISHED && JOptionPane.showConfirmDialog(this.getDialogWindow(), "The activation process is not complete.\nAre you sure you want to exit activation?", "Confirm Exit", 0, 2) != 0) {
            return;
        }
        v1.openBrowser();
        this.dispose();
    }

    default public void reset() {
        this.addWindowListener(new WindowAdapter(){

            @Override
            public void windowClosing(WindowEvent param1) {
                WizardPanel.this.deactivate();
            }
        });
    }

    @Override
    default public void actionPerformed(ActionEvent param1) {
        this.dispatchEvent(new WindowEvent(this.getDialogWindow(), 201));
    }

    public void dispatchEvent(AWTEvent var1);

    public void setVisible(boolean var1);

    public void pack();

    public void setLocationRelativeTo(Component var1);

    public void setDefaultCloseOperation(int var1);

    public void dispose();

    public void addWindowListener(WindowListener var1);

    public void setIconImages(List<? extends Image> var1);

    public void setContentPane(Container var1);

    public void setTitle(String var1);
}

