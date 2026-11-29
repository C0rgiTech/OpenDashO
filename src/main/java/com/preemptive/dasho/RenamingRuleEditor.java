package com.preemptive.dasho;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.AbstractModelTreeNode;
import com.preemptive.dasho.AbstractPropertyModel;
import com.preemptive.dasho.DerivedAccessorColumnBinding;
import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.LibraryScanner;
import com.preemptive.dasho.ModelTransferHandler;
import com.preemptive.dasho.NameResolvingAdapter;
import com.preemptive.dasho.PackageTreeNode2;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.ProjectTree2;
import com.preemptive.dasho.RenamingClassesOption;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.RuleCheckDescriptor;
import com.preemptive.dasho.RuleFilter;
import com.preemptive.dasho.RuleFilteringVisitor;
import com.preemptive.dasho.RuleSpecification;
import com.preemptive.dasho.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public final class RenamingRuleEditor
extends NameResolvingAdapter<RenamingClassesOption> {
    private final PropertyChangeListener propertyListener = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            if (!RenamingRuleEditor.this.dirty) {
                RenamingRuleEditor.this.refresh();
                RenamingRuleEditor.this.createPopupMenu();
                RenamingRuleEditor.this.addListeners();
            }
        }
    };
    private boolean compatible;
    private static final RuleFilter ruleKindFilter = new RuleFilter(true, true){

        @Override
        public boolean accept(RuleCheckDescriptor param1) {
            return super.accept(param1) && !param1.isDefault() && !param1.isEnabled();
        }
    };

    public RenamingRuleEditor() {
        super(new RuleFilteringVisitor(ruleKindFilter), new RenamingModelFactory());
    }

    @Override
    public void initialize() {
        this.showError("RenameExcl");
        super.initialize();
        this.printMessage("RenameExcl");
        this.treeEditor.getPrimaryComponent().newItem().addComponentSpanned(new JScrollPane(this.ruleModel)).setColumnSpan(3).addComponentSpanned(this.getPanel()).setColumnSpan(4).finishRow();
        this.dispose();
        this.refresh();
        this.handleContextMenu(null);
        ResourceBundleHelper.localizeComponent("RenameExcl", this);
    }

    @Override
    public void projectChanged(LibraryScanner param1) {
        super.projectChanged(param1);
    }

    private final JPanel getPanel() {
        int v1 = UiMetrics.getLineHeightOf(this);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.setOpaque(false);
        v2.add((Component)new JScrollPane(this.ruleTree), new GridBagConstraintsBuilder(0, 0).gridSize(6, 2).expandBoth().fillHorizontal());
        v2.add((Component)RenamingRuleEditor.y((JComponent)RenamingRuleEditor.i((String)"NewClass", ((ModelTransferHandler)this.ruleTree).DROP_FLAVOR)), new GridBagConstraintsBuilder(0, 2).fillBoth().anchorNorth().insetLeft(v1));
        v2.add((Component)RenamingRuleEditor.y((JComponent)RenamingRuleEditor.i((String)"NewMethod", ((ModelTransferHandler)this.ruleTree).NODE_FLAVOR)), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)RenamingRuleEditor.y((JComponent)RenamingRuleEditor.i((String)"NewField", ((ModelTransferHandler)this.ruleTree).ITEM_FLAVOR)), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)RenamingRuleEditor.y((JComponent)RenamingRuleEditor.i((String)"Edit", (Action)this.contextMenuHandler)), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)RenamingRuleEditor.y((JComponent)RenamingRuleEditor.i((String)"Delete", (Action)this.addDecorator)), new GridBagConstraintsBuilder(4, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)RenamingRuleEditor.y((JComponent)RenamingRuleEditor.i((String)"PreviewAll", (Action)this.popupMenuHandler)), new GridBagConstraintsBuilder(5, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        return v2;
    }

    @Override
    public RuleSpecification getMethodModel(PackageTreeNode2 param1, boolean param2) {
        RuleSpecification v3 = super.getMethodModel(param1, param2);
        if (v3 != null) {
            if (param2) {
                ((ProjectTree2)this.ruleTree).findPath(v3, ".*");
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
        param1.setEmptyExcludelist(((ModelTransferHandler)this.ruleTree).getSelectedNames(param1));
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 != null) {
            param1.removePropertyChangeListener("renameMode", this.propertyListener);
            param1.addPropertyChangeListener("renameMode", this.propertyListener);
        }
        try {
            this.dirty = true;
            if (param1 == null) {
                ((ModelTransferHandler)this.ruleTree).reload();
            } else {
                ((ProjectTree2)this.ruleTree).setItems(param1.getExcludelistClassesForDefault3());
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
        if (this.isWrapText() && this.getProject().isOptionForDefault5()) {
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
            return new DerivedAccessorColumnBinding((RuleSpecification)param1);
        }
        return super.createPopupAction(param1);
    }

    private static class RenamingModelFactory
    extends ModelTransferHandler<RenamingClassesOption> {
        public RenamingModelFactory() {
            super(new ProjectTree2.DisplayOptions().setMoveItems(true).setCopyItems(true).setDeleteItems(true).setExcludeItems(true).setShowResources(true));
        }

        public RenamingClassesOption importData(Project param1, List<RenamingClassesOption> param2, RuleSpecification param3) {
            RenamingClassesOption v4 = param1.createRenamingClass(param3.getAnnotation(), param3.getMessage(), param3.getMessage(), param3.getExpression(), param3.isEnabled(), param3.isMarked());
            param2.add(v4);
            return v4;
        }
    }

    public static boolean accessIsCompatible(RenamingRuleEditor inst) {
        return inst.compatible;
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
