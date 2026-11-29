package com.preemptive.dasho.gui.panels;
import com.preemptive.dasho.gui.controls.ProjectTree2;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.gui.controls.AbstractModelTreeNode;
import com.preemptive.dasho.gui.controls.AbstractPropertyModel;
import com.preemptive.dasho.gui.controls.AccessorPairColumnBinding;
import com.preemptive.dasho.gui.controls.ClassAdapterBuilder;
import com.preemptive.dasho.project.model.ExcludeClass;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.ModelTransferHandler;
import com.preemptive.dasho.gui.controls.NameResolvingAdapter;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.project.rules.RuleFilter;
import com.preemptive.dasho.gui.controls.RuleFilteringVisitor;
import com.preemptive.dasho.gui.controls.RuleSpecification;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public final class GlobalExcludeEditorPanel
extends NameResolvingAdapter<ExcludeClass> {
    private final PropertyChangeListener excludeTable = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            GlobalExcludeEditorPanel.this.refresh();
            GlobalExcludeEditorPanel.this.createPopupMenu();
            GlobalExcludeEditorPanel.this.addListeners();
        }
    };

    public GlobalExcludeEditorPanel() {
        super(new RuleFilteringVisitor(RuleFilter.INHERITED_ONLY), new ClassAdapterBuilder());
    }

    @Override
    public void initialize() {
        // OpenDashO: the section name was dropped by the decompiler, which turned
        // this statement into a self-recursive call.
        this.showError("GlobalExcl");
        super.initialize();
        this.printMessage("GlobalExcl");
        this.treeEditor.getPrimaryComponent().newItem().addComponentSpanned(new JScrollPane(this.ruleModel)).setColumnSpan(3).addComponentSpanned(this.getPanel()).setColumnSpan(4).finishRow();
        this.dispose();
        this.refresh();
        ResourceBundleHelper.localizeComponent("GlobalExcl", this);
        this.handleContextMenu(null);
    }

    private final JPanel getPanel() {
        int v1 = UiMetrics.getLineHeightOf(this);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.setOpaque(false);
        v2.add((Component)new JScrollPane(this.ruleTree), new GridBagConstraintsBuilder(0, 0).gridSize(6, 2).expandBoth().fillHorizontal());
        v2.add((Component)GlobalExcludeEditorPanel.y((JComponent)GlobalExcludeEditorPanel.i((String)"NewClass", this.contextMenuHandler)), new GridBagConstraintsBuilder(0, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)GlobalExcludeEditorPanel.y((JComponent)GlobalExcludeEditorPanel.i((String)"Edit", (Action)this.contextMenuHandler)), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)GlobalExcludeEditorPanel.y((JComponent)GlobalExcludeEditorPanel.i((String)"Delete", (Action)this.addDecorator)), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)GlobalExcludeEditorPanel.y((JComponent)GlobalExcludeEditorPanel.i((String)"PreviewAll", (Action)this.popupMenuHandler)), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        return v2;
    }

    @Override
    public void projectClosed(Project param1) {
        param1.setGlobalProcessingExclude(((ModelTransferHandler)this.ruleTree).getSelectedNames(param1));
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 != null) {
            param1.removePropertyChangeListener("globalExclude", this.excludeTable);
            param1.addPropertyChangeListener("globalExclude", this.excludeTable);
        }
        try {
            this.dirty = true;
            if (param1 == null) {
                ((ModelTransferHandler)this.ruleTree).reload();
            } else {
                ((ProjectTree2)this.ruleTree).setItems(param1.getGlobalProcessingExcludeClasses());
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
        if (this.isWrapText()) {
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
            return new AccessorPairColumnBinding((RuleSpecification)param1);
        }
        return super.createPopupAction(param1);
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
