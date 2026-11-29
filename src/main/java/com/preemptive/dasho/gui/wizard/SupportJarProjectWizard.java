package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.bytecode.model.AccessScope;
import com.preemptive.dasho.bytecode.model.ClassMemberReference;
import com.preemptive.dasho.project.rules.ConflictOption;
import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.project.model.ProjectAssembler;
import com.preemptive.dasho.project.rules.RuleSetProvider;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.engine.optimize.UnusedMemberMode;
import com.preemptive.dasho.support.logging.UserMessageListener;
import com.preemptive.dasho.project.xml.XmlDocument;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;

public class SupportJarProjectWizard
extends SupportJarWizard {


    public SupportJarProjectWizard(UserMessageListener param1, ProductInfo param2) {
        super(param1, param2);
    }

    public Object finish(Map param1) {
        TaskProgressReporter.reportError(Messages.NEW_PROJECT_WIZARD_LIBRARY);
        XmlDocument v2 = ProjectWizardPage.getAnalyzerInstanceFromMap(param1);
        List<String> v3 = ProjectWizardPage.getInputListFromMap(param1);
        List<String> v4 = ProjectWizardPage.getSupportListFromMap(param1);
        List<MemberDescriptor> v5 = ProjectWizardPage.getEntryPointsFromMap(param1);
        Collection<ClassMemberReference> v6 = ProjectWizardPage.getAnnotationEntryPointsFromMap(param1);
        Collection<RuleSetProvider> v7 = ProjectWizardPage.getAnnotationFrameworksFromMap(param1);
        this.produceResult(v2.getJarFile().getPath(), v3, v4, v5, v6, v7);
        ProjectAssembler v8 = new ProjectAssembler(v2, ProjectWizardPage.getProjectFileNameFromMap(param1), this);
        ConflictOption v9 = ProjectWizardPage.getProjectFileConflictFromMap(param1);
        try {
            v8.addProjectFileConflict(v9);
            v8.getProject().setOptionForBoolean4(true);
            v8.getProject().setMemberOptionsKeeppublics(true);
            v8.getProject().setRemovalForMe(UnusedMemberMode.UNUSED_NON_PUBLIC);
            v8.getProject().setRenameAnnotations(false);
            v8.applyInputPath(v3, v4);
            v8.applySourceSets(v5, v6, v7);
            v8.applyEntryPoints(AccessScope.PRIVATE);
            v8.setDefaultOutput();
            v8.removeProjectFile(ProjectWizardPage.getJdkHome(param1));
            v8.saveProject();
            this.resultFile = v8.getProject().getProjectDirectory();
            this.resultCollection = ProjectWizardPage.getWorkingDirectory(param1);
        }
        catch (Exception v10) {
            JOptionPane.showMessageDialog(null, "Error creating project.  Please see the Console for details.", "Error", 0);
            this.handleException(v10);
        }
        return this;
    }
}
