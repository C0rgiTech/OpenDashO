package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.project.model.BuildContext;
import com.preemptive.dasho.project.model.CheckLocationMethodModel;
import com.preemptive.dasho.project.model.CheckLocationTypeAdapter;
import com.preemptive.dasho.project.model.ChecksModelBuilder;
import com.preemptive.dasho.gui.controls.ClassModelInfo;
import com.preemptive.dasho.gui.controls.ClassTreeNode;
import com.preemptive.dasho.support.text.HtmlDocumentFormatter;
import com.preemptive.dasho.gui.controls.InjectorEditor;
import com.preemptive.dasho.project.model.JavaTypeProperty;
import com.preemptive.dasho.engine.LibraryScanner;
import com.preemptive.dasho.gui.controls.MethodTreeNode;
import com.preemptive.dasho.gui.controls.PackageTreeNode2;
import com.preemptive.dasho.project.model.PatternMatcher;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.RuleCheckDescriptor;
import com.preemptive.dasho.project.rules.RuleFilter;
import com.preemptive.dasho.gui.controls.RuleFilteringVisitor;
import com.preemptive.dasho.gui.controls.RuleTreeNode;
import com.preemptive.dasho.gui.controls.ShelfTreeCellEditor;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.gui.controls.TreeNodeFactory;
import com.preemptive.dasho.gui.controls.UiMetrics;
import com.preemptive.dasho.dox.model.JavaType;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.border.MatteBorder;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeSelectionModel;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

