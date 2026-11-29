package com.preemptive.dasho;

import com.preemptive.dasho.LicenseManager;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ProductInfo;
import com.preemptive.dasho.WizardContainer;
import com.preemptive.dasho.WizardPanel;
import java.awt.Frame;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.JFrame;

public class WizardDialog
extends JDialog
implements WizardPanel {
    private final WizardContainer wizardContainer;

    public WizardDialog(JFrame param1, ProductInfo param2, LicenseManager param3, String param4) {
        super((Frame)param1, true);
        this.wizardContainer = new WizardContainer(this, param2, param3, param4);
        this.setStatusText(param2.getShortName());
    }

    @Override
    @NonNull
    public WizardContainer getWizardContainer() {
        return this.wizardContainer;
    }

    @Override
    @NonNull
    public Window getDialogWindow() {
        return this;
    }

    @Override
    public void setVisible(boolean param1) {
        this.wizardContainer.showErrorMessage();
        super.setVisible(param1);
    }
}

