package com.preemptive.dasho;

import com.preemptive.dasho.AddJarsWizardPage;
import com.preemptive.dasho.AndroidProjectDirectoryStep;
import com.preemptive.dasho.AndroidSupportJarWizard;
import com.preemptive.dasho.AnnotationEntryPointWizard;
import com.preemptive.dasho.ApkSummaryPage;
import com.preemptive.dasho.BufferedImageLoader;
import com.preemptive.dasho.DgpMigrationPage;
import com.preemptive.dasho.GradleBuildScriptPatcher;
import com.preemptive.dasho.GradleConfigMigrator;
import com.preemptive.dasho.GradlePluginSummaryPage;
import com.preemptive.dasho.LabeledFieldEditor;
import com.preemptive.dasho.MigrationSummaryPage;
import com.preemptive.dasho.NumberFieldEditor2;
import com.preemptive.dasho.OutputDirectoryPropertyEditor;
import com.preemptive.dasho.ProductInfo;
import com.preemptive.dasho.ProjectFilePropertyEditor;
import com.preemptive.dasho.ProjectTypeWizardPage;
import com.preemptive.dasho.ProjectWizardPage;
import com.preemptive.dasho.RegexFieldEditor;
import com.preemptive.dasho.SelectAndroidSdkWizard;
import com.preemptive.dasho.SelectEntryPointsWizard;
import com.preemptive.dasho.SelectLibraryPanel;
import com.preemptive.dasho.SpringProjectWizard;
import com.preemptive.dasho.SupportJarFixWizard;
import com.preemptive.dasho.SupportJarProjectWizard;
import com.preemptive.dasho.SupportJarWizard;
import com.preemptive.dasho.UserMessageListener;
import com.preemptive.dasho.WelcomeWizardPage;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.UIManager;
import org.netbeans.api.wizard.WizardDisplayer;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardBranchController;
import org.netbeans.spi.wizard.WizardController;
import org.netbeans.spi.wizard.WizardPage;
import org.netbeans.spi.wizard.WizardPanelProvider;

