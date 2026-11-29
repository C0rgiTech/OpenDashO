package com.preemptive.dasho.gui.panels;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.gui.controls.AbstractModelTreeNode;
import com.preemptive.dasho.gui.controls.AbstractPropertyModel;
import com.preemptive.dasho.gui.controls.AbstractRuleEditor;
import com.preemptive.dasho.gui.controls.AnnotationTreeNode;
import com.preemptive.dasho.gui.controls.ClassRulePropEditor;
import com.preemptive.dasho.gui.controls.ClassTreeNode;
import com.preemptive.dasho.gui.controls.DoubleClickMouseListener;
import com.preemptive.dasho.gui.controls.FieldRulePropertyEditor;
import com.preemptive.dasho.gui.controls.FilterExpressionNode;
import com.preemptive.dasho.gui.controls.InfoItem;
import com.preemptive.dasho.gui.controls.InfoItemTreeNode;
import com.preemptive.dasho.gui.controls.ItemRulePropEditor;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.gui.controls.MethodRulePropEditor;
import com.preemptive.dasho.gui.controls.MethodTreeNode;
import com.preemptive.dasho.gui.controls.MethodTreeNode2;
import com.preemptive.dasho.gui.controls.ModuleTreeNode;
import com.preemptive.dasho.gui.controls.PackageTreeNode2;
import com.preemptive.dasho.project.rules.PatternSpec;
import com.preemptive.dasho.gui.controls.PopupMenuMouseListener;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ProjectTree;
import com.preemptive.dasho.gui.controls.ProjectTree2;
import com.preemptive.dasho.gui.controls.RegexFilterItem;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.RuleSpecification;
import com.preemptive.dasho.gui.controls.RuleTreeNode;
import com.preemptive.dasho.gui.controls.SimplePatternNode;
import com.preemptive.dasho.bytecode.analysis.SupertypeResolver;
import com.preemptive.dasho.gui.controls.TreeViewAction;
import com.preemptive.dasho.gui.controls.UiMetrics;
import com.preemptive.dasho.support.collections.ValueConsumer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeListener;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import javax.swing.Action;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreeNode;

