package com.preemptive.dasho;

import com.preemptive.dasho.Messages;
import com.preemptive.dasho.TaskProgressReporter;
import com.preemptive.dasho.UrlLauncher;
import java.awt.event.ActionEvent;
import java.net.MalformedURLException;
import java.net.URL;
import javax.swing.AbstractAction;

public class HelpAction
extends AbstractAction {
    private final URL helpUrl;

    public HelpAction() {
        try {
            this.helpUrl = new URL("https://support.preemptive.com/hc/en-us/articles/31997880803729-Introduction");
            return;
        }
        catch (MalformedURLException v1) {
            throw new RuntimeException("Invalid help URL", v1);
        }
    }

    @Override
    public boolean isEnabled() {
        return super.isEnabled() && UrlLauncher.isDesktopSupported();
    }

    @Override
    public void actionPerformed(ActionEvent param1) {
        TaskProgressReporter.reportError(Messages.SHOW_HELP);
        if (this.helpUrl != null) {
            UrlLauncher.openUrl(this.helpUrl);
        }
    }
}

