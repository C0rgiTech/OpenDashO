package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.gui.controls.AndroidProjectDirectoryStep;
import com.preemptive.dasho.gui.controls.GradleBuildScriptPatcher;
import com.preemptive.dasho.gui.controls.GradlePluginSummaryPage;
import com.preemptive.dasho.project.rules.HyperlinkMatcher;
import com.preemptive.dasho.gui.panels.MainWindow;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.support.logging.UserMessageListener;

public class AndroidWizardAction
implements HyperlinkMatcher {
    private final MainWindow mainWindow;

    public AndroidWizardAction(MainWindow param1) {
        this.mainWindow = param1;
    }

    @Override
    public boolean canHandle(String param1) {
        if (!param1.equals("dasho:androidWizard")) {
            return false;
        }
        this.mainWindow.showWizard("Android Wizard", new SupportJarWizardFactory(){

            @Override
            public SupportJarWizard createWizard(UserMessageListener param1, ProductInfo param2) {
                return new GradleBuildScriptPatcher(param1, param2);
            }
        }, new AndroidProjectDirectoryStep(), new GradlePluginSummaryPage());
        return true;
    }
}