public abstract class AbstractRuleTreeView<T, TRuleTree extends ProjectTree2>
extends HelpContentView
implements ValueConsumer<T>,
ProjectListener {
    public boolean dirty;
    public JMenuItem openItem;
    public JMenuItem deleteItem;
    public JMenuItem editItem;
    public JMenuItem addClassItem;
    public JMenuItem addMethodItem;
    public JMenuItem addFieldItem;
    public JMenuItem renameItem;
    public JMenuItem copyItem;
    public JMenuItem pasteItem;
    public JMenuItem moveItem;
    private final JPopupMenu popupMenu = new JPopupMenu();
    public final ProjectTree<T> ruleModel;
    public final TRuleTree ruleTree;
    public final ProjectTree2.NodeAction treeMenuHandler = new ProjectTree2.NodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractRuleTreeView.this.ruleModel.clearState();
            this.acceptNode(null);
        }

        @Override
        public void acceptNode(AbstractModelTreeNode param1) {
            this.setEnabled(((Component)AbstractRuleTreeView.this.ruleTree).isEnabled() && !AbstractRuleTreeView.this.ruleModel.areAllNodesExpanded() && AbstractRuleTreeView.this.ruleModel.isStateValid());
        }
    };
    public final ProjectTree2.NodeAction popupMenuHandler = new ProjectTree2.NodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractRuleTreeView.this.reload();
        }

        @Override
        public void acceptNode(AbstractModelTreeNode param1) {
            this.setEnabled(((Component)AbstractRuleTreeView.this.ruleTree).isEnabled() && !((ProjectTree2)AbstractRuleTreeView.this.ruleTree).hasSelection() && !AbstractRuleTreeView.this.ruleModel.areAllNodesExpanded());
        }
    };
    public final ProjectTree2.NodeAction toolbarMenuHandler = new ProjectTree2.NodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractModelTreeNode v2;
            for (v2 = ((ProjectTree2)AbstractRuleTreeView.this.ruleTree).createModel(); v2 != null && !(v2 instanceof RegexFilterItem); v2 = (AbstractModelTreeNode)v2.getParent()) {
            }
            if (v2 != null) {
                AbstractRuleTreeView.this.runLongOperation((RegexFilterItem)v2);
            }
        }

        @Override
        public void acceptNode(AbstractModelTreeNode param1) {
            this.setEnabled(((Component)AbstractRuleTreeView.this.ruleTree).isEnabled() && param1 != null && !AbstractRuleTreeView.this.ruleModel.areAllNodesExpanded());
        }
    };
    public final ProjectTree.TreeNodeAction renameDecorator = new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractRuleTreeView.this.clearContent();
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(true);
        }
    };
    public final ProjectTree.TreeNodeAction removeDecorator = new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractRuleTreeView abstractRuleTreeView = AbstractRuleTreeView.this;
            abstractRuleTreeView.getClassModel((ModuleTreeNode)abstractRuleTreeView.getRuleTree(), ((ProjectTree2)AbstractRuleTreeView.this.ruleTree).onAction(param1));
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(((Component)AbstractRuleTreeView.this.ruleTree).isEnabled() && param1 instanceof ModuleTreeNode && !((ModuleTreeNode)param1).isDefaultModule());
        }
    };
    public final ProjectTree.TreeNodeAction editDecorator = new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractRuleTreeView abstractRuleTreeView = AbstractRuleTreeView.this;
            abstractRuleTreeView.getMethodModel((PackageTreeNode2)abstractRuleTreeView.getRuleTree(), ((ProjectTree2)AbstractRuleTreeView.this.ruleTree).onAction(param1));
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(((Component)AbstractRuleTreeView.this.ruleTree).isEnabled() && param1 instanceof PackageTreeNode2 && !((PackageTreeNode2)param1).isDefaultPackage());
        }
    };
    public final ProjectTree.TreeNodeAction addDecorator = new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractRuleTreeView abstractRuleTreeView = AbstractRuleTreeView.this;
            abstractRuleTreeView.getFieldModel((ClassTreeNode)abstractRuleTreeView.getRuleTree(), ((ProjectTree2)AbstractRuleTreeView.this.ruleTree).onAction(param1));
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(((Component)AbstractRuleTreeView.this.ruleTree).isEnabled() && param1 instanceof ClassTreeNode);
        }
    };
    public final ProjectTree.TreeNodeAction copyDecorator = new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractRuleTreeView abstractRuleTreeView = AbstractRuleTreeView.this;
            abstractRuleTreeView.getSupertypeModel((MethodTreeNode)abstractRuleTreeView.getRuleTree(), ((ProjectTree2)AbstractRuleTreeView.this.ruleTree).onAction(param1));
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(((Component)AbstractRuleTreeView.this.ruleTree).isEnabled() && param1 instanceof MethodTreeNode);
        }
    };
    public final ProjectTree.TreeNodeAction pasteDecorator = new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractRuleTreeView abstractRuleTreeView = AbstractRuleTreeView.this;
            abstractRuleTreeView.getCheckModel((MethodTreeNode2)abstractRuleTreeView.getRuleTree(), ((ProjectTree2)AbstractRuleTreeView.this.ruleTree).onAction(param1));
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(((Component)AbstractRuleTreeView.this.ruleTree).isEnabled() && param1 instanceof MethodTreeNode2);
        }
    };
    public final ProjectTree.TreeNodeAction moveDecorator = new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractRuleTreeView abstractRuleTreeView = AbstractRuleTreeView.this;
            abstractRuleTreeView.getPathModel((InfoItemTreeNode)abstractRuleTreeView.getRuleTree(), ((ProjectTree2)AbstractRuleTreeView.this.ruleTree).onAction(param1));
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(((Component)AbstractRuleTreeView.this.ruleTree).isEnabled() && param1 instanceof InfoItemTreeNode);
        }
    };
    public final ProjectTree.TreeNodeAction selectDecorator = new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            boolean v2 = ((ProjectTree2)AbstractRuleTreeView.this.ruleTree).onAction(param1);
            AbstractRuleEditor v3 = null;
            AnnotationTreeNode v4 = (AnnotationTreeNode)AbstractRuleTreeView.this.getRuleTree();
            TreeNode v5 = v4.getParent();
            if (v5 instanceof ClassTreeNode) {
                v3 = AbstractRuleTreeView.this.getFieldModel((ClassTreeNode)v5, v2);
            } else if (v5 instanceof MethodTreeNode) {
                v3 = AbstractRuleTreeView.this.getSupertypeModel((MethodTreeNode)v5, v2);
            } else if (v5 instanceof MethodTreeNode2) {
                v3 = AbstractRuleTreeView.this.getCheckModel((MethodTreeNode2)v5, v2);
            }
            if (v3 != null && v3.getMessage().isEmpty()) {
                String v6 = v4.toString();
                if (v2) {
                    v6 = v6.replace(".", "\\.");
                }
                v3.setMessage(v6);
                SwingUtilities.invokeLater(() -> AbstractRuleTreeView.this.createMenuItems());
            }
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(((Component)AbstractRuleTreeView.this.ruleTree).isEnabled() && param1 instanceof AnnotationTreeNode);
        }
    };
    private final PropertyChangeListener propertyListener = param1 -> this.updateActions();
    public final ProjectTree2.NodeAction contextMenuHandler = ResourceBundleHelper.localizeAction("RuleEditor.PropertiesAction", new ProjectTree2.NodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AbstractModelTreeNode v2 = ((ProjectTree2)AbstractRuleTreeView.this.ruleTree).createModel();
            AbstractPropertyModel<? extends AbstractModelTreeNode> v3 = AbstractRuleTreeView.this.createPopupAction(v2);
            if (v3 != null) {
                v3.addPropertyChangeListener(AbstractRuleTreeView.this.propertyListener);
                new TextInputDialog(AbstractRuleTreeView.this.getMainWindow(), v3).setVisible(true);
                v3.removePropertyChangeListener(AbstractRuleTreeView.this.propertyListener);
            }
            AbstractRuleTreeView.this.handleContextMenu(v2);
        }

        @Override
        public void acceptNode(AbstractModelTreeNode param1) {
            this.setEnabled(((Component)AbstractRuleTreeView.this.ruleTree).isEnabled() && param1 != null);
        }
    });
    public final BuilderPanel treeEditor = new BuilderPanel(){
        {
            this.setOpaque(false);
            this.configureStretch(false, false);
            this.setHorizontalLayout(false);
            this.setVerticalLayout(false);
        }
    };
    private T cachedNode;

    public AbstractRuleTreeView(ProjectTree<T> param12, TRuleTree param22) {
        super(new BorderLayout());
        this.ruleModel = param12;
        this.ruleTree = param22;
        ((ProjectTree2)param22).exportTo(this);
        param12.addTreeSelectionListener(param1 -> this.addListeners());
        ((Container)param22).addPropertyChangeListener("RuleTree", param1 -> {
            if (!this.dirty) {
                this.updateActions();
            }
        });
        ((JTree)param22).addTreeSelectionListener(param2 -> {
            this.handleContextMenu(param22.createModel());
            this.createPopupMenu();
        });
        ((Component)param22).addMouseListener(new DoubleClickMouseListener(){

            @Override
            public void mouseClicked(MouseEvent param1) {
                if (this.isDoubleClick(param1)) {
                    AbstractRuleTreeView.this.contextMenuHandler.actionPerformed(null);
                }
            }
        });
        ((Component)param22).addKeyListener(new KeyAdapter(){

            @Override
            public void keyPressed(KeyEvent param1) {
                if (10 == param1.getKeyCode()) {
                    AbstractRuleTreeView.this.contextMenuHandler.actionPerformed(null);
                }
            }
        });
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.treeEditor.setGap(v1);
        this.treeEditor.setBorder(new EmptyBorder(0, v1, v1, v1));
        this.add((Component)this.treeEditor, "Center");
    }

    public void showError(String param1) {
        ((ProjectTree2)this.ruleTree).addItemPath(param1);
        this.openItem = (JMenuItem)this.createMenuItem(param1, "CreateModuleRule", new JMenuItem(this.createAction(param1, ".CreateModuleRuleAction", this.removeDecorator)));
        this.deleteItem = (JMenuItem)this.createMenuItem(param1, "CreatePackageRule", new JMenuItem(this.createAction(param1, ".CreatePackageRuleAction", this.editDecorator)));
        this.editItem = (JMenuItem)this.createMenuItem(param1, "CreateClassRule", new JMenuItem(this.createAction(param1, ".CreateClassRuleAction", this.addDecorator)));
        this.addClassItem = (JMenuItem)this.createMenuItem(param1, "CreateAnnotationRule", new JMenuItem(this.createAction(param1, ".CreateAnnotationRuleAction", this.selectDecorator)));
        this.addMethodItem = (JMenuItem)this.createMenuItem(param1, "CreateMethodRule", new JMenuItem(this.createAction(param1, ".CreateMethodRuleAction", this.copyDecorator)));
        this.addFieldItem = (JMenuItem)this.createMenuItem(param1, "CreateFieldRule", new JMenuItem(this.createAction(param1, ".CreateFieldRuleAction", this.pasteDecorator)));
        this.renameItem = (JMenuItem)this.createMenuItem(param1, "CreateItemRule", new JMenuItem(this.createAction(param1, ".CreateItemRuleAction", this.moveDecorator)));
        this.copyItem = (JMenuItem)this.createMenuItem(param1, "PreviewAll", new JMenuItem(this.createAction(param1, ".PreviewAllAction", this.popupMenuHandler)));
        this.pasteItem = (JMenuItem)this.createMenuItem(param1, "ClearPreview", new JMenuItem(this.createAction(param1, ".ClearPreviewAction", this.treeMenuHandler)));
        this.moveItem = (JMenuItem)this.createMenuItem(param1, "RefreshList", new JMenuItem(this.createAction(param1, ".RefreshListAction", this.renameDecorator)));
        this.createAction(param1, ".PreviewAction", this.toolbarMenuHandler);
    }

    private final Action createAction(String param1, String param2, Action param3) {
        return ResourceBundleHelper.localizeAction(param1 + param2, ResourceBundleHelper.localizeAction("RuleEditor" + param2, param3));
    }

    private final Component createMenuItem(String param1, String param2, Component param3) {
        param3.setName(param2);
        return ResourceBundleHelper.localizeComponent(param1, ResourceBundleHelper.localizeComponent("RuleEditor", param3));
    }

    public void printMessage(String param1) {
        int v2 = UiMetrics.getLineHeightOf(this);
        JTextArea v3 = new JTextArea(param1, v2, v2);
        v3.setLineWrap(true);
        v3.setWrapStyleWord(true);
        this.add((Component)new JScrollPane(v3), "North");
    }

    public void handleContextMenu(AbstractModelTreeNode param1) {
        try {
            this.dirty = true;
            this.refresh();
            return;
        }
        finally {
            this.dirty = false;
        }
    }

    private static String getClassRuleText(ModuleTreeNode param0, boolean param1) {
        if (param1) {
            return ProjectTree2.getItemName(param0.getDisplayText() + ".") + ".**";
        }
        return param0.getDisplayText() + ".**";
    }

    private static String getMethodRuleText(PackageTreeNode2 param0, boolean param1) {
        if (param1) {
            return ProjectTree2.getItemName(param0.getDisplayText() + ".") + ".**";
        }
        return param0.getDisplayText() + ".**";
    }

    public RuleSpecification getClassModel(ModuleTreeNode param1, boolean param2) {
        RuleSpecification v3 = null;
        if (param1 != null) {
            String v4 = AbstractRuleTreeView.getClassRuleText(param1, param2);
            v3 = ((ProjectTree2)this.ruleTree).lookupNode(v4, param2);
            if (v3 == null) {
                v3 = ((ProjectTree2)this.ruleTree).createNode(v4, param2);
            }
            ((ProjectTree2)this.ruleTree).setModel(v3);
        }
        return v3;
    }

    public RuleSpecification getMethodModel(PackageTreeNode2 param1, boolean param2) {
        RuleSpecification v3 = null;
        if (param1 != null) {
            String v4 = AbstractRuleTreeView.getMethodRuleText(param1, param2);
            v3 = ((ProjectTree2)this.ruleTree).lookupNode(v4, param2);
            if (v3 == null) {
                v3 = ((ProjectTree2)this.ruleTree).createNode(v4, param2);
            }
            ((ProjectTree2)this.ruleTree).setModel(v3);
        }
        return v3;
    }

    private static String getFieldRuleText(ClassTreeNode param0, boolean param1) {
        if (param1) {
            return ProjectTree2.getItemName(param0.getDisplayText());
        }
        return param0.getDisplayText();
    }

    public RuleSpecification getFieldModel(ClassTreeNode param1, boolean param2) {
        RuleSpecification v3 = null;
        if (param1 != null) {
            String v4 = AbstractRuleTreeView.getFieldRuleText(param1, param2);
            v3 = ((ProjectTree2)this.ruleTree).lookupNode(v4, param2);
            if (v3 == null) {
                v3 = ((ProjectTree2)this.ruleTree).createNode(v4, param2);
            }
            ((ProjectTree2)this.ruleTree).setModel(v3);
        }
        return v3;
    }

    private static String getSupertypeRuleText(MethodTreeNode param0, boolean param1) {
        if (param1) {
            return ProjectTree2.getItemName(param0.getDisplayText());
        }
        return param0.getDisplayText();
    }

    private static String getSupertypeRelationText(MethodTreeNode param0, boolean param1) {
        if (param1) {
            return ProjectTree2.getItemPath(param0.getParameterTypes());
        }
        return param0.getParameterTypes();
    }

    public FilterExpressionNode getSupertypeModel(MethodTreeNode param1, boolean param2) {
        FilterExpressionNode v3 = null;
        if (param1 != null) {
            String v6;
            String v5;
            RuleSpecification v4 = this.getFieldModel((ClassTreeNode)param1.getParent(), param2);
            v3 = v4.createReference(v5 = AbstractRuleTreeView.getSupertypeRuleText(param1, param2), v6 = AbstractRuleTreeView.getSupertypeRelationText(param1, param2));
            if (v3 == null) {
                v3 = ((ProjectTree2)this.ruleTree).appendChild(v4, v5, v6);
            }
            ((ProjectTree2)this.ruleTree).setModel(v3);
        }
        return v3;
    }

    private static String getCheckRuleText(MethodTreeNode2 param0, boolean param1) {
        if (param1) {
            return ProjectTree2.getItemName(param0.getDisplayText());
        }
        return param0.getDisplayText();
    }

    public SimplePatternNode getCheckModel(MethodTreeNode2 param1, boolean param2) {
        SimplePatternNode v3 = null;
        if (param1 != null) {
            String v5;
            RuleSpecification v4 = this.getFieldModel((ClassTreeNode)param1.getParent(), param2);
            v3 = v4.parseName(v5 = AbstractRuleTreeView.getCheckRuleText(param1, param2));
            if (v3 == null) {
                v3 = ((ProjectTree2)this.ruleTree).findPath(v4, v5);
            }
            ((ProjectTree2)this.ruleTree).setModel(v3);
        }
        return v3;
    }

    private static String getPathRuleText(InfoItemTreeNode param0, boolean param1) {
        return param1 ? ((InfoItem)param0.getUserObject()).getClassName() : ((InfoItem)param0.getUserObject()).getName();
    }

    public TreeViewAction getPathModel(InfoItemTreeNode param1, boolean param2) {
        TreeViewAction v3 = null;
        if (param1 != null) {
            String v4 = AbstractRuleTreeView.getPathRuleText(param1, param2);
            v3 = ((ProjectTree2)this.ruleTree).createItemNode(v4, param2);
            if (v3 == null) {
                v3 = ((ProjectTree2)this.ruleTree).createFolderNode(v4, param2);
            }
            ((ProjectTree2)this.ruleTree).setModel(v3);
        }
        return v3;
    }

    @Override
    public void setEnabled(boolean param1) {
        super.setEnabled(param1);
        ((ProjectTree2)this.ruleTree).setEnabled(param1);
        this.createPopupMenu();
        this.ruleModel.setEnabled(param1);
        this.addListeners();
    }

    public void createMenuItems() {
        this.contextMenuHandler.actionPerformed(null);
    }

    public void createPopupMenu() {
        ((ProjectTree2)this.ruleTree).refresh();
        AbstractModelTreeNode v1 = ((ProjectTree2)this.ruleTree).createModel();
        this.toolbarMenuHandler.acceptNode(v1);
        this.popupMenuHandler.acceptNode(v1);
        this.treeMenuHandler.acceptNode(v1);
        ProjectTree2.NodeAction v2 = this.getPropertiesAction();
        if (v2 != null) {
            v2.acceptNode(v1);
        }
    }

    public void addListeners() {
        RuleTreeNode v1 = this.getRuleTree();
        this.removeDecorator.updateTree(v1);
        this.editDecorator.updateTree(v1);
        this.addDecorator.updateTree(v1);
        this.selectDecorator.updateTree(v1);
        this.copyDecorator.updateTree(v1);
        this.pasteDecorator.updateTree(v1);
        this.moveDecorator.updateTree(v1);
        this.renameDecorator.updateTree(v1);
    }

    public final RuleTreeNode getRuleTree() {
        return (RuleTreeNode)this.ruleModel.getLastSelectedPathComponent();
    }

    private final SupertypeResolver.SupertypeQuery getNamer() {
        SupertypeResolver v1 = this.getCachedName();
        if (v1 == null) {
            return null;
        }
        Enumeration<TreeNode> v2 = ((DefaultMutableTreeNode)((JTree)this.ruleTree).getModel().getRoot()).children();
        HashSet<PatternSpec> v3 = new HashSet<PatternSpec>();
        while (v2.hasMoreElements()) {
            TreeNode v4 = v2.nextElement();
            if (!(v4 instanceof RuleSpecification)) continue;
            RuleSpecification v5 = (RuleSpecification)v4;
            v5.validate();
            if (v5.isSelected()) continue;
            v3.addAll(v5.getNestedRules());
        }
        return v1.createQuery(v3);
    }

    private final SupertypeResolver.SupertypeQuery createNamer(RuleSpecification param1) {
        SupertypeResolver v2 = this.getCachedName();
        if (v2 == null) {
            return null;
        }
        Set<PatternSpec> v3 = param1.getNestedRules();
        if (v3 == null) {
            return null;
        }
        return v2.createQuery(v3);
    }

    private final void reload() {
        this.setCursor(Cursor.getPredefinedCursor(3));
        this.ruleModel.clearState();
        ((ProjectTree2)this.ruleTree).setEnabled(false);
        this.ruleModel.setEnabled(false);
        this.createPopupMenu();
        new Thread(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                this.setPriority(4);
                try {
                    Enumeration<TreeNode> v1 = ((DefaultMutableTreeNode)((JTree)AbstractRuleTreeView.this.ruleTree).getModel().getRoot()).children();
                    SupertypeResolver.SupertypeQuery v2 = AbstractRuleTreeView.this.getNamer();
                    while (v1.hasMoreElements()) {
                        RegexFilterItem v3 = (RegexFilterItem)v1.nextElement();
                        if (v3 instanceof RuleSpecification) {
                            AbstractRuleTreeView.this.applyNamer((RuleSpecification)v3, v2);
                            continue;
                        }
                        if (!(v3 instanceof TreeViewAction)) continue;
                        AbstractRuleTreeView.this.selectModel((TreeViewAction)v3);
                    }
                    AbstractRuleTreeView.this.setNamer(v2);
                    return;
                }
                finally {
                    SwingUtilities.invokeLater(() -> {
                        AbstractRuleTreeView.this.ruleModel.toggleExpansion();
                        ((ProjectTree2)AbstractRuleTreeView.this.ruleTree).setEnabled(true);
                        AbstractRuleTreeView.this.ruleModel.setEnabled(true);
                        AbstractRuleTreeView.this.treeMenuHandler.acceptNode(null);
                        AbstractRuleTreeView.this.createPopupMenu();
                        AbstractRuleTreeView.this.setCursor(Cursor.getDefaultCursor());
                    });
                }
            }
        }.start();
    }

    private final void setNamer(@Nullable SupertypeResolver.SupertypeQuery param1) {
        if (param1 == null) {
            return;
        }
        LogPrintStream v2 = this.addLabeledToggleRow();
        if (v2 == null) {
            return;
        }
        for (SupertypeResolver.ResolutionWarning v4 : param1.getWarnings()) {
            v2.printMessage(v4.toMessage());
        }
    }

    private final void runLongOperation(final RegexFilterItem param1) {
        if (param1 != null) {
            this.setCursor(Cursor.getPredefinedCursor(3));
            this.ruleModel.clearState();
            ((ProjectTree2)this.ruleTree).setEnabled(false);
            this.ruleModel.setEnabled(false);
            this.createPopupMenu();
            new Thread(){

                /*
                 * WARNING - Removed try catching itself - possible behaviour change.
                 */
                @Override
                public void run() {
                    this.setPriority(4);
                    try {
                        if (param1 instanceof RuleSpecification) {
                            RuleSpecification v1 = (RuleSpecification)param1;
                            SupertypeResolver.SupertypeQuery v2 = AbstractRuleTreeView.this.createNamer(v1);
                            AbstractRuleTreeView.this.applyNamer(v1, v2);
                            AbstractRuleTreeView.this.setNamer(v2);
                        } else if (param1 instanceof TreeViewAction) {
                            AbstractRuleTreeView.this.selectModel((TreeViewAction)param1);
                        } else {
                            AbstractRuleEditor v1;
                            AbstractRuleEditor v2 = null;
                            for (v1 = (AbstractRuleEditor)param1; v1 != null && !(v1 instanceof RuleSpecification); v1 = (AbstractRuleEditor)v1.getParent()) {
                                v2 = v1;
                            }
                            if (v1 != null) {
                                RuleSpecification v3 = (RuleSpecification)v1;
                                SupertypeResolver.SupertypeQuery v4 = AbstractRuleTreeView.this.createNamer(v3);
                                AbstractRuleTreeView.this.visitModel((RuleSpecification)v1, v2, v4);
                                AbstractRuleTreeView.this.setNamer(v4);
                            }
                        }
                        return;
                    }
                    finally {
                        SwingUtilities.invokeLater(() -> {
                            AbstractRuleTreeView.this.ruleModel.toggleExpansion();
                            ((ProjectTree2)AbstractRuleTreeView.this.ruleTree).setEnabled(true);
                            AbstractRuleTreeView.this.ruleModel.setEnabled(true);
                            AbstractRuleTreeView.this.treeMenuHandler.acceptNode(null);
                            AbstractRuleTreeView.this.createPopupMenu();
                            AbstractRuleTreeView.this.setCursor(Cursor.getDefaultCursor());
                        });
                    }
                }
            }.start();
        }
    }

    public boolean isEditable(RuleSpecification param1) {
        return false;
    }

    private final void selectModel(TreeViewAction param1) {
        param1.validate();
        if (param1.isSelected()) {
            return;
        }
        Enumeration<TreeNode> v2 = ((RuleTreeNode)this.ruleModel.getModel().getRoot()).children();
        Pattern v3 = param1.getFilterPattern();
        String v4 = param1.getMessage();
        while (v2.hasMoreElements()) {
            this.matchesPath((InfoItemTreeNode)v2.nextElement(), v3, v4);
        }
    }

    private final boolean matchesPath(InfoItemTreeNode param1, Pattern param2, String param3) {
        boolean v4 = false;
        Enumeration<TreeNode> v5 = param1.children();
        while (v5.hasMoreElements()) {
            v4 |= this.matchesPath((InfoItemTreeNode)v5.nextElement(), param2, param3);
        }
        if (v4 || param1.matchesNamePattern(param2, param3)) {
            param1.setSelected(true);
            v4 = true;
        }
        return v4;
    }

    private final void applyNamer(RuleSpecification param1, SupertypeResolver.SupertypeQuery param2) {
        if (this.isEditable(param1)) {
            return;
        }
        param1.validate();
        if (!param1.isSelected()) {
            Enumeration<TreeNode> v3 = ((RuleTreeNode)this.ruleModel.getModel().getRoot()).children();
            while (v3.hasMoreElements()) {
                this.checkModel(param1, (RuleTreeNode)v3.nextElement(), param2);
            }
        }
    }

    private final boolean checkModel(RuleSpecification param1, RuleTreeNode param2, SupertypeResolver.SupertypeQuery param3) {
        Pattern v4 = param1.getFilterPattern();
        boolean v5 = false;
        Enumeration<TreeNode> v6 = param2.children();
        while (v6.hasMoreElements()) {
            RuleTreeNode v9;
            boolean v7 = false;
            TreeNode v8 = v6.nextElement();
            if (v8 instanceof ClassTreeNode) {
                v9 = (ClassTreeNode)v8;
                if (!v9.matchesNamePattern(v4, param1.getMessage()) || !((ClassTreeNode)v9).matches(param1.getAnnotation()) || !((ClassTreeNode)v9).matchesFilter(param1.getMessage(), param1.isEnabled()) || !((ClassTreeNode)v9).isReferencedBy(param1.getNestedRules(), param3)) continue;
                if (param1.isMatched()) {
                    Enumeration<TreeNode> v10 = param1.children();
                    while (v10.hasMoreElements()) {
                        TreeNode v11 = v10.nextElement();
                        if (!(v11 instanceof AbstractRuleEditor)) continue;
                        v7 |= this.isFieldVisible((AbstractRuleEditor)v11, (ClassTreeNode)v9, param1.isEnabled());
                    }
                } else if (((ProjectTree2)this.ruleTree).canUndo()) {
                    v9.selectDescendants(true);
                    v7 = true;
                }
                v5 |= this.visitField(param1, (ClassTreeNode)v9, v7 || ((ProjectTree2)this.ruleTree).isEditable());
                continue;
            }
            v9 = (RuleTreeNode)v8;
            v5 |= this.checkModel(param1, v9, param3);
        }
        if (v5) {
            param2.setSelected(true);
        }
        return v5;
    }

    private final void visitModel(RuleSpecification param1, AbstractRuleEditor param2, SupertypeResolver.SupertypeQuery param3) {
        block2: {
            PackageTreeNode2 v6;
            if (this.isEditable(param1)) {
                return;
            }
            param1.validate();
            if (param1.isSelected()) break block2;
            Pattern v4 = param1.getFilterPattern();
            Enumeration<TreeNode> v5 = ((RuleTreeNode)this.ruleModel.getModel().getRoot()).children();
            while (v5.hasMoreElements() && !this.visitMethod(param1, param2, v6 = (PackageTreeNode2)v5.nextElement(), v4, param3)) {
            }
        }
    }

    public abstract SupertypeResolver getCachedName();

    private final boolean visitMethod(RuleSpecification param1, AbstractRuleEditor param2, PackageTreeNode2 param3, Pattern param4, SupertypeResolver.SupertypeQuery param5) {
        boolean v6 = false;
        Enumeration<TreeNode> v7 = param3.children();
        boolean v8 = false;
        while (v7.hasMoreElements() && !v8) {
            ClassTreeNode v10;
            TreeNode v9 = v7.nextElement();
            if (v9 instanceof PackageTreeNode2) {
                v8 = this.visitMethod(param1, param2, (PackageTreeNode2)v9, param4, param5);
                continue;
            }
            if (!(v9 instanceof ClassTreeNode) || !(v10 = (ClassTreeNode)v9).matchesNamePattern(param4, param1.getMessage()) || !v10.matches(param1.getAnnotation()) || !v10.matchesFilter(param1.getMessage(), param1.isEnabled()) || !v10.isReferencedBy(param1.getNestedRules(), param5)) continue;
            boolean v11 = this.isFieldVisible(param2, v10, param1.isEnabled());
            if (param2.isSelected()) {
                v8 = true;
                continue;
            }
            v6 |= this.visitField(param1, v10, v11 || ((ProjectTree2)this.ruleTree).isEditable());
        }
        if (!v8) {
            this.isMethodVisible(param3, v6);
        }
        return v8;
    }

    private final boolean visitField(RuleSpecification param1, ClassTreeNode param2, boolean param3) {
        if (param3 |= param1.isLeaf() & param1.isMarked()) {
            param2.setSelected(true);
        }
        return param3;
    }

    private final boolean isMethodVisible(PackageTreeNode2 param1, boolean param2) {
        if (param2) {
            param1.setSelected(true);
            TreeNode v3 = param1.getParent();
            if (v3 instanceof PackageTreeNode2) {
                this.isMethodVisible((PackageTreeNode2)v3, true);
            }
        }
        return param2;
    }

    private final boolean isFieldVisible(AbstractRuleEditor param1, ClassTreeNode param2, boolean param3) {
        Pattern v6;
        boolean v4 = false;
        Pattern v5 = param1.getFilterPattern();
        if (param1.isSelected()) {
            return false;
        }
        Pattern pattern = v6 = param1 instanceof FilterExpressionNode ? ((FilterExpressionNode)param1).getCompiledPattern() : null;
        if (param1.isSelected()) {
            return false;
        }
        Enumeration<TreeNode> v7 = param2.children();
        while (v7.hasMoreElements()) {
            RuleTreeNode v8 = (RuleTreeNode)v7.nextElement();
            if (v8.isLeaf() || !v8.matchesNamePattern(v5, param1.getMessage())) continue;
            if (v8 instanceof MethodTreeNode) {
                if (!(param1 instanceof FilterExpressionNode) || !((MethodTreeNode)v8).matchesPattern(v6, ((FilterExpressionNode)param1).getFilterExpression()) || !v8.matches(param1.getAnnotation()) || !v8.matchesFilter(param1.getMessage(), param3)) continue;
                v8.setSelected(true);
                v4 = true;
                continue;
            }
            if (v8 instanceof MethodTreeNode2) {
                if (!(param1 instanceof SimplePatternNode) || !v8.matches(param1.getAnnotation()) || !v8.matchesFilter(param1.getMessage(), param3)) continue;
                v8.setSelected(true);
                v4 = true;
                continue;
            }
            if (v8 instanceof AnnotationTreeNode) continue;
            throw new IllegalStateException(v8.getClass().getName());
        }
        return v4;
    }

    @Override
    public void setVisible(boolean param1) {
        super.setVisible(param1);
        if (param1 && this.cachedNode != null) {
            this.setModel(this.cachedNode);
            this.refresh();
            this.cachedNode = null;
        }
    }

    @Override
    public void setModel(T param1) {
        if (this.isVisible()) {
            this.ruleModel.setRootObject(param1);
            this.createPopupMenu();
            this.addListeners();
            ((ProjectTree2)this.ruleTree).expandAll();
        } else {
            this.ruleModel.resetModel();
            this.cachedNode = param1;
        }
    }

    @Override
    public void refresh() {
        this.ruleModel.addMouseListener(new PopupMenuMouseListener(this.popupMenu){

            @Override
            public void showPopup(JPopupMenu param1, Component param2, int param3, int param4) {
                HelpContentView.installContextMenu(param1);
                AbstractRuleTreeView.this.installPopupMenu(AbstractRuleTreeView.this.getRuleTree(), param1);
                if (param1.getComponentCount() > 0) {
                    super.showPopup(param1, param2, param3, param4);
                }
            }
        });
    }

    public void installPopupMenu(RuleTreeNode param1, JPopupMenu param2) {
        if (param1 instanceof PackageTreeNode2) {
            if (!((PackageTreeNode2)param1).isDefaultPackage()) {
                param2.add(this.deleteItem);
            }
        } else if (param1 instanceof ClassTreeNode) {
            param2.add(this.editItem);
        } else if (param1 instanceof AnnotationTreeNode) {
            param2.add(this.addClassItem);
        } else if (param1 instanceof MethodTreeNode) {
            param2.add(this.addMethodItem);
        } else if (param1 instanceof MethodTreeNode2) {
            param2.add(this.addFieldItem);
        } else if (param1 instanceof InfoItemTreeNode) {
            param2.add(this.renameItem);
        }
        if (param2.getComponentCount() > 0) {
            param2.addSeparator();
        }
        param2.add(this.copyItem);
        param2.add(this.pasteItem);
        param2.addSeparator();
        param2.add(this.moveItem);
        this.renameDecorator.updateTree(null);
    }

    public final void dispose() {
        JPopupMenu v1 = new JPopupMenu();
        ((Component)this.ruleTree).addMouseListener(new PopupMenuMouseListener(v1){

            @Override
            public void showPopup(JPopupMenu param1, Component param2, int param3, int param4) {
                HelpContentView.installContextMenu(param1);
                AbstractRuleTreeView.this.setPopupMenu(param1);
                if (param1.getComponentCount() > 0) {
                    super.showPopup(param1, param2, param3, param4);
                }
            }
        });
    }

    public void setPopupMenu(JPopupMenu param1) {
        ProjectTree2.NodeAction v2;
        if (((ProjectTree2)this.ruleTree).canPaste()) {
            param1.add(new JMenuItem(((ProjectTree2)this.ruleTree).DROP_FLAVOR));
        }
        if (((ProjectTree2)this.ruleTree).canCopy()) {
            param1.add(new JMenuItem(((ProjectTree2)this.ruleTree).NODE_FLAVOR));
        }
        if (((ProjectTree2)this.ruleTree).canCut()) {
            param1.add(new JMenuItem(((ProjectTree2)this.ruleTree).ITEM_FLAVOR));
        }
        if (((ProjectTree2)this.ruleTree).canDelete()) {
            param1.add(new JMenuItem(((ProjectTree2)this.ruleTree).PATH_FLAVOR));
        }
        if ((v2 = this.getPropertiesAction()) != null) {
            JMenuItem v3 = new JMenuItem(v2);
            AbstractRuleTreeView.registerMenuItem(v3);
            param1.add(v3);
        }
        param1.addSeparator();
        param1.add(new JMenuItem(((ProjectTree2)this.ruleTree).TEXT_FLAVOR));
        param1.addSeparator();
        param1.add(new JMenuItem(this.toolbarMenuHandler));
        param1.add(new JMenuItem(this.popupMenuHandler));
        param1.add(new JMenuItem(this.treeMenuHandler));
    }

    public static void registerMenuItem(JMenuItem param0) {
        Font v1 = param0.getFont();
        param0.setFont(v1.deriveFont(1));
    }

    public ProjectTree2.NodeAction getPropertiesAction() {
        return this.contextMenuHandler;
    }

    public AbstractPropertyModel<? extends AbstractModelTreeNode> createPopupAction(AbstractModelTreeNode param1) {
        if (param1 instanceof RuleSpecification) {
            return new ClassRulePropEditor((RuleSpecification)param1);
        }
        if (param1 instanceof FilterExpressionNode) {
            return new MethodRulePropEditor((FilterExpressionNode)param1);
        }
        if (param1 instanceof SimplePatternNode) {
            return new FieldRulePropertyEditor((SimplePatternNode)param1);
        }
        if (param1 instanceof TreeViewAction) {
            return new ItemRulePropEditor((TreeViewAction)param1);
        }
        return null;
    }

    public PropertyChangeListener getPropertyListener() {
        return this.propertyListener;
    }

    public static PropertyChangeListener accessGetPropertyListener(AbstractRuleTreeView inst) {
        return inst.propertyListener;
    }

}
