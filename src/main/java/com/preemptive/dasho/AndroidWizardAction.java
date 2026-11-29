package com.preemptive.dasho;

import com.preemptive.dasho.AndroidProjectDirectoryStep;
import com.preemptive.dasho.GradleBuildScriptPatcher;
import com.preemptive.dasho.GradlePluginSummaryPage;
import com.preemptive.dasho.HyperlinkMatcher;
import com.preemptive.dasho.MainWindow;
import com.preemptive.dasho.ProductInfo;
import com.preemptive.dasho.SupportJarWizard;
import com.preemptive.dasho.SupportJarWizardFactory;
import com.preemptive.dasho.UserMessageListener;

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

