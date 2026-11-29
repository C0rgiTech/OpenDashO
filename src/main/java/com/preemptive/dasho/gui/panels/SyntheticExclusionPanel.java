package com.preemptive.dasho.gui.panels;
import com.preemptive.dasho.gui.controls.ProjectTree2;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.gui.controls.AbstractModelTreeNode;
import com.preemptive.dasho.gui.controls.AbstractPropertyModel;
import com.preemptive.dasho.bytecode.model.AccessScope;
import com.preemptive.dasho.gui.controls.ClassRulePropEditor;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.engine.LibraryScanner;
import com.preemptive.dasho.gui.controls.ModelTransferHandler;
import com.preemptive.dasho.gui.controls.NameResolvingAdapter;
import com.preemptive.dasho.engine.ObfuscationStep;
import com.preemptive.dasho.gui.controls.PackageTreeNode2;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.gui.actions.ProjectTaskAction;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.RuleCheckDescriptor;
import com.preemptive.dasho.project.rules.RuleFilter;
import com.preemptive.dasho.gui.controls.RuleFilteringVisitor;
import com.preemptive.dasho.gui.controls.RuleSpecification;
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

public final class SyntheticExclusionPanel
extends NameResolvingAdapter<SupertypeClassesRow> {
    private final PropertyChangeListener projectListener = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            if (!SyntheticExclusionPanel.this.dirty) {
                SyntheticExclusionPanel.this.refresh();
                SyntheticExclusionPanel.this.createPopupMenu();
                SyntheticExclusionPanel.this.addListeners();
            }
        }
    };
    private static final RuleFilter exclusionFilter = new RuleFilter(true, true){

        @Override
        public boolean accept(RuleCheckDescriptor param1) {
            return super.accept(param1) && !param1.isEnabled();
        }
    };

    public SyntheticExclusionPanel() {
        super(new RuleFilteringVisitor(exclusionFilter), new ProjectTaskAction(ObfuscationStep.MakeSynthetic, true));
    }

    @Override
    public void initialize() {
        this.showError("SyntheticExcl");
        super.initialize();
        this.printMessage("SyntheticExcl");
        this.treeEditor.getPrimaryComponent().newItem().addComponentSpanned(new JScrollPane(this.ruleModel)).setColumnSpan(3).addComponentSpanned(this.createContentPanel2()).setColumnSpan(4).finishRow();
        this.dispose();
        this.refresh();
        this.handleContextMenu(null);
        ResourceBundleHelper.localizeComponent("SyntheticExcl", this);
    }

    @Override
    public void projectChanged(LibraryScanner param1) {
        super.projectChanged(param1);
    }

    private final JPanel createContentPanel2() {
        int v1 = UiMetrics.getLineHeightOf(this);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.setOpaque(false);
        v2.add((Component)new JScrollPane(this.ruleTree), new GridBagConstraintsBuilder(0, 0).gridSize(6, 2).expandBoth().fillHorizontal());
        v2.add((Component)SyntheticExclusionPanel.y((JComponent)SyntheticExclusionPanel.i((String)"NewClass", ((ModelTransferHandler)this.ruleTree).DROP_FLAVOR)), new GridBagConstraintsBuilder(0, 2).fillBoth().anchorNorth().insetLeft(v1));
        v2.add((Component)SyntheticExclusionPanel.y((JComponent)SyntheticExclusionPanel.i((String)"NewMethod", ((ModelTransferHandler)this.ruleTree).NODE_FLAVOR)), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)SyntheticExclusionPanel.y((JComponent)SyntheticExclusionPanel.i((String)"NewField", ((ModelTransferHandler)this.ruleTree).ITEM_FLAVOR)), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)SyntheticExclusionPanel.y((JComponent)SyntheticExclusionPanel.i((String)"Edit", (Action)this.contextMenuHandler)), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)SyntheticExclusionPanel.y((JComponent)SyntheticExclusionPanel.i((String)"Delete", (Action)this.addDecorator)), new GridBagConstraintsBuilder(4, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)SyntheticExclusionPanel.y((JComponent)SyntheticExclusionPanel.i((String)"PreviewAll", (Action)this.popupMenuHandler)), new GridBagConstraintsBuilder(5, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        return v2;
    }

    @Override
    public RuleSpecification getMethodModel(PackageTreeNode2 param1, boolean param2) {
        RuleSpecification v3 = super.getMethodModel(param1, param2);
        if (v3 != null) {
            if (param2) {
                ((ModelTransferHandler)this.ruleTree).findPath(v3, ".*");
                ((ModelTransferHandler)this.ruleTree).appendChild(v3, ".*", ".*");
            } else {
                ((ModelTransferHandler)this.ruleTree).findPath(v3, "*");
                ((ModelTransferHandler)this.ruleTree).appendChild(v3, "*", "**");
            }
        }
        return v3;
    }

    @Override
    public void projectClosed(Project param1) {
        param1.setExcludelistForList4(((ModelTransferHandler)this.ruleTree).getSelectedNames(param1));
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 != null) {
            param1.removePropertyChangeListener("makeSynthetic", this.projectListener);
            param1.addPropertyChangeListener("makeSynthetic", this.projectListener);
        }
        try {
            this.dirty = true;
            if (param1 == null) {
                ((ModelTransferHandler)this.ruleTree).reload();
            } else {
                ((ProjectTree2)this.ruleTree).setItems(param1.getExcludelistClassesForDefault4());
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
        if (this.isWrapText() && this.getProject().getValueForDefault() != AccessScope.NONE) {
            ((ModelTransferHandler)this.ruleTree).setEnabled(true);
        } else {
            ((ModelTransferHandler)this.ruleTree).clearSelection();
            ((ModelTransferHandler)this.ruleTree).setEnabled(false);
            this.ruleModel.clearState();
        }
    }

    @Override
    public AbstractPropertyModel<? extends AbstractModelTreeNode> createPopupAction(AbstractModelTreeNode param1) {
        if (param1 instanceof RuleSpecification) {
            return new ClassRulePropEditor((RuleSpecification)param1);
        }
        return super.createPopupAction(param1);
    }

    public static boolean accessUpdating(SyntheticExclusionPanel inst) {
        return inst.dirty;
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
