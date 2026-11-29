package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.bytecode.model.AccessScope;
import com.preemptive.dasho.gui.controls.EnumComboBox;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

public final class ProjectHelpContentView
extends HelpContentView
implements ProjectListener {
    private boolean updating;
    private final PropertyChangeListener propertyListener = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            if (!ProjectHelpContentView.this.updating) {
                ProjectHelpContentView.this.setProject(ProjectHelpContentView.this.getProject());
            }
        }
    };
    private final EnumComboBox<AccessScope> accessScopeListener = new EnumComboBox<AccessScope>(){

        public void onSelectionChanged(AccessScope param1) {
            Project v2;
            if (!ProjectHelpContentView.this.updating && (v2 = ProjectHelpContentView.this.getProject()) != null && v2.getValueForDefault() != param1) {
                v2.acceptRemovalExclude(param1);
                ProjectHelpContentView.this.updateActions();
            }
        }
    };

    public ProjectHelpContentView() {
        super(new GridBagLayout());
        this.accessScopeListener.setName("Makesynthetic");
        this.accessScopeListener.addEntry(ResourceBundleHelper.getString("MakeSyntheticOption.None"), AccessScope.NONE);
        this.accessScopeListener.addEntry(ResourceBundleHelper.getString("MakeSyntheticOption.Private"), AccessScope.PRIVATE);
        this.accessScopeListener.addEntry(ResourceBundleHelper.getString("MakeSyntheticOption.NonPublic"), AccessScope.NON_PUBLIC);
        this.accessScopeListener.addEntry(ResourceBundleHelper.getString("MakeSyntheticOption.All"), AccessScope.ALL);
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        int v2 = UiMetrics.getCharWidth(this);
        Insets v3 = new Insets(v2, v1, 0, 0);
        Insets v4 = new Insets(v2, v1, 0, v1);
        this.add((Component)HelpContentView.createFieldLabel((String)"Synthetic", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).gridWidth(2).fillBoth());
        this.add((Component)HelpContentView.createHeadingLabel((String)"Synthetic.MakesyntheticLabel"), new GridBagConstraintsBuilder(1, 0).anchorSouth().insets(v3));
        this.add((Component)HelpContentView.wrapComponent(this.accessScopeListener), new GridBagConstraintsBuilder(1, 1).anchorSouthEast().insets(v4));
        this.add((Component)ProjectHelpContentView.createContentPanel(), new GridBagConstraintsBuilder(2, 1).fillHorizontal().expandBoth().insetBottom(v1));
        ResourceBundleHelper.localizeComponent("Synthetic", this);
    }

    @Override
    public void refresh() {
        this.accessScopeListener.setEnabled(this.isWrapText());
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 != null) {
            param1.removePropertyChangeListener("makeSynthetic", this.propertyListener);
            param1.addPropertyChangeListener("makeSynthetic", this.propertyListener);
        }
        this.setProject(param1);
    }

    private final void setProject(Project param1) {
        try {
            this.updating = true;
            if (param1 == null) {
                this.accessScopeListener.setSelectedIndex(-1);
            } else {
                this.accessScopeListener.selectValue(param1.getValueForDefault());
            }
            this.refresh();
            return;
        }
        finally {
            this.updating = false;
        }
    }

    @Override
    public void projectClosed(Project param1) {
    }

    public static boolean access$isUpdating(ProjectHelpContentView inst) {
        return inst.updating;
    }
}
