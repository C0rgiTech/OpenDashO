package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.gui.controls.BufferedImageLoader;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.panels.ImagePreviewPanel;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.app.UserPreferences;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import javax.swing.JCheckBox;
import javax.swing.JLabel;

public class WelcomeWizardPage
extends ProjectWizardPage
implements ActionListener {
    public WelcomeWizardPage(File param1, File param2) {
        super("welcome", "Welcome");
        this.setLayout(new GridBagLayout());
        this.add(new JLabel("<html><h1>Welcome to the New&nbsp;Project&nbsp;Wizard</h1><html>"), new GridBagConstraintsBuilder(0, 0).fillBoth().insetsAll(8));
        this.add(new JLabel("<html><p>This wizard helps you create a new <i>PreEmptive Protection DashO</i> project for your application.</p><html>"), new GridBagConstraintsBuilder(1, 0).fillBoth().anchorNorth().insetsAll(8).expandBoth());
        JCheckBox v3 = new JCheckBox("<html><p>Show wizard on startup</p></html>", UserPreferences.getStartupMode().equals((Object)UserPreferences.StartupMode.WIZARD));
        v3.addActionListener(this);
        this.add(new ImagePreviewPanel(BufferedImageLoader.loadImage("ppaj.png"), 0.5), new GridBagConstraintsBuilder(2, 0));
        v3.setToolTipText(ResourceBundleHelper.getString("Prefs.WizOnStart.tooltip"));
        this.add(v3, new GridBagConstraintsBuilder(3, 0).fillBoth().anchorNorthWest().insetsSymmetric(0, 8));
        this.add(new JLabel("<html><p>To continue, click Next.</p><html>"), new GridBagConstraintsBuilder(4, 0).fillBoth().anchorNorthWest().insetsSymmetric(0, 8));
        this.setWorkingDirectory(param1);
        if (param2 != null) {
            this.setDefaultProjectFileName(param2.getPath());
        }
    }

    public static String getDescription() {
        return "Welcome";
    }

    public static String getStep() {
        return "welcome";
    }

    @Override
    public void actionPerformed(ActionEvent param1) {
        if (param1.getSource() instanceof JCheckBox) {
            if (((JCheckBox)param1.getSource()).isSelected()) {
                UserPreferences.setStartupMode(UserPreferences.StartupMode.WIZARD);
            } else {
                UserPreferences.setStartupMode(UserPreferences.StartupMode.LAST_PROJECT);
            }
        }
    }
}
