package com.preemptive.dasho.gui.panels;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.gui.controls.AbstractModelTreeNode;
import com.preemptive.dasho.gui.controls.AbstractPropertyModel;
import com.preemptive.dasho.gui.controls.ConfigurationPropertyEditor;
import com.preemptive.dasho.gui.controls.ConstantValueRegistrar;
import com.preemptive.dasho.gui.controls.DefaultConstantRegistrar;
import com.preemptive.dasho.project.model.DoxClassEntry;
import com.preemptive.dasho.gui.controls.FilterExpressionNode;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.ModelTransferHandler;
import com.preemptive.dasho.gui.controls.NameResolvingAdapter;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.gui.controls.ProjectTree2;
import com.preemptive.dasho.gui.controls.RegexFilterItem;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.project.rules.RuleFilter;
import com.preemptive.dasho.gui.controls.RuleFilteringVisitor;
import com.preemptive.dasho.gui.controls.RuleSpecification;
import com.preemptive.dasho.gui.controls.SimplePatternNode;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.util.List;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public final class MemberRuleEditorPanel
extends NameResolvingAdapter<DoxClassEntry> {
    public MemberRuleEditorPanel() {
        super(new RuleFilteringVisitor(new RuleFilter(true, true)), new MemberRuleTransferHandler());
    }

    @Override
    public void initialize() {
        this.showError("EntryPoints");
        super.initialize();
        this.printMessage("EntryPoints");
        this.treeEditor.getPrimaryComponent().newItem().addComponentSpanned(new JScrollPane(this.ruleModel)).setColumnSpan(3).addComponentSpanned(this.getPanel()).setColumnSpan(4).finishRow();
        this.dispose();
        this.refresh();
        this.handleContextMenu(null);
        ResourceBundleHelper.localizeComponent("EntryPoints", this);
    }

    private final JPanel getPanel() {
        int v1 = UiMetrics.getLineHeightOf(this);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.setOpaque(false);
        v2.add((Component)new JScrollPane(this.ruleTree), new GridBagConstraintsBuilder(0, 0).gridSize(7, 2).expandBoth().fillHorizontal());
        v2.add((Component)MemberRuleEditorPanel.y((JComponent)MemberRuleEditorPanel.i((String)"NewClass", ((ModelTransferHandler)this.ruleTree).DROP_FLAVOR)), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetLeft(v1));
        v2.add((Component)MemberRuleEditorPanel.y((JComponent)MemberRuleEditorPanel.i((String)"NewMethod", ((ModelTransferHandler)this.ruleTree).NODE_FLAVOR)), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)MemberRuleEditorPanel.y((JComponent)MemberRuleEditorPanel.i((String)"NewField", ((ModelTransferHandler)this.ruleTree).ITEM_FLAVOR)), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)MemberRuleEditorPanel.y((JComponent)MemberRuleEditorPanel.i((String)"Edit", (Action)this.contextMenuHandler)), new GridBagConstraintsBuilder(4, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)MemberRuleEditorPanel.y((JComponent)MemberRuleEditorPanel.i((String)"Delete", (Action)this.addDecorator)), new GridBagConstraintsBuilder(5, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)MemberRuleEditorPanel.y((JComponent)MemberRuleEditorPanel.i((String)"PreviewAll", (Action)this.popupMenuHandler)), new GridBagConstraintsBuilder(6, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        return v2;
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.dirty = true;
            if (param1 == null) {
                ((ModelTransferHandler)this.ruleTree).reload();
            } else {
                ((ProjectTree2)this.ruleTree).setItems(param1.getEntryClassEntries());
            }
            this.refresh();
            return;
        }
        finally {
            this.dirty = false;
        }
    }

    @Override
    public void projectClosed(Project param1) {
        param1.setEntryClassEntries(((ModelTransferHandler)this.ruleTree).getSelectedNames(param1));
    }

    @Override
    public void refresh() {
        if (this.isWrapText()) {
            ((ModelTransferHandler)this.ruleTree).setEnabled(true);
        } else {
            ((ModelTransferHandler)this.ruleTree).setEnabled(false);
            ((ModelTransferHandler)this.ruleTree).clearSelection();
            this.ruleModel.clearState();
        }
    }

    @Override
    public AbstractPropertyModel<? extends RegexFilterItem> createPopupAction(AbstractModelTreeNode param1) {
        if (param1 instanceof RuleSpecification) {
            return new ConfigurationPropertyEditor((RuleSpecification)param1);
        }
        if (param1 instanceof FilterExpressionNode) {
            return new DefaultConstantRegistrar((FilterExpressionNode)param1);
        }
        if (param1 instanceof SimplePatternNode) {
            return new ConstantValueRegistrar((SimplePatternNode)param1);
        }
        return null;
    }

    private static class MemberRuleTransferHandler
    extends ModelTransferHandler<DoxClassEntry> {

        @Override
        public DoxClassEntry importData(Project param1, List<DoxClassEntry> param2, RuleSpecification param3) {
            return param2 == null || param2.isEmpty() ? null : param2.get(0);
        }
        public MemberRuleTransferHandler() {
            super(new ProjectTree2.DisplayOptions().setMoveItems(true).setCopyItems(true).setDeleteItems(true).setShowResources(true).setExcludeItems(true));
        }

        public DoxClassEntry createTransferable(Project param1, List<DoxClassEntry> param2, RuleSpecification param3) {
            DoxClassEntry v4 = param1.createEntryClassEntry(param3.getAnnotation(), param3.getMessage(), param3.getMessage(), param3.getExpression(), param3.isEnabled(), param3.isMarked(), param3.isValid());
            param2.add(v4);
            return v4;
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
