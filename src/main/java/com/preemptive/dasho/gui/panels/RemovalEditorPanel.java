package com.preemptive.dasho.gui.panels;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.gui.controls.AbstractModelTreeNode;
import com.preemptive.dasho.gui.controls.AbstractPropertyModel;
import com.preemptive.dasho.gui.controls.ConfigurationPropertyEditor;
import com.preemptive.dasho.gui.controls.ConstantValueRegistrar;
import com.preemptive.dasho.gui.controls.DefaultConstantRegistrar;
import com.preemptive.dasho.gui.controls.FilterExpressionNode;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.rules.InternalNameFilter;
import com.preemptive.dasho.project.model.JavaTypeProperty;
import com.preemptive.dasho.gui.controls.ModelTransferHandler;
import com.preemptive.dasho.gui.controls.NameResolvingAdapter;
import com.preemptive.dasho.project.model.PatternMatcher;
import com.preemptive.dasho.project.model.PrimitiveTypeReference;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.model.ProjectClass;
import com.preemptive.dasho.gui.controls.ProjectTree2;
import com.preemptive.dasho.gui.controls.RegexFilterItem;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.RuleCheckDescriptor;
import com.preemptive.dasho.gui.controls.RuleFilteringVisitor;
import com.preemptive.dasho.gui.controls.RuleSpecification;
import com.preemptive.dasho.gui.controls.SimplePatternNode;
import com.preemptive.dasho.gui.controls.UiMetrics;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.datatransfer.DataFlavor;
import java.util.List;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public final class RemovalEditorPanel
extends NameResolvingAdapter<ProjectClass> {
    public RemovalEditorPanel() {
        super(new RuleFilteringVisitor(new InternalNameFilter()), new RemovalTransferHandler());
    }

    @Override
    public boolean isEditable(RuleSpecification param1) {
        return "**".equals(param1.getMessage());
    }

    @Override
    public void initialize() {
        this.showError("MethodCallRemoval");
        super.initialize();
        this.printMessage("MethodCallRemoval");
        this.treeEditor.getPrimaryComponent().newItem().addComponentSpanned(new JScrollPane(this.ruleModel)).setColumnSpan(3).addComponentSpanned(this.getPanel()).setColumnSpan(4).finishRow();
        this.dispose();
        this.handleContextMenu(null);
        ResourceBundleHelper.localizeComponent("MethodCallRemoval", this);
    }

    private final JPanel getPanel() {
        int v1 = UiMetrics.getLineHeightOf(this);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.setOpaque(false);
        v2.add((Component)new JScrollPane(this.ruleTree), new GridBagConstraintsBuilder(0, 0).gridSize(6, 2).expandBoth().fillHorizontal());
        v2.add((Component)RemovalEditorPanel.y((JComponent)RemovalEditorPanel.i((String)"NewClass", this.contextMenuHandler)), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)RemovalEditorPanel.y((JComponent)RemovalEditorPanel.i((String)"NewMethod", this.popupMenuHandler)), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)RemovalEditorPanel.y((JComponent)RemovalEditorPanel.i((String)"Edit", (Action)this.contextMenuHandler)), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)RemovalEditorPanel.y((JComponent)RemovalEditorPanel.i((String)"Delete", (Action)this.addDecorator)), new GridBagConstraintsBuilder(4, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)RemovalEditorPanel.y((JComponent)RemovalEditorPanel.i((String)"PreviewAll", (Action)this.popupMenuHandler)), new GridBagConstraintsBuilder(5, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        return v2;
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.dirty = true;
            if (param1 == null) {
                ((ModelTransferHandler)this.ruleTree).reload();
            } else {
                ((ProjectTree2)this.ruleTree).setItems(param1.getSpecialEntries());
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
        List v2 = ((ModelTransferHandler)this.ruleTree).getSelectedNames(param1);
        param1.clearSpecialEntries();
        for (ProjectClass v4 : (java.util.List<ProjectClass>)v2) {
            String v5 = v4.getName();
            List<? extends PatternMatcher<? extends AnnotatedJavaType>> v6 = v4.getEntries();
            for (PatternMatcher<? extends AnnotatedJavaType> patternMatcher : v6) {
                if (!(patternMatcher instanceof JavaTypeProperty)) continue;
                JavaTypeProperty v9 = (JavaTypeProperty)patternMatcher;
                String v10 = v9.getName();
                String v11 = v9.getSignature();
                PrimitiveTypeReference v12 = new PrimitiveTypeReference(v5, v10, v11);
                param1.addSpecialEntry(v12);
            }
        }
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
        param1.setModified(true);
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

    private static class RemovalTransferHandler
    extends ModelTransferHandler<ProjectClass> {

        @Override
        public ProjectClass importData(Project param1, List<ProjectClass> param2, RuleSpecification param3) {
            return param2 == null || param2.isEmpty() ? null : param2.get(0);
        }
        public RemovalTransferHandler() {
            super(new ProjectTree2.DisplayOptions().setMoveItems(true).setCopyItems(true));
        }

        public ProjectClass createTransferable(Project param1, List<ProjectClass> param2, RuleSpecification param3) {
            ProjectClass v4 = new ProjectClass(param3.getMessage());
            param2.add(v4);
            return v4;
        }

        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[]{RuleCheckDescriptor.CHECK_TYPE};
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
