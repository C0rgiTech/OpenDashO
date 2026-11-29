package com.preemptive.dasho.gui.panels;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;

public abstract class AbstractEnableHelpView
extends HelpContentView
implements ProjectListener {
    /** CFR dropped this helper; rebuild the label used in grid layouts. */
    public final String title;
    public boolean hidden;
    public final JCheckBox enableCheckBox = new JCheckBox();
    private final JLabel enableLabel = AbstractEnableHelpView.a((String)"EnableLabel");

    public AbstractEnableHelpView(String param1) {
        super(new GridBagLayout());
        this.title = param1;
        this.enableCheckBox.setName("Enable");
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        int v2 = UiMetrics.getCharWidth(this);
        this.add((Component)AbstractEnableHelpView.createFieldLabel((String)this.title, (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(2));
        this.addToggleRow(this.enableLabel, this.enableCheckBox, 1, v1, v2);
        this.add((Component)AbstractEnableHelpView.createContentPanel(), new GridBagConstraintsBuilder(2, 1).insetVertical(v1));
        int v3 = this.normalizeValue(3);
        this.add((Component)AbstractEnableHelpView.createContentPanel(), new GridBagConstraintsBuilder(v3, 1).expandBoth().insetBottom(v1));
        this.createComponents();
        this.registerWithProject();
    }

    @Override
    public void refresh() {
        Project v1 = this.getProject();
        int v2 = this.getComponentCount();
        if (!this.isWrapText()) {
            for (int v3 = 0; v3 < v2; ++v3) {
                if (this.getComponent(v3) instanceof JLabel) continue;
                this.getComponent(v3).setEnabled(false);
            }
        } else {
            boolean v3 = this.isModified(v1);
            for (int v4 = 0; v4 < v2; ++v4) {
                if (this.getComponent(v4) instanceof JLabel) continue;
                this.getComponent(v4).setEnabled(v3);
            }
            this.enableCheckBox.setEnabled(this.shouldShow(v1));
            this.enableLabel.setEnabled(this.shouldShow(v1));
        }
    }

    @Override
    public void updateActions() {
        if (!this.hidden) {
            super.setEditable(false);
        }
    }

    @Override
    public void projectClosed(Project param1) {
    }

    private final void registerWithProject() {
        ResourceBundleHelper.localizeComponent(this.title, this);
    }

    public abstract boolean shouldShow(@NonNull Project var1);

    public abstract boolean isModified(@NonNull Project var1);

    public abstract void createComponents();

    public abstract int normalizeValue(int var1);

    private static JLabel a(String param0) {
        return new JLabel(param0);
    }
}
