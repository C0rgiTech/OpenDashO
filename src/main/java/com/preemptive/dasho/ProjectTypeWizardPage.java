package com.preemptive.dasho;

import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.ProjectWizardPage;
import java.awt.Component;
import java.awt.GridBagLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JRadioButton;

public class ProjectTypeWizardPage
extends ProjectWizardPage {
    private final ButtonGroup projectTypeGroup = new ButtonGroup();
    private final JRadioButton libraryButton = new JRadioButton("Library");
    private final JRadioButton desktopButton = new JRadioButton("Desktop App");
    private final JRadioButton webButton = new JRadioButton("Web");
    private final JRadioButton androidArtifactsButton = new JRadioButton("Android Artifacts (APK/AAB)");
    private final JRadioButton androidProjectButton = new JRadioButton("Android (Most projects)");
    private final JRadioButton androidUpgradeButton = new JRadioButton("Upgrade Android Gradle project to use Android Mode");

    public ProjectTypeWizardPage() {
        super("typeSelector", "Select Application Type");
        this.setLayout(new GridBagLayout());
        this.libraryButton.setName("libraryType");
        this.libraryButton.setToolTipText("Library packaged in a .jar or a directory");
        this.desktopButton.setName("applicationType");
        this.desktopButton.setToolTipText("App packaged in a .jar");
        this.webButton.setName("warType");
        this.webButton.setToolTipText("Web app or services, including Spring Boot, packaged as a .war or .jar");
        this.androidArtifactsButton.setName("apkType");
        this.androidArtifactsButton.setToolTipText("If you only have the APK");
        this.androidProjectButton.setName("androidGradleType");
        this.androidProjectButton.setToolTipText("Integrate DashO into your Gradle build");
        this.androidUpgradeButton.setName("dgpMigrationType");
        this.androidUpgradeButton.setToolTipText("<html><p>This wizard will migrate your project that is using the <i>DashO Gradle Plugin</i><br>to instead use the <i>DashO Gradle Plugin for Android</i> and Android R8.</p></html>");
        this.projectTypeGroup.add(this.androidProjectButton);
        this.projectTypeGroup.add(this.androidUpgradeButton);
        this.projectTypeGroup.add(this.libraryButton);
        this.projectTypeGroup.add(this.desktopButton);
        this.projectTypeGroup.add(this.webButton);
        this.projectTypeGroup.add(this.androidArtifactsButton);
        this.add(new JLabel(), new GridBagConstraintsBuilder(0, 0).gridHeight(5).expandX());
        this.add(new JLabel(), new GridBagConstraintsBuilder(0, 2).gridHeight(5).expandX());
        this.add(new JLabel("Create a new project:"), new GridBagConstraintsBuilder(0, 0).gridWidth(3).weightY(0.25).fillBoth().insetLeft(20));
        this.add(this.androidProjectButton, new GridBagConstraintsBuilder(1, 1).insetsAll(8).fillBoth());
        this.add(this.androidArtifactsButton, new GridBagConstraintsBuilder(2, 1).insetsAll(8).fillBoth());
        this.add(this.libraryButton, new GridBagConstraintsBuilder(3, 1).insetsAll(8).fillBoth());
        this.add(this.desktopButton, new GridBagConstraintsBuilder(4, 1).insetsAll(8).fillBoth());
        this.add(this.webButton, new GridBagConstraintsBuilder(5, 1).insetsAll(8).fillBoth());
        this.add(new JLabel("Migrate an existing project:"), new GridBagConstraintsBuilder(6, 0).gridWidth(3).weightY(0.25).fillBoth().insetLeft(20));
        this.add(this.androidUpgradeButton, new GridBagConstraintsBuilder(7, 1).insetsAll(8).fillBoth());
        this.add(new JLabel(), new GridBagConstraintsBuilder(8, 0).gridWidth(3).expandY());
    }

    public static String getDescription() {
        return "Select Application Type";
    }

    public static String getStep() {
        return "typeSelector";
    }

    public String validateContents(Component param1, Object param2) {
        if (this.libraryButton.isSelected() || this.desktopButton.isSelected() || this.webButton.isSelected() || this.androidArtifactsButton.isSelected() || this.androidProjectButton.isSelected() || this.androidUpgradeButton.isSelected()) {
            return super.validateContents(param1, param2);
        }
        return "Please make a selection";
    }

    public void recycle() {
        super.recycle();
        this.setInputList(null);
        this.setSupportList(null);
        this.setSelectedJars(null);
        this.setEntryPoints(null);
    }
}

