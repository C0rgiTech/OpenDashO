package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.AbstractModelTreeNode;
import com.preemptive.dasho.gui.controls.AbstractPropertyModel;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.engine.LibraryScanner;
import com.preemptive.dasho.gui.controls.ModelTransferHandler;
import com.preemptive.dasho.gui.controls.NameResolvingAdapter;
import com.preemptive.dasho.gui.controls.NoOpStatement;
import com.preemptive.dasho.gui.controls.PackageTreeNode2;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.gui.controls.ProjectTree2;
import com.preemptive.dasho.project.model.RemovalExcludeClassesOption;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.RuleCheckDescriptor;
import com.preemptive.dasho.project.rules.RuleFilter;
import com.preemptive.dasho.gui.controls.RuleFilteringVisitor;
import com.preemptive.dasho.gui.controls.RuleSpecification;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.beans.PropertyChangeListener;
import java.util.List;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public final class RemovalExcludesPanel
extends NameResolvingAdapter<RemovalExcludeClassesOption> {
    private final PropertyChangeListener propertyChangeListener = param1 -> {
        if (!this.dirty) {
            this.refresh();
            this.createPopupMenu();
            this.addListeners();
        }
    };
    private static final RuleFilter EXCLUSION_FILTER = new RuleFilter(true, true){

        @Override
        public boolean accept(RuleCheckDescriptor param1) {
            return super.accept(param1) && !param1.isEnabled();
        }
    };

    public RemovalExcludesPanel() {
        super(new RuleFilteringVisitor(EXCLUSION_FILTER), new RemovalExcludesModelFactory());
    }

    @Override
    public void initialize() {
        this.showError("RemovalExcl");
        super.initialize();
        this.printMessage("RemovalExcl");
        this.treeEditor.getPrimaryComponent().newItem().addComponentSpanned(new JScrollPane(this.ruleModel)).setColumnSpan(3).addComponentSpanned(this.createButtonPanel()).setColumnSpan(4).finishRow();
        this.dispose();
        this.refresh();
        this.handleContextMenu(null);
        ResourceBundleHelper.localizeComponent("RemovalExcl", this);
    }

    @Override
    public void projectChanged(LibraryScanner param1) {
        super.projectChanged(param1);
    }

    private final JPanel createButtonPanel() {
        int v1 = UiMetrics.getLineHeightOf(this);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.setOpaque(false);
        v2.add((Component)new JScrollPane(this.ruleTree), new GridBagConstraintsBuilder(0, 0).gridSize(6, 2).expandBoth().fillHorizontal());
        v2.add((Component)RemovalExcludesPanel.wrapComponent((JComponent)RemovalExcludesPanel.isTableEditable((String)"NewClass", ((ModelTransferHandler)this.ruleTree).DROP_FLAVOR)), new GridBagConstraintsBuilder(0, 2).fillBoth().anchorNorth().insetLeft(v1));
        v2.add((Component)RemovalExcludesPanel.wrapComponent((JComponent)RemovalExcludesPanel.isTableEditable((String)"NewMethod", ((ModelTransferHandler)this.ruleTree).NODE_FLAVOR)), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)RemovalExcludesPanel.wrapComponent((JComponent)RemovalExcludesPanel.isTableEditable((String)"NewField", ((ModelTransferHandler)this.ruleTree).ITEM_FLAVOR)), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)RemovalExcludesPanel.wrapComponent((JComponent)RemovalExcludesPanel.isTableEditable((String)"Edit", (Action)this.contextMenuHandler)), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)RemovalExcludesPanel.wrapComponent((JComponent)RemovalExcludesPanel.isTableEditable((String)"Delete", (Action)this.addDecorator)), new GridBagConstraintsBuilder(4, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)RemovalExcludesPanel.wrapComponent((JComponent)RemovalExcludesPanel.isTableEditable((String)"PreviewAll", (Action)this.popupMenuHandler)), new GridBagConstraintsBuilder(5, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        return v2;
    }

    @Override
    public RuleSpecification getMethodModel(PackageTreeNode2 param1, boolean param2) {
        RuleSpecification v3 = super.getMethodModel(param1, param2);
        if (v3 != null) {
            if (param2) {
                ((ProjectTree2)this.ruleTree).findPath(v3, ".*");
                ((ProjectTree2)this.ruleTree).appendChild(v3, ".*", ".*");
            } else {
                ((ProjectTree2)this.ruleTree).findPath(v3, "*");
                ((ProjectTree2)this.ruleTree).appendChild(v3, "*", "**");
            }
        }
        return v3;
    }

    @Override
    public void projectClosed(Project param1) {
        param1.setExcludelistForList2(((ModelTransferHandler)this.ruleTree).getSelectedNames(param1));
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 != null) {
            param1.removePropertyChangeListener("removeMode", this.propertyChangeListener);
            param1.addPropertyChangeListener("removeMode", this.propertyChangeListener);
        }
        try {
            this.dirty = true;
            if (param1 == null) {
                ((ProjectTree2)this.ruleTree).reload();
            } else {
                ((ProjectTree2)this.ruleTree).setItems(param1.getExcludelistClassesForDefault());
            }
            this.refresh();
            ((ProjectTree2)this.ruleTree).clearSelection();
            return;
        }
        finally {
            this.dirty = false;
        }
    }

    @Override
    public void refresh() {
        if (this.isWrapText() && this.getProject().isRuleSupported()) {
            ((ProjectTree2)this.ruleTree).setEnabled(true);
        } else {
            ((ProjectTree2)this.ruleTree).clearSelection();
            ((ProjectTree2)this.ruleTree).setEnabled(false);
            this.ruleModel.clearState();
        }
    }

    @Override
    public AbstractPropertyModel<? extends AbstractModelTreeNode> createPopupAction(AbstractModelTreeNode param1) {
        if (param1 instanceof RuleSpecification) {
            return new NoOpStatement((RuleSpecification)param1);
        }
        return super.createPopupAction(param1);
    }

    private static class RemovalExcludesModelFactory
    extends ModelTransferHandler<RemovalExcludeClassesOption> {
        @Override
        public RemovalExcludeClassesOption importData(Project param1, java.util.List<RemovalExcludeClassesOption> param2, RuleSpecification param3) {
            return param2 == null || param2.isEmpty() ? null : param2.get(0);
        }

        public RemovalExcludesModelFactory() {
            super(new ProjectTree2.DisplayOptions().setMoveItems(true).setCopyItems(true).setDeleteItems(true).setIncludeItems(true).setExcludeItems(true));
        }

        public RemovalExcludeClassesOption createRule(Project param1, List<RemovalExcludeClassesOption> param2, RuleSpecification param3) {
            RemovalExcludeClassesOption v4 = param1.createRemovalExclude(param3.getAnnotation(), param3.getMessage(), param3.getMessage(), param3.isEnabled(), param3.isMarked(), param3.getExpression());
            param2.add(v4);
            return v4;
        }
    }
}