public class AdvancedRuleDialog
extends OkCancelDialog
implements TreeSelectionListener,
KeyListener {
    private static final HtmlDocumentFormatter MESSAGES = new HtmlDocumentFormatter();
    private final InjectorEditor injectorEditor;
    private final RuleFilteringVisitor ruleTree;
    private ChecksModelBuilder rules;
    private RuleTreeNode selectedNode;
    private List<RuleTreeNode> selectedNodes;
    private boolean hasExistingRule = false;
    private boolean creatingRule;
    private CheckLocationTypeAdapter rule;
    private JCheckBox ruleCheckBox;
    private JLabel ruleSummaryLabel;
    private boolean modified = false;
    private final LibraryScanner librarySet;
    private final Action editRuleAction = ResourceBundleHelper.localizeAction("CheckDialog.RuleAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            List v2;
            if (AdvancedRuleDialog.this.rule == null) {
                AdvancedRuleDialog advancedRuleDialog = AdvancedRuleDialog.this;
                AdvancedRuleDialog.accessSetRule(advancedRuleDialog, advancedRuleDialog.rules.createLocationModel("", "", true));
            }
            JavaTypeProperty<? extends JavaType> v3 = (v2 = AdvancedRuleDialog.this.rule.getAnnotations()).size() > 0 ? (JavaTypeProperty<? extends JavaType>)v2.get(0) : AdvancedRuleDialog.this.rule.createMethod("", "", "", "");
            ClassMethodMatchingDialog v4 = new ClassMethodMatchingDialog((Frame)AdvancedRuleDialog.this.getParent(), AdvancedRuleDialog.this.rule, v3);
            v4.setVisible(true);
            if (v4.isChanged() || param1 == null && !v4.isAccepted()) {
                AdvancedRuleDialog.this.rule.setStripChecks(v4.isRegexMode());
                AdvancedRuleDialog.this.rule.setModifierText(v4.getClassModifiers());
                AdvancedRuleDialog.this.rule.setName(v4.getClassName());
                v3.setModifiers(v4.getMethodModifiers());
                v3.setName(v4.getMethodName());
                v3.setSignature(v4.getMethodSignature());
                AdvancedRuleDialog.accessSetModified(AdvancedRuleDialog.this, true);
                ArrayList<CheckLocationTypeAdapter> v5 = new ArrayList<CheckLocationTypeAdapter>();
                v5.add(AdvancedRuleDialog.this.rule);
                AdvancedRuleDialog.this.displayRules(v5);
                AdvancedRuleDialog.this.updateRuleDisplay();
            }
            if (v4.isAccepted() && param1 == null) {
                AdvancedRuleDialog.accessSetRule(AdvancedRuleDialog.this, null);
                AdvancedRuleDialog.accessSetCreatingRule(AdvancedRuleDialog.this, false);
                AdvancedRuleDialog.this.ruleCheckBox.setSelected(false);
            }
        }
    });
    private final Action okAction = new AbstractAction(ResourceBundleHelper.getVersion()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AdvancedRuleDialog.this.applyChanges();
            AdvancedRuleDialog.this.setVisible(false);
            AdvancedRuleDialog.this.dispose();
        }
    };
    private final Action ruleCheckBoxAction = new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AdvancedRuleDialog advancedRuleDialog = AdvancedRuleDialog.this;
            AdvancedRuleDialog.accessSetCreatingRule(advancedRuleDialog, advancedRuleDialog.ruleCheckBox.isSelected());
            if (AdvancedRuleDialog.this.creatingRule) {
                if (AdvancedRuleDialog.this.rule == null) {
                    List v2 = AdvancedRuleDialog.this.ruleTree.getSelectedNodes();
                    if (v2.size() > 1) {
                        if (JOptionPane.showConfirmDialog(AdvancedRuleDialog.this, "Creating a rule will replace your current selections.", "Create Advanced Rule?", 2) != 0) {
                            AdvancedRuleDialog.this.ruleCheckBox.setSelected(false);
                            AdvancedRuleDialog.accessSetCreatingRule(AdvancedRuleDialog.this, false);
                            return;
                        }
                        AdvancedRuleDialog advancedRuleDialog2 = AdvancedRuleDialog.this;
                        AdvancedRuleDialog.accessSetRule(advancedRuleDialog2, advancedRuleDialog2.rules.createLocationModel("", "", true));
                    } else if (v2.size() == 1) {
                        CheckLocationTypeAdapter v3 = AdvancedRuleDialog.this.buildRuleFromSelection(v2);
                        List v4 = v3.getAnnotations();
                        AdvancedRuleDialog advancedRuleDialog3 = AdvancedRuleDialog.this;
                        AdvancedRuleDialog.accessSetRule(advancedRuleDialog3, advancedRuleDialog3.rules.createLocationModel(v3.getModifierText(), Pattern.quote(v3.getName()), true));
                        if (v4.size() == 1) {
                            JavaTypeProperty v5 = (JavaTypeProperty)v4.get(0);
                            AdvancedRuleDialog.this.rule.createMethod(v5.getCurrentName(), v5.getModifierText(), Pattern.quote(v5.getName()), Pattern.quote(v5.getSignature()));
                        } else {
                            AdvancedRuleDialog.this.rule.createMethod("", "", "", "");
                        }
                    } else {
                        AdvancedRuleDialog advancedRuleDialog4 = AdvancedRuleDialog.this;
                        AdvancedRuleDialog.accessSetRule(advancedRuleDialog4, advancedRuleDialog4.rules.createLocationModel("", "", true));
                    }
                    AdvancedRuleDialog.this.editRuleAction.actionPerformed(null);
                }
            } else {
                AdvancedRuleDialog.accessSetModified(AdvancedRuleDialog.this, true);
                AdvancedRuleDialog.accessSetRule(AdvancedRuleDialog.this, null);
                AdvancedRuleDialog.this.updateRuleDisplay();
                AdvancedRuleDialog.this.ruleTree.grabFocus();
            }
        }
    };

    public AdvancedRuleDialog(Frame param1, LibraryScanner param2, InjectorEditor param3, boolean param4, ChecksModelBuilder param5) {
        super(param1, ResourceBundleHelper.getString("CheckDialog" + (param4 ? ".Add" : ".Edit")) + " " + ResourceBundleHelper.getString(param3.getEditorTitle() + ".title"), true);
        this.injectorEditor = param3;
        this.ruleTree = new RuleFilteringVisitor(new RuleFilter(true, false, false, true){

            @Override
            public boolean includeClass(ClassModelInfo param1) {
                return super.includeClass(param1) && !param1.isAnnotation() && !param1.isInterface();
            }

            @Override
            public boolean accept(RuleCheckDescriptor param1) {
                return super.accept(param1) && !param1.isEnabled() && !param1.isAbstract() && !param1.isNative();
            }
        });
        this.librarySet = param2;
        this.ruleTree.visit(param2);
        this.ruleTree.setCellRenderer(new ShelfPanel(this.getParent(), param3.getRuleModel().getDisplayName()));
        this.ruleTree.setCellEditor(new ShelfTreeCellEditor(this.getParent(), param3.getRuleModel().getDisplayName()));
        DefaultTreeSelectionModel v6 = new DefaultTreeSelectionModel();
        v6.setSelectionMode(1);
        this.ruleTree.setSelectionModel(v6);
        this.rules = param5;
        this.ruleTree.addKeyListener(this);
        this.ruleTree.addTreeSelectionListener(this);
        ResourceBundleHelper.localizeAction(param3.getEditorTitle() + ".OKAction", this.okAction);
        this.addWindowListener(new WindowAdapter(){

            @Override
            public void windowClosing(WindowEvent param1) {
                AdvancedRuleDialog.this.applyChanges();
            }
        });
    }

    @Override
    public Action getOkAction() {
        return this.okAction;
    }

    @Override
    public void setVisible(boolean param1) {
        if (param1) {
            this.create();
            this.loadRule();
            this.setMinimumSize(new Dimension(925, 550));
            this.setPreferredSize(new Dimension(925, 550));
            this.pack();
            this.setLocationRelativeTo(this.getParent());
            this.okButton.grabFocus();
        }
        super.setVisible(param1);
    }

    @Override
    public void initializeContent(BuilderPanel param1) {
        param1.getPrimaryComponent().addItem(190, true).addSpannedComponent(this.injectorEditor.buildDescription(), 1, true, false);
        BuilderPanel v2 = new BuilderPanel();
        v2.getPrimaryComponent().addComponentSpanned(new JLabel("<html><h3>Locations</h3></html>"));
        JScrollPane v3 = new JScrollPane();
        v3.setHorizontalScrollBarPolicy(30);
        v3.setVerticalScrollBarPolicy(20);
        v3.getViewport().add(this.ruleTree);
        v2.getPrimaryComponent().addItem(190, true).addComponentSpanned(v3);
        this.ruleSummaryLabel = HelpContentView.createMenuItem("");
        BuilderPanel v4 = new BuilderPanel();
        this.ruleCheckBox = HelpContentView.createActionButton("RuleCB", this.ruleCheckBoxAction);
        v4.getPrimaryComponent().addComponentSpanned(this.ruleCheckBox);
        v4.getPrimaryComponent().addComponentSpanned(this.ruleSummaryLabel);
        v4.getPrimaryComponent().newRow().newRow().addComponentSpanned(HelpContentView.isTableEditable("EditRule", this.editRuleAction));
        v4.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        v2.getPrimaryComponent().addComponentSpanned(v4);
        param1.getSecondaryComponent().addSpannedComponent(v2, 1, false, true);
        ResourceBundleHelper.localizeComponent("CheckDialog", this);
        param1.setBorder(new MatteBorder(0, 0, 1, 0, Color.black));
    }

    private final void applyChanges() {
        ArrayList<CheckLocationTypeAdapter> v1 = new ArrayList<CheckLocationTypeAdapter>();
        BuildContext v2 = this.injectorEditor.getRuleModel();
        if (this.creatingRule) {
            this.rule.setCheckList(v2);
            v1.add(this.rule);
            TaskProgressReporter.onRuleApplied(v2, true);
        } else {
            Object v8;
            RuleTreeNode v7;
            java.util.Iterator v62;
            List v3 = this.ruleTree.getSelectedNodes();
            if (!this.hasExistingRule && this.selectedNodes.size() == v3.size() && this.selectedNodes.containsAll(v3)) {
                return;
            }
            this.modified = true;
            if (v3.size() > 1) {
                TaskProgressReporter.onRuleApplied(v2, false);
            }
            HashMap<RuleTreeNode, ArrayList<Object>> v4 = new HashMap<RuleTreeNode, ArrayList<Object>>();
            for (Object v61 : v3) {
                v7 = (RuleTreeNode)((DefaultMutableTreeNode)v61).getParent();
                v8 = (ArrayList<Object>)v4.get(v7);
                if (v8 == null) {
                    v8 = new ArrayList<Object>();
                    v4.put(v7, (ArrayList<Object>)v8);
                }
                ((java.util.ArrayList<Object>)v8).add(v61);
            }
            ArrayList v5 = new ArrayList(v4.keySet());
            Collections.sort(v5);
            v62 = v5.iterator();
            while (v62.hasNext()) {
                v7 = (RuleTreeNode)v62.next();
                v8 = this.buildRuleFromSelection((List)v4.get(v7));
                if (v8 == null) continue;
                v1.add((CheckLocationTypeAdapter)v8);
            }
        }
        v2.setSourceFiles(v1);
    }

    private final void loadRule() {
        List<CheckLocationTypeAdapter> v1 = this.injectorEditor.getRuleModel().getSourceFiles();
        this.hasExistingRule = false;
        this.resetTree();
        if (v1 != null && !v1.isEmpty()) {
            if (v1.size() == 1) {
                CheckLocationTypeAdapter v2 = v1.get(0);
                this.hasExistingRule = v2.isInterface() || v2.hasPattern();
                List v3 = v2.getAnnotations();
                if (v3.size() == 1) {
                    JavaTypeProperty v4 = (JavaTypeProperty)v3.get(0);
                    boolean bl = this.hasExistingRule = this.hasExistingRule || v4.hasPattern() || v4.isEnabled();
                }
                if (this.hasExistingRule) {
                    this.creatingRule = true;
                    this.rule = v1.get(0);
                }
            }
            this.selectedNodes = this.displayRules(v1);
        } else {
            RuleTreeNode v2 = (RuleTreeNode)this.ruleTree.getModel().getRoot();
            int v3 = v2.getChildCount();
            for (int v4 = v3 - 1; v4 >= 0; v4 += -1) {
                RuleFilteringVisitor ruleFilteringVisitor = this.ruleTree;
                ruleFilteringVisitor.expandPath(ruleFilteringVisitor.getPathForRow(v4));
            }
            this.selectedNodes = new ArrayList<RuleTreeNode>();
        }
        this.ruleCheckBox.setSelected(this.creatingRule);
        this.updateRuleDisplay();
    }

    private final List<RuleTreeNode> displayRules(List<CheckLocationTypeAdapter> param1) {
        this.ruleTree.visitFiltered(this.librarySet, this.creatingRule ? null : param1);
        this.resetTree();
        List<RuleTreeNode> v2 = new ArrayList<RuleTreeNode>();
        RuleTreeNode v3 = (RuleTreeNode)this.ruleTree.getModel().getRoot();
        if (!this.creatingRule) {
            for (CheckLocationTypeAdapter checkLocationTypeAdapter : param1) {
                RuleTreeNode v6 = this.findRuleNode(v3, checkLocationTypeAdapter);
                if (v6 == null) continue;
                List<? extends PatternMatcher<? extends JavaType>> v7 = checkLocationTypeAdapter.getEntries();
                for (PatternMatcher<? extends JavaType> patternMatcher : v7) {
                    RuleTreeNode v11;
                    CheckLocationMethodModel v10 = (CheckLocationMethodModel)patternMatcher;
                    RuleTreeNode ruleTreeNode = v11 = v10 == null ? v6 : this.findTypeNode(v6, v10);
                    if (v11 == null) continue;
                    v2.add(v11);
                    v11.setSelectedWithParents(true);
                }
            }
        } else if (this.isRuleValid()) {
            this.collapseNode(v3);
            v2 = this.ruleTree.getSelectedNodes();
        }
        if (!v2.isEmpty()) {
            for (RuleTreeNode ruleTreeNode : v2) {
                this.ruleTree.expandPath(new TreePath(((RuleTreeNode)ruleTreeNode.getParent()).getPath()));
            }
            this.ruleTree.toggleExpansion();
        }
        this.updateRuleDisplay();
        return v2;
    }

    private final boolean isRuleValid() {
        if (this.rule == null) {
            return false;
        }
        if (!this.rule.isInterface()) {
            return true;
        }
        try {
            this.rule.getPattern();
            List v1 = this.rule.getAnnotations();
            if (v1.size() != 1) {
                return false;
            }
            JavaTypeProperty v2 = (JavaTypeProperty)v1.get(0);
            v2.compilePattern(true);
            v2.compilePattern2(true);
            return true;
        }
        catch (PatternSyntaxException v1) {
            JOptionPane.showMessageDialog(this.getParent(), "The defined expression is not valid: " + v1.getMessage(), "Invalid Regular Expression", 0);
            return false;
        }
    }

    private final void updateRuleDisplay() {
        if (this.creatingRule) {
            this.ruleTree.setEditable(false);
            this.ruleSummaryLabel.setText(MESSAGES.formatClass(this.rule));
            this.ruleSummaryLabel.setToolTipText(MESSAGES.formatMember(this.rule));
        } else {
            this.ruleTree.setEditable(true);
            this.ruleSummaryLabel.setText("(No rule defined)");
            this.ruleSummaryLabel.setToolTipText("");
        }
        this.editRuleAction.setEnabled(this.creatingRule);
        this.ruleTree.repaint();
    }

    private final RuleTreeNode findRuleNode(RuleTreeNode param1, CheckLocationTypeAdapter param2) {
        String[] v3 = param2.getSignatureName().split("\\.");
        return this.findOrCreatePackageNode(param1, param2, v3, 0);
    }

    private final RuleTreeNode findOrCreatePackageNode(RuleTreeNode param1, CheckLocationTypeAdapter param2, String[] param3, int param4) {
        Enumeration<TreeNode> v5 = param1.children();
        while (v5.hasMoreElements()) {
            boolean v72;
            RuleTreeNode v6 = (RuleTreeNode)v5.nextElement();
            if (v6 instanceof PackageTreeNode2 || v6 instanceof TreeNodeFactory && ((TreeNodeFactory)v6).getMethodDescriptor().equals("package")) {
                v72 = false;
                int v8 = param4;
                if (this.isSelectableNode(v6) && param2.getSignatureName().isEmpty()) {
                    v72 = true;
                    ++v8;
                } else {
                    int v92 = this.matchPackagePrefix(param3, param4, v6);
                    if (v92 >= 0) {
                        v72 = true;
                        v8 += v92;
                    }
                }
                RuleTreeNode v10;
                if (!v72 || (v10 = this.findOrCreatePackageNode(v6, param2, param3, v8)) == null) continue;
                return v10;
            }
            if (param4 != param3.length || !(v6 instanceof ClassTreeNode) && (!(v6 instanceof TreeNodeFactory) || !((TreeNodeFactory)v6).getMethodDescriptor().equals("class"))) continue;
            if (v6 instanceof ClassTreeNode && v6.matchesNamePattern(null, param2.getName())) {
                return v6;
            }
            if (!(v6 instanceof TreeNodeFactory) || !((TreeNodeFactory)v6).getMethodDescriptor().equals("class") || !((TreeNodeFactory)v6).getClassName().equals(param2.getName())) continue;
            return v6;
        }
        return null;
    }

    private final boolean isSelectableNode(RuleTreeNode param1) {
        if (param1 instanceof PackageTreeNode2) {
            return ((PackageTreeNode2)param1).isDefaultPackage();
        }
        if (param1 instanceof TreeNodeFactory) {
            TreeNodeFactory v2 = (TreeNodeFactory)param1;
            return v2.getMethodDescriptor().equals("package") && v2.getClassName().equals("(default package)");
        }
        return false;
    }

    private final int matchPackagePrefix(String[] param1, int param2, RuleTreeNode param3) {
        String[] v4 = param3.toString().split("\\.");
        if (v4.length > param1.length - param2) {
            return -1;
        }
        for (int v5 = 0; v5 < v4.length; ++v5) {
            if (param1[v5 + param2].equals(v4[v5])) continue;
            return -1;
        }
        return v4.length;
    }

    public final RuleTreeNode findTypeNode(RuleTreeNode param1, CheckLocationMethodModel param2) {
        Enumeration<TreeNode> v3 = param1.children();
        while (v3.hasMoreElements()) {
            RuleTreeNode v5;
            RuleTreeNode v4 = (RuleTreeNode)v3.nextElement();
            if (v4 instanceof MethodTreeNode) {
                v5 = (MethodTreeNode)v4;
                if (!v5.matchesNamePattern(null, param2.getName()) || !((MethodTreeNode)v5).matchesPattern(null, param2.getSignature())) continue;
                return v5;
            }
            if (!(v4 instanceof TreeNodeFactory) || !(v5 = (TreeNodeFactory)v4).matchesNamePattern(null, param2.toString()) || !((TreeNodeFactory)v5).getPackageName().equals(param2.getSignature())) continue;
            return v4;
        }
        return null;
    }

    private final void collapseNode(RuleTreeNode param1) {
        Enumeration<TreeNode> v2 = param1.children();
        while (v2.hasMoreElements()) {
            RuleTreeNode v3 = (RuleTreeNode)v2.nextElement();
            if (v3 instanceof PackageTreeNode2) {
                this.collapseNode(v3);
                continue;
            }
            if (!(v3 instanceof ClassTreeNode) || !v3.matches(this.rule.getModifierText()) || !v3.matchesNamePattern(this.rule.getPattern(), this.rule.getName())) continue;
            Enumeration<TreeNode> v4 = v3.children();
            List v5 = this.rule.getAnnotations();
            if (v5.size() != 1) {
                return;
            }
            JavaTypeProperty v6 = (JavaTypeProperty)v5.get(0);
            while (v4.hasMoreElements()) {
                MethodTreeNode v8;
                TreeNode v7 = v4.nextElement();
                if (!(v7 instanceof MethodTreeNode) || !(v8 = (MethodTreeNode)v7).matches(v6.getModifierText()) || !v8.matchesPattern(v6.compilePattern(this.rule.isInterface()), v6.getName()) || !v8.matchesPattern(v6.compilePattern2(this.rule.isInterface()), v6.getSignature())) continue;
                v8.setSelectedWithParents(true);
            }
        }
    }

    private final void resetTree() {
        this.ruleTree.clearSelection();
        this.ruleTree.clearState();
        for (int v1 = this.ruleTree.getRowCount() - 1; v1 >= 0; v1 += -1) {
            this.ruleTree.collapseRow(v1);
        }
        TreeModel v1 = this.ruleTree.getModel();
        var v2 = v1.getRoot();
        TreePath v3 = new TreePath(v2);
        for (int v4 = 0; v4 < v1.getChildCount(v2); ++v4) {
            TreePath v5 = v3.pathByAddingChild(v1.getChild(v2, v4));
            this.ruleTree.expandPath(v5);
        }
    }

    private final CheckLocationTypeAdapter buildRuleFromSelection(List<RuleTreeNode> param1) {
        CheckLocationTypeAdapter v2 = null;
        Collections.sort(param1);
        for (RuleTreeNode v4 : param1) {
            RuleTreeNode v6;
            RuleTreeNode v5;
            if (v4 instanceof MethodTreeNode) {
                v5 = (MethodTreeNode)v4;
                v6 = (RuleTreeNode)v5.getParent();
                if (v2 == null) {
                    v2 = this.rules.createLocationModel("", v6.getDisplayText(), false);
                }
                v2.createMethod("", "", ((MethodTreeNode)v5).getDisplayText(), ((MethodTreeNode)v5).getParameterTypes());
                continue;
            }
            if (!(v4 instanceof TreeNodeFactory)) continue;
            v5 = (TreeNodeFactory)v4;
            v6 = (RuleTreeNode)v5.getParent();
            if (v2 == null) {
                v2 = v6 instanceof TreeNodeFactory ? this.rules.createLocationModel("", ((TreeNodeFactory)v6).getClassName(), false) : this.rules.createLocationModel("", v6.getDisplayText(), false);
            }
            v2.createMethod("", "", ((TreeNodeFactory)v5).getClassName(), ((TreeNodeFactory)v5).getPackageName());
        }
        if (v2 != null) {
            v2.setCheckList(this.injectorEditor.getRuleModel());
        }
        return v2;
    }

    @Override
    public void addRow(JComponent param1, JComponent param2) {
        super.addRow(param1, param2);
        param1.setOpaque(false);
        param2.setOpaque(false);
    }

    @Override
    public void addCenterComponent(JComponent param1) {
        this.okButton.setAction(this.okAction);
        this.okButton.setOpaque(false);
        param1.add(this.okButton);
    }

    @Override
    public int getCloseOperation() {
        return UiMetrics.getLineHeightOf(this);
    }

    @Override
    public void valueChanged(TreeSelectionEvent param1) {
        TreePath v2 = param1.getPath();
        this.selectedNode = v2 != null ? (RuleTreeNode)v2.getLastPathComponent() : null;
    }

    @Override
    public void keyReleased(KeyEvent param1) {
        if (!this.creatingRule && param1.getKeyCode() == 32) {
            boolean v2 = false;
            if (this.selectedNode instanceof MethodTreeNode) {
                v2 = true;
            } else if (this.selectedNode instanceof TreeNodeFactory) {
                boolean bl = v2 = !this.selectedNode.getAllowsChildren();
            }
            if (v2) {
                RuleTreeNode ruleTreeNode = this.selectedNode;
                ruleTreeNode.setSelectedWithParents(!ruleTreeNode.isSelected());
                this.modified = true;
                this.ruleTree.repaint();
            }
        }
    }

    @Override
    public void keyPressed(KeyEvent param1) {
    }

    @Override
    public void keyTyped(KeyEvent param1) {
    }

    public boolean isRuleModified() {
        return this.injectorEditor.buildEditorPanel() || this.modified;
    }

    public static /* synthetic */ CheckLocationTypeAdapter accessSetRule(AdvancedRuleDialog param0, CheckLocationTypeAdapter param1) {
        param0.rule = param1;
        return param1;
    }

    public static /* synthetic */ boolean accessSetModified(AdvancedRuleDialog param0, boolean param1) {
        param0.modified = param1;
        return param1;
    }

    public static /* synthetic */ boolean accessSetCreatingRule(AdvancedRuleDialog param0, boolean param1) {
        param0.creatingRule = param1;
        return param1;
    }

    public static CheckLocationTypeAdapter accessRule(AdvancedRuleDialog inst) {
        return inst.rule;
    }

    public static ChecksModelBuilder accessRules(AdvancedRuleDialog inst) {
        return inst.rules;
    }

    public static JCheckBox accessRuleCheckBox(AdvancedRuleDialog inst) {
        return inst.ruleCheckBox;
    }

    public static boolean accessIsInitialized(AdvancedRuleDialog inst) {
        return inst.creatingRule;
    }

    public static RuleFilteringVisitor accessRuleTree(AdvancedRuleDialog inst) {
        return inst.ruleTree;
    }

    public static Action accessEditRuleAction(AdvancedRuleDialog inst) {
        return inst.editRuleAction;
    }
}