public class NewProjectWizardController
extends WizardBranchController {
    private final Class[] projectTypePages = new Class[]{SelectLibraryPanel.class, AddJarsWizardPage.class, SelectEntryPointsWizard.class, AnnotationEntryPointWizard.class, ProjectFilePropertyEditor.class};
    private final Class[] androidPages = new Class[]{NumberFieldEditor2.class, AddJarsWizardPage.class, SelectEntryPointsWizard.class, AnnotationEntryPointWizard.class, ProjectFilePropertyEditor.class};
    private final Class[] mavenPages = new Class[]{RegexFieldEditor.class, AnnotationEntryPointWizard.class, OutputDirectoryPropertyEditor.class};
    private final Class[] libraryPages = new Class[]{LabeledFieldEditor.class, SelectAndroidSdkWizard.class, SelectEntryPointsWizard.class, AnnotationEntryPointWizard.class, ApkSummaryPage.class};
    private final Class[] pluginPages = new Class[]{AndroidProjectDirectoryStep.class, GradlePluginSummaryPage.class};
    private final Class[] supportPages = new Class[]{DgpMigrationPage.class, MigrationSummaryPage.class};
    private Wizard newProjectWizard;
    private Wizard importWizard;
    private Wizard androidWizard;
    private Wizard libraryWizard;
    private Wizard pluginWizard;
    private Wizard supportJarWizard;

    public NewProjectWizardController(File param1, UserMessageListener param2, ProductInfo param3) {
        super((WizardPanelProvider)new PageProvider(param1, null));
        this.initialize(param2, param3);
    }

    public NewProjectWizardController(File param1, File param2, UserMessageListener param3, ProductInfo param4) {
        super((WizardPanelProvider)new PageProvider(param1, param2));
        this.initialize(param3, param4);
    }

    private final void initialize(UserMessageListener param1, ProductInfo param2) {
        BufferedImage v3 = BufferedImageLoader.loadImage("wizardSide.png");
        if (v3 != null) {
            UIManager.put("wizard.sidebar.image", v3);
        }
        this.newProjectWizard = WizardPage.createWizard((String)"New Project Wizard", (Class[])this.projectTypePages, (WizardPage.WizardResultProducer)new SupportJarProjectWizard(param1, param2));
        this.importWizard = WizardPage.createWizard((String)"New Project Wizard", (Class[])this.androidPages, (WizardPage.WizardResultProducer)new SupportJarFixWizard(param1, param2));
        this.androidWizard = WizardPage.createWizard((String)"New Project Wizard", (Class[])this.mavenPages, (WizardPage.WizardResultProducer)new SpringProjectWizard(param1, param2));
        this.libraryWizard = WizardPage.createWizard((String)"New Project Wizard", (Class[])this.libraryPages, (WizardPage.WizardResultProducer)new AndroidSupportJarWizard(param1, param2));
        this.pluginWizard = WizardPage.createWizard((String)"New Project Wizard", (Class[])this.pluginPages, (WizardPage.WizardResultProducer)new GradleBuildScriptPatcher(param1, param2));
        this.supportJarWizard = WizardPage.createWizard((String)"New Project Wizard", (Class[])this.supportPages, (WizardPage.WizardResultProducer)new GradleConfigMigrator(param1, param2));
    }

    public SupportJarWizard getSupportJarWizard() {
        // NOTE(deobf): WizardBranchController.createWizard() is final in the bundled
        // wizard library; the flattened source had grown an override for it, which
        // made the class unloadable (IncompatibleClassChangeError) and took the whole
        // setup wizard down. Call the inherited method instead.
        return NewProjectWizardController.createSupportJarWizard(this.createWizard());
    }

    public static SupportJarWizard createSupportJarWizard(Wizard param0) {
        GraphicsEnvironment v1 = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Rectangle v2 = v1.getMaximumWindowBounds();
        Rectangle v3 = new Rectangle(640, 480);
        v3.x = (int)v2.getCenterX() - v3.width / 2;
        v3.y = (int)v2.getCenterY() - v3.height / 2;
        return (SupportJarWizard)WizardDisplayer.showWizard((Wizard)param0, (Rectangle)v3);
    }

    public Wizard getWizardForStep(String param1, Map param2) {
        if (param1.equals("typeSelector")) {
            if (ProjectWizardPage.isFlagSet("libraryType", param2)) {
                return this.newProjectWizard;
            }
            if (ProjectWizardPage.isFlagSet("applicationType", param2)) {
                return this.importWizard;
            }
            if (ProjectWizardPage.isFlagSet("warType", param2)) {
                return this.androidWizard;
            }
            if (ProjectWizardPage.isFlagSet("apkType", param2)) {
                return this.libraryWizard;
            }
            if (ProjectWizardPage.isFlagSet("androidGradleType", param2)) {
                return this.pluginWizard;
            }
            if (ProjectWizardPage.isFlagSet("dgpMigrationType", param2)) {
                return this.supportJarWizard;
            }
        }
        return null;
    }

    public static class PageProvider
    extends WizardPanelProvider {
        private final WelcomeWizardPage wizardData;
        private final ProjectTypeWizardPage projectTypePanel = new ProjectTypeWizardPage();

        public PageProvider(File param1, File param2) {
            super("New Project Wizard", new String[]{"welcome", "typeSelector"}, new String[]{"Welcome", "Select Application Type"});
            this.wizardData = new WelcomeWizardPage(param1, param2);
        }

        public JComponent createPanel(WizardController param1, String param2, Map param3) {
            if (param2.equals("welcome")) {
                return this.wizardData;
            }
            if (param2.equals("typeSelector")) {
                return this.projectTypePanel;
            }
            return null;
        }
    }
}

