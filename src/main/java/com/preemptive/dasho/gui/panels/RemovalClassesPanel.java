package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.AbstractModelTreeNode;
import com.preemptive.dasho.gui.controls.AbstractPropertyModel;
import com.preemptive.dasho.project.model.AnnotatedTypeMatchRule;
import com.preemptive.dasho.bytecode.model.AnnotationExpression;
import com.preemptive.dasho.project.rules.AttributeContainer3;
import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.gui.controls.ClassRulePropEditor;
import com.preemptive.dasho.project.model.FieldTypeProperty;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.model.JavaTypeProperty;
import com.preemptive.dasho.gui.controls.ModelTransferHandler;
import com.preemptive.dasho.gui.controls.NameResolvingAdapter;
import com.preemptive.dasho.project.model.PatternMatcher;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.gui.controls.ProjectTree2;
import com.preemptive.dasho.project.rules.PropertyModel;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.project.rules.RuleFilter;
import com.preemptive.dasho.gui.controls.RuleFilteringVisitor;
import com.preemptive.dasho.gui.controls.RuleSpecification;
import com.preemptive.dasho.project.model.SimpleSupertypeClassesType;
import com.preemptive.dasho.project.rules.SupertypeConstraint;
import com.preemptive.dasho.support.text.TextAndEscape;
import com.preemptive.dasho.gui.controls.UiMetrics;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.SupertypeClassesType;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public final class RemovalClassesPanel
extends NameResolvingAdapter<RemovalClassesPanel.RemovalClassesRule> {
    private boolean updating;
    private final ProjectTree2.NodeAction propertiesAction = ResourceBundleHelper.localizeAction("RemovalClasses.PropertiesAction", new ProjectTree2.NodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractModelTreeNode v2 = ((ModelTransferHandler)RemovalClassesPanel.this.ruleTree).createModel();
            ClassNameCellEditor v3 = new ClassNameCellEditor((RuleSpecification)v2);
            v3.addPropertyChangeListener(RemovalClassesPanel.this.getPropertyListener());
            new TextInputDialog(RemovalClassesPanel.this.getMainWindow(), v3).setVisible(true);
            v3.removePropertyChangeListener(RemovalClassesPanel.this.getPropertyListener());
            RemovalClassesPanel.this.showError(v2.toString());
        }

        @Override
        public void acceptNode(AbstractModelTreeNode param1) {
            this.setEnabled(((ModelTransferHandler)RemovalClassesPanel.this.ruleTree).isEnabled() && param1 != null);
        }
    });
    private final PropertyChangeListener projectListener = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            if (!RemovalClassesPanel.this.updating) {
                RemovalClassesPanel.this.reloadModel();
            }
        }
    };

    public RemovalClassesPanel() {
        super(new RuleFilteringVisitor(new RuleFilter(false, false, true, true)), new RemovalClassesModelFactory());
    }

    @Override
    public void initialize() {
        this.showError("RemovalClasses");
        super.initialize();
        this.printMessage("RemovalClasses");
        this.treeEditor.getPrimaryComponent().newItem().addComponentSpanned(new JScrollPane(this.ruleModel)).setColumnSpan(3).addComponentSpanned(this.createContentPanel2()).setColumnSpan(4).finishRow();
        this.dispose();
        this.refresh();
        this.showError(null);
        ResourceBundleHelper.localizeComponent("RemovalClasses", this);
    }

    private final JPanel createContentPanel2() {
        int v1 = UiMetrics.getLineHeightOf(this);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.setOpaque(false);
        v2.add((Component)new JScrollPane(this.ruleTree), new GridBagConstraintsBuilder(0, 0).gridSize(4, 2).expandBoth().fillHorizontal());
        v2.add((Component)RemovalClassesPanel.wrapComponent((JComponent)RemovalClassesPanel.isTableEditable((String)"NewClass", this.popupMenuHandler)), new GridBagConstraintsBuilder(0, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)RemovalClassesPanel.wrapComponent((JComponent)RemovalClassesPanel.isTableEditable((String)"Edit", (Action)this.propertiesAction)), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)RemovalClassesPanel.wrapComponent((JComponent)RemovalClassesPanel.isTableEditable((String)"Delete", (Action)this.addDecorator)), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)RemovalClassesPanel.wrapComponent((JComponent)RemovalClassesPanel.isTableEditable((String)"PreviewAll", (Action)this.popupMenuHandler)), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        return v2;
    }

    @Override
    public void refresh() {
        if (!this.isWrapText()) {
            this.ruleTree.clearSelection();
            this.ruleTree.setEnabled(false);
            this.ruleModel.clearState();
        } else {
            this.ruleTree.setEnabled(true);
        }
    }

    @Override
    public void updateActions() {
        if (!this.dirty) {
            super.updateActions();
        }
    }

    @Override
    public void setVisible(boolean param1) {
        Project v2;
        if (!param1 && (v2 = this.getProject()) != null) {
            this.projectClosed(v2);
        }
        super.setVisible(param1);
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.dirty = true;
            if (param1 == null) {
                this.ruleTree.reload();
            } else {
                param1.addPropertyChangeListener("classRemovalPatterns", this.projectListener);
                this.attachProject(param1);
            }
            this.refresh();
            this.ruleTree.clearSelection();
            return;
        }
        finally {
            this.dirty = false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void projectClosed(Project param1) {
        ArrayList<TextAndEscape> v2 = new ArrayList<TextAndEscape>();
        for (RemovalClassesRule v4 : this.ruleTree.getSelectedNames(param1)) {
            v2.add(new TextAndEscape(v4.getName(), v4.getName()));
        }
        try {
            this.updating = true;
            param1.setEmptyForList4(v2);
            return;
        }
        finally {
            this.updating = false;
        }
    }

    @Override
    public AbstractPropertyModel<? extends AbstractModelTreeNode> createPopupAction(AbstractModelTreeNode param1) {
        if (param1 instanceof RuleSpecification) {
            return new ClassNameCellEditor((RuleSpecification)param1);
        }
        return null;
    }

    private final void reloadModel() {
        this.attachProject(this.getProject());
    }

    private final void attachProject(Project param1) {
        if (param1 != null) {
            ArrayList<RemovalClassesRule> v2 = new ArrayList<RemovalClassesRule>();
            for (TextAndEscape v4 : param1.getGlobalExcludes()) {
                v2.add(new RemovalClassesRule(v4));
            }
            this.ruleTree.setItems(v2);
        }
    }

    @Override
    public ProjectTree2.NodeAction getPropertiesAction() {
        return this.propertiesAction;
    }

    private static final class ClassNameCellEditor
    extends ClassRulePropEditor {
        public ClassNameCellEditor(RuleSpecification param1) {
            super(param1);
        }

        @Override
        public void setPropertyModel(BuilderPanel param1) {
            super.setPropertyModel(param1);
            this.secondaryField.setRegexSelected(true);
            this.secondaryField.setEnabled(false);
        }

        @Override
        public boolean matchesEvent(PropertyModel<RuleSpecification> param1) {
            return super.matchesEvent(param1) && param1.isMultiValued();
        }
    }

    public static class RemovalClassesRule
    extends ClassModel<SimpleSupertypeClassesType> {
        private AttributeContainer3 ruleKind;
        private AnnotationExpression checks;

        private RemovalClassesRule(TextAndEscape param1) {
            super(new SimpleSupertypeClassesType(param1.getEscapedText(), null){

                @Override
                public void setModifiers(String param1) {
                }
            });
            this.checks = new AnnotatedTypeMatchRule((AnnotatedJavaType)this.javaType);
            this.ruleKind = new SupertypeConstraint((SupertypeClassesType)this.javaType);
            this.checks.setPatternText(param1.escapeSource());
        }

        @Override
        public boolean isEnabled() {
            return false;
        }

        @Override
        public List<? extends PatternMatcher<? extends AnnotatedJavaType>> getEntries() {
            return Collections.emptyList();
        }

        @Override
        public AttributeContainer3 getRuleKind() {
            return this.ruleKind;
        }

        @Override
        public boolean isInterface() {
            return true;
        }

        @Override
        public JavaTypeProperty createMethod(String param1, String param2, String param3, String param4) {
            return null;
        }

        @Override
        public FieldTypeProperty createField(String param1, String param2, String param3) {
            return null;
        }

        @Override
        public AnnotationExpression getJavaType() {
            return this.checks;
        }

    }

    private static class RemovalClassesModelFactory
    extends ModelTransferHandler<RemovalClassesRule> {
        public RemovalClassesModelFactory() {
            super(new ProjectTree2.DisplayOptions().setMoveItems(true).setIncludeItems(true));
            HelpContentView.contentLock = true;
        }

        @Override
        public RemovalClassesRule importData(Project param1, List<RemovalClassesRule> param2, RuleSpecification param3) {
            return this.createRule(param1, param2, param3);
        }

        public RemovalClassesRule createRule(Project param1, List<RemovalClassesRule> param2, RuleSpecification param3) {
            RemovalClassesRule v4 = new RemovalClassesRule(new TextAndEscape(param3.getMessage(), param3.getMessage()));
            param2.add(v4);
            return v4;
        }
    }

    public static ProjectTree2 accessRuleTree(RemovalClassesPanel inst) {
        return inst.ruleTree;
    }

    public static boolean accessUpdating(RemovalClassesPanel inst) {
        return inst.updating;
    }
}
