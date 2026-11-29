package com.preemptive.dasho.gui.panels;
import com.preemptive.dasho.gui.controls.ProjectTree2;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.ModelTransferHandler;
import com.preemptive.dasho.gui.controls.NameResolvingAdapter;
import com.preemptive.dasho.project.rules.NonEmptyFilter;
import com.preemptive.dasho.engine.ObfuscationStep;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.gui.actions.ProjectTaskAction;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.RuleFilteringVisitor;
import com.preemptive.dasho.project.model.SupertypeClassesRow;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public final class OptimizationRulePanel
extends NameResolvingAdapter<SupertypeClassesRow> {
    private final PropertyChangeListener ruleTablePanel = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            OptimizationRulePanel.this.refresh();
            OptimizationRulePanel.this.createPopupMenu();
            OptimizationRulePanel.this.addListeners();
        }
    };

    public OptimizationRulePanel() {
        super(new RuleFilteringVisitor(NonEmptyFilter.INSTANCE), new ProjectTaskAction(ObfuscationStep.Optimization));
    }

    @Override
    public void initialize() {
        this.showError("OptimizationIncl");
        super.initialize();
        this.printMessage("OptimizationIncl");
        this.treeEditor.getPrimaryComponent().newItem().addComponentSpanned(new JScrollPane(this.ruleModel)).setColumnSpan(3).addComponentSpanned(this.getToolbarPanel()).setColumnSpan(4).finishRow();
        this.dispose();
        this.refresh();
        this.handleContextMenu(null);
        ResourceBundleHelper.localizeComponent("OptimizationIncl", this);
    }

    private final JPanel getToolbarPanel() {
        int v1 = UiMetrics.getLineHeightOf(this);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.setOpaque(false);
        v2.add((Component)new JScrollPane(this.ruleTree), new GridBagConstraintsBuilder(0, 0).gridSize(5, 2).expandBoth().fillHorizontal());
        v2.add((Component)OptimizationRulePanel.y((JComponent)OptimizationRulePanel.i((String)"NewClass", this.contextMenuHandler)), new GridBagConstraintsBuilder(0, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)OptimizationRulePanel.y((JComponent)OptimizationRulePanel.i((String)"NewMethod", this.popupMenuHandler)), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)OptimizationRulePanel.y((JComponent)OptimizationRulePanel.i((String)"Edit", (Action)this.contextMenuHandler)), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)OptimizationRulePanel.y((JComponent)OptimizationRulePanel.i((String)"Delete", (Action)this.addDecorator)), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)OptimizationRulePanel.y((JComponent)OptimizationRulePanel.i((String)"PreviewAll", (Action)this.popupMenuHandler)), new GridBagConstraintsBuilder(4, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        return v2;
    }

    @Override
    public void projectClosed(Project param1) {
        param1.setIncludelistForList2(((ModelTransferHandler)this.ruleTree).getSelectedNames(param1));
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 != null) {
            param1.removePropertyChangeListener("optimization", this.ruleTablePanel);
            param1.addPropertyChangeListener("optimization", this.ruleTablePanel);
        }
        try {
            this.dirty = true;
            if (param1 == null) {
                ((ModelTransferHandler)this.ruleTree).reload();
            } else {
                ((ProjectTree2)this.ruleTree).setItems(param1.getIncludelistClassesForDefault2());
            }
            this.refresh();
            ((ModelTransferHandler)this.ruleTree).clearSelection();
            return;
        }
        finally {
            this.dirty = false;
        }
    }

    @Override
    public void refresh() {
        if (this.isWrapText() && this.getProject().isOptionForDefault6()) {
            ((ModelTransferHandler)this.ruleTree).setEnabled(true);
        } else {
            ((ModelTransferHandler)this.ruleTree).clearSelection();
            ((ModelTransferHandler)this.ruleTree).setEnabled(false);
            this.ruleModel.clearState();
        }
    }


    private static JButton i(String param0, Action param1) {
        JButton v2 = new JButton(param0);
        v2.setAction(param1);
        return v2;
    }
    private static JComponent y(JComponent param0) {
        return param0;
    }
}
