package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.app.licensing.LicenseManager;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.app.licensing.ProductInfo;
import java.awt.Window;
import javax.swing.JFrame;

public class WizardFrame
extends JFrame
implements WizardPanel {
    private final WizardContainer wizardContainer;

    public WizardFrame(ProductInfo param1, LicenseManager param2, String param3) {
        this.wizardContainer = new WizardContainer(this, param1, param2, param3);
        this.setStatusText(param1.getShortName());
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
        super.setVisible(param1);
        this.wizardContainer.showErrorMessage();
    }
}
