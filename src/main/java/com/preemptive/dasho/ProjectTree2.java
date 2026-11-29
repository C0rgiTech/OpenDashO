package com.preemptive.dasho;

import com.preemptive.dasho.AbstractModelTreeNode;
import com.preemptive.dasho.AbstractModelType;
import com.preemptive.dasho.AbstractRuleEditor;
import com.preemptive.dasho.AbstractRuleTreeView;
import com.preemptive.dasho.AttributeContainer3;
import com.preemptive.dasho.ClassModel;
import com.preemptive.dasho.ClassModelInfo;
import com.preemptive.dasho.Condition;
import com.preemptive.dasho.EnabledState;
import com.preemptive.dasho.ExcludeClass;
import com.preemptive.dasho.FieldTypeProperty;
import com.preemptive.dasho.FilterExpressionNode;
import com.preemptive.dasho.GroupNodeRef;
import com.preemptive.dasho.InfoAnnotationTransferable;
import com.preemptive.dasho.InfoFieldTransferable;
import com.preemptive.dasho.InfoItem;
import com.preemptive.dasho.InfoModule;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.PatternMatcher;
import com.preemptive.dasho.RegexFilterItem;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.RuleCheckDescriptor;
import com.preemptive.dasho.RuleSpecification;
import com.preemptive.dasho.RuleTreeCellRenderer;
import com.preemptive.dasho.SimplePatternNode;
import com.preemptive.dasho.TreeViewAction;
import com.preemptive.dasho.dox.model.ItemsMatchListType;
import com.preemptive.dasho.dox.model.ItemsMatchType;
import java.awt.Insets;
import java.awt.Point;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.Autoscroll;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.dnd.DropTargetListener;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JTree;
import javax.swing.JViewport;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

public class ProjectTree2
extends JTree
implements Autoscroll {
    private final DefaultMutableTreeNode project = new DefaultMutableTreeNode();
    private AbstractRuleTreeView itemFilter;
    public final DefaultTreeModel modelProvider = new DefaultTreeModel(this.project);
    private final boolean controller;
    private final boolean treeModel;
    private final boolean rootNode;
    private final boolean selectionListener;
    private final boolean contextMenu;
    private final boolean cellRenderer;
    public boolean dropHandler;
    private final boolean transferHandler;
    private final boolean expansionHandler;
    private Insets scrollPane;
    private int rowHeight;
    private int treeState;
    private int editMode;
    private int dragHandler;
    public final NodeAction DROP_FLAVOR = new NodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            if (this.isEnabled()) {
                ProjectTree2 projectTree2 = ProjectTree2.this;
                projectTree2.setModel(projectTree2.createElementNode(null, null, null, "", ProjectTree2.this.onAction(param1)));
                if (ProjectTree2.this.itemFilter != null) {
                    ProjectTree2.this.itemFilter.getPropertiesAction().actionPerformed(null);
                }
            }
        }

        @Override
        public void acceptNode(AbstractModelTreeNode param1) {
            this.setEnabled(ProjectTree2.this.isEnabled());
        }
    };
    public final NodeAction NODE_FLAVOR = new NodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            if (this.isEnabled()) {
                ProjectTree2 projectTree2 = ProjectTree2.this;
                projectTree2.setModel(projectTree2.appendChild(ProjectTree2.this.createRootNode(), "", ""));
                if (ProjectTree2.this.itemFilter != null) {
                    ProjectTree2.this.itemFilter.getPropertiesAction().actionPerformed(null);
                }
            }
        }

        @Override
        public void acceptNode(AbstractModelTreeNode param1) {
            this.setEnabled(ProjectTree2.this.isEnabled() && param1 != null);
        }
    };
    public final NodeAction ITEM_FLAVOR = new NodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            if (this.isEnabled()) {
                ProjectTree2 projectTree2 = ProjectTree2.this;
                projectTree2.setModel(projectTree2.findPath(ProjectTree2.this.createRootNode(), ""));
                if (ProjectTree2.this.itemFilter != null) {
                    ProjectTree2.this.itemFilter.getPropertiesAction().actionPerformed(null);
                }
            }
        }

        @Override
        public void acceptNode(AbstractModelTreeNode param1) {
            this.setEnabled(ProjectTree2.this.isEnabled() && param1 != null);
        }
    };
    public final NodeAction PATH_FLAVOR = new NodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            if (this.isEnabled()) {
                ProjectTree2 projectTree2 = ProjectTree2.this;
                projectTree2.setModel(projectTree2.createFolderNode("", ProjectTree2.this.onAction(param1)));
                if (ProjectTree2.this.itemFilter != null) {
                    ProjectTree2.this.itemFilter.getPropertiesAction().actionPerformed(null);
                }
            }
        }

        @Override
        public void acceptNode(AbstractModelTreeNode param1) {
            this.setEnabled(ProjectTree2.this.isEnabled());
        }
    };
    public final NodeAction TEXT_FLAVOR = new NodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            if (this.isEnabled()) {
                ProjectTree2.this.isDirty();
            }
        }

        @Override
        public void acceptNode(AbstractModelTreeNode param1) {
            this.setEnabled(ProjectTree2.this.isEnabled() && param1 != null);
        }
    };
    private static final Pattern ROOT_LABEL = Pattern.compile("\\[");
    private static final Pattern DEFAULT_LABEL = Pattern.compile("\\.");
    private static final Pattern SEPARATOR = Pattern.compile("\\$");

    public ProjectTree2() {
        this(DisplayOptions.copy());
    }

    public ProjectTree2(DisplayOptions param1) {
        this.setModel(this.modelProvider);
        this.controller = param1.moveItems;
        this.treeModel = param1.copyItems;
        this.rootNode = param1.deleteItems;
        this.selectionListener = param1.renameItems;
        this.contextMenu = param1.excludeItems;
        this.transferHandler = param1.includeItems;
        this.expansionHandler = param1.showResources;
        this.cellRenderer = param1.showMembers;
        this.setCellRenderer(new RuleTreeCellRenderer(this.contextMenu));
        this.setRowHeight(0);
        this.setVisibleRowCount(1);
        this.setEditable(false);
        this.getSelectionModel().setSelectionMode(1);
        this.setRootVisible(false);
        this.setShowsRootHandles(true);
        this.setToggleClickCount(0);
        ToolTipManager.sharedInstance().registerComponent(this);
        InputMap v2 = this.getInputMap();
        ActionMap v3 = this.getActionMap();
        v2.put(KeyStroke.getKeyStroke(127, 0), "X-delete");
        v3.put("X-delete", this.TEXT_FLAVOR);
        new DropTarget(this, new TreeDropTargetListener(this.getTransferDataFlavors()));
    }

    public DataFlavor[] getTransferDataFlavors() {
        return new DataFlavor[]{InfoModule.FLAVOR, GroupNodeRef.GROUP_HEADER, ClassModelInfo.DATA_FLAVOR, RuleCheckDescriptor.CHECK_TYPE, InfoFieldTransferable.DATA_FLAVOR, InfoItem.dataFlavor, InfoAnnotationTransferable.FLAVOR};
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        if (this.getParent() instanceof JViewport) {
            JViewport v1 = (JViewport)this.getParent();
            return v1.getHeight() > this.getPreferredSize().height;
        }
        return false;
    }

    @Override
    public Insets getAutoscrollInsets() {
        return this.scrollPane;
    }

    @Override
    public void autoscroll(Point param1) {
        this.rowHeight = Math.abs(this.getLocation().y) + 10;
        this.treeState = this.rowHeight + this.getParent().getHeight() - 20;
        if (param1.y < this.rowHeight) {
            int v2 = this.editMode--;
            ++this.dragHandler;
            this.scrollRowToVisible(v2);
        } else if (param1.y > this.treeState) {
            int v2 = this.dragHandler++;
            --this.editMode;
            this.scrollRowToVisible(v2);
        }
    }

    @Override
    public String getToolTipText(MouseEvent param1) {
        RegexFilterItem v4;
        Object v3;
        TreePath v2 = this.getPathForLocation(param1.getX(), param1.getY());
        if (v2 != null && (v3 = v2.getLastPathComponent()) instanceof RegexFilterItem && (v4 = (RegexFilterItem)v3).isSelected()) {
            return "<html><tt><pre>" + v4.getDescription() + "</pre></tt></html>";
        }
        return super.getToolTipText(param1);
    }

    public void addItemPath(String param1) {
        this.addItemNode(param1, ".NewClassAction", this.DROP_FLAVOR);
        this.addItemNode(param1, ".NewMethodAction", this.NODE_FLAVOR);
        this.addItemNode(param1, ".NewFieldAction", this.ITEM_FLAVOR);
        this.addItemNode(param1, ".NewItemAction", this.PATH_FLAVOR);
        this.addItemNode(param1, ".DeleteAction", this.TEXT_FLAVOR);
    }

    private final void addItemNode(String param1, String param2, NodeAction param3) {
        ResourceBundleHelper.localizeAction(param1 + param2, ResourceBundleHelper.localizeAction("RuleTree" + param2, param3));
    }

    public final AbstractModelTreeNode createModel() {
        return (AbstractModelTreeNode)this.getLastSelectedPathComponent();
    }

    @Override
    public void setEnabled(boolean param1) {
        super.setEnabled(param1);
        this.refresh();
    }

    public final void refresh() {
        AbstractModelTreeNode v1 = this.createModel();
        this.DROP_FLAVOR.acceptNode(v1);
        this.NODE_FLAVOR.acceptNode(v1);
        this.ITEM_FLAVOR.acceptNode(v1);
        this.PATH_FLAVOR.acceptNode(v1);
        this.TEXT_FLAVOR.acceptNode(v1);
    }

    public void exportTo(AbstractRuleTreeView param1) {
        this.itemFilter = param1;
    }

    public boolean onAction(ActionEvent param1) {
        return this.dropHandler || (param1.getModifiers() & 1) != 0;
    }

    public final RuleSpecification createRootNode() {
        AbstractModelTreeNode v1 = this.createModel();
        while (!(v1 instanceof RuleSpecification)) {
            v1 = (AbstractModelTreeNode)v1.getParent();
        }
        return (RuleSpecification)v1;
    }

    private final void populateNode(DefaultMutableTreeNode param1, AbstractModelTreeNode param2) {
        if (param1 == null && (param1 = (DefaultMutableTreeNode)this.modelProvider.getRoot()) == null) {
            param1 = new DefaultMutableTreeNode();
            this.modelProvider.setRoot(param1);
        }
        int v3 = param1.getChildCount();
        this.modelProvider.insertNodeInto(param2, param1, v3);
        TreePath v4 = new TreePath(param2.getPath());
        this.scrollPathToVisible(v4);
        this.expandPath(v4);
    }

    public final RuleSpecification createNode(String param1, boolean param2) {
        return this.createElementNode(null, null, null, param1, param2);
    }

    public final RuleSpecification createElementNode(String param1, String param2, String param3, String param4, boolean param5) {
        RuleSpecification v6 = new RuleSpecification(this.modelProvider, param4, this.treeModel, this.rootNode, this.contextMenu, this.cellRenderer);
        v6.setEnabled(this.dropHandler || param5);
        v6.setAnnotation(param3);
        v6.setMessage(param2);
        v6.setExpression(param1);
        this.populateNode(null, v6);
        this.firePropertyChange("RuleTree", null, v6);
        return v6;
    }

    public final FilterExpressionNode appendChild(RuleSpecification param1, String param2, String param3) {
        return this.buildEntry(param1, null, null, param2, param3);
    }

    public final FilterExpressionNode buildEntry(RuleSpecification param1, String param2, String param3, String param4, String param5) {
        FilterExpressionNode v6 = null;
        if (param1 != null && param1.isExcluded()) {
            v6 = new FilterExpressionNode(this.modelProvider, param4, param5);
            v6.setMessage(param2);
            v6.setAnnotation(param3);
            v6.setEnabled(param1.isEnabled());
            this.populateNode(param1, v6);
            this.firePropertyChange("RuleTree", null, v6);
        }
        return v6;
    }

    public final SimplePatternNode findPath(RuleSpecification param1, String param2) {
        return this.createChild(param1, null, null, param2);
    }

    public final SimplePatternNode createChild(RuleSpecification param1, String param2, String param3, String param4) {
        SimplePatternNode v5 = null;
        if (param1 != null && param1.isIncluded()) {
            v5 = new SimplePatternNode(this.modelProvider, param4);
            v5.setAnnotation(param3);
            v5.setMessage(param2);
            v5.setEnabled(param1.isEnabled());
            this.populateNode(param1, v5);
            this.firePropertyChange("RuleTree", null, v5);
        }
        return v5;
    }

    public final TreeViewAction createItemNode(String param1, boolean param2) {
        Enumeration<TreeNode> v3 = ((DefaultMutableTreeNode)this.modelProvider.getRoot()).children();
        while (v3.hasMoreElements()) {
            RegexFilterItem v4 = (RegexFilterItem)v3.nextElement();
            if (!v4.getMessage().equals(param1) || v4.isEnabled() != param2) continue;
            return (TreeViewAction)v4;
        }
        return null;
    }

    public final TreeViewAction createFolderNode(String param1, boolean param2) {
        TreeViewAction v3 = new TreeViewAction(this.modelProvider, param1);
        v3.setEnabled(param2);
        this.populateNode(null, v3);
        this.firePropertyChange("RuleTree", null, v3);
        return v3;
    }

    public final RuleSpecification lookupNode(String param1, boolean param2) {
        Enumeration<TreeNode> v3 = ((DefaultMutableTreeNode)this.modelProvider.getRoot()).children();
        while (v3.hasMoreElements()) {
            RegexFilterItem v4 = (RegexFilterItem)v3.nextElement();
            if (!v4.getMessage().equals(param1) || v4.isEnabled() != param2) continue;
            return (RuleSpecification)v4;
        }
        return null;
    }

    public final void setModel(AbstractModelTreeNode param1) {
        if (param1 == null) {
            this.clearSelection();
        } else {
            this.setSelectionPath(new TreePath(param1.getPath()));
        }
    }

    public void expandAll() {
        this.onDrop(this.getModel().getRoot());
    }

    private final void onDrop(Object param1) {
        if (param1 instanceof RegexFilterItem) {
            RegexFilterItem v2 = (RegexFilterItem)param1;
            this.saveState(v2);
        } else if (param1 instanceof TreeNode) {
            TreeNode v2 = (TreeNode)param1;
            Enumeration<? extends TreeNode> v3 = v2.children();
            while (v3.hasMoreElements()) {
                this.onDrop(v3.nextElement());
            }
        }
    }

    private final void saveState(RegexFilterItem param1) {
        param1.clearPatternCache();
        param1.validate();
    }

    public final boolean isDirty() {
        TreePath v1 = this.getSelectionPath();
        if (v1 != null) {
            DefaultMutableTreeNode v52;
            AbstractModelTreeNode v2 = (AbstractModelTreeNode)v1.getLastPathComponent();
            AbstractModelTreeNode v3 = (AbstractModelTreeNode)v2.getNextSibling();
            if (v3 == null && (v52 = v2.getPreviousNode()) instanceof AbstractModelTreeNode) {
                v3 = (AbstractModelTreeNode)v52;
            }
            boolean v4 = this.matchesFilter(v3);
            this.setModel(v3);
            return v4;
        }
        return false;
    }

    public final boolean matchesFilter(AbstractModelTreeNode param1) {
        if (param1 != null) {
            this.modelProvider.removeNodeFromParent(param1);
            this.firePropertyChange("RuleTree", param1, null);
            return true;
        }
        return false;
    }

    public final void reload() {
        DefaultMutableTreeNode v1 = (DefaultMutableTreeNode)this.modelProvider.getRoot();
        if (v1 != null) {
            v1.removeAllChildren();
            this.modelProvider.reload();
            this.firePropertyChange("RuleTree", v1, null);
        }
    }

    public final boolean hasSelection() {
        DefaultMutableTreeNode v1 = (DefaultMutableTreeNode)this.modelProvider.getRoot();
        return v1 == null || v1.getChildCount() == 0;
    }

    public final void applyMatchList(ItemsMatchListType param1) {
        this.reload();
        if (param1 != null) {
            for (ItemsMatchType v3 : (List<ItemsMatchType>)param1.getItems()) {
                this.createFolderNode(v3.getName(), v3.isRegex());
            }
        }
    }

    public final void setItems(List<? extends ClassModel> param1) {
        this.reload();
        if (param1 != null && !param1.isEmpty()) {
            for (ClassModel classModel : param1) {
                this.updateClassModel(classModel);
            }
        }
    }

    private final void updateClassModel(ClassModel<?> param1) {
        String v2 = "";
        AttributeContainer3 v3 = param1.getRuleKind();
        if (v3 != null) {
            v2 = v3.getSupertype();
        }
        RuleSpecification v4 = this.createElementNode(v2, param1.getCurrentName(), param1.getModifierText(), param1.getName(), param1.isInterface());
        v4.setExcluded(param1 instanceof Condition && ((Condition)((Object)param1)).isClassExcluded());
        v4.setValid(param1 instanceof EnabledState && ((EnabledState)((Object)param1)).isIncludeInherited());
        v4.setMarked(param1 instanceof ExcludeClass && ((ExcludeClass)param1).isExcludedFromRenaming());
        if (!param1.isExcludedFromOptimization()) {
            for (PatternMatcher v6 : param1.getEntries()) {
                if (v6 instanceof JavaTypeProperty) {
                    this.applyExclusions(v4, (JavaTypeProperty)v6);
                    continue;
                }
                if (v6 instanceof FieldTypeProperty) {
                    this.applyRenames(v4, (FieldTypeProperty)v6);
                    continue;
                }
                throw new IllegalStateException(v6.getClass().getName());
            }
        }
    }

    private final void applyExclusions(RuleSpecification param1, JavaTypeProperty param2) {
        if (this.treeModel) {
            FilterExpressionNode v3 = this.buildEntry(param1, param2.getCurrentName(), param2.getModifierText(), param2.getName(), param2.getSignature());
            if (param2 instanceof EnabledState) {
                v3.setValid(((EnabledState)((Object)param2)).isIncludeInherited());
            }
        }
    }

    private final void applyRenames(RuleSpecification param1, FieldTypeProperty param2) {
        if (this.rootNode) {
            SimplePatternNode v3 = this.createChild(param1, param2.getCurrentName(), param2.getModifierText(), param2.getName());
            if (param2 instanceof EnabledState) {
                v3.setValid(((EnabledState)((Object)param2)).isIncludeInherited());
            }
        }
    }

    public final List<ItemsMatchType> getSelectedNodes() {
        ArrayList<ItemsMatchType> v1 = new ArrayList<ItemsMatchType>();
        if (this.hasSelection()) {
            return v1;
        }
        DefaultMutableTreeNode v2 = (DefaultMutableTreeNode)this.modelProvider.getRoot();
        Enumeration<TreeNode> v3 = v2.children();
        while (v3.hasMoreElements()) {
            TreeViewAction v4 = (TreeViewAction)v3.nextElement();
            ItemsMatchType v5 = new ItemsMatchType();
            v5.setName(v4.getMessage());
            v5.setRegex(Boolean.valueOf(v4.isEnabled()));
            v1.add(v5);
        }
        return v1;
    }

    public static String getItemPath(String param0) {
        return ROOT_LABEL.matcher(ProjectTree2.getItemName(param0)).replaceAll("\\\\[");
    }

    public static String getItemName(String param0) {
        return SEPARATOR.matcher(DEFAULT_LABEL.matcher(param0).replaceAll("\\\\.")).replaceAll("\\\\\\$");
    }

    public boolean canPaste() {
        return this.controller;
    }

    public boolean canCopy() {
        return this.treeModel;
    }

    public boolean canCut() {
        return this.rootNode;
    }

    public boolean canDelete() {
        return this.selectionListener;
    }

    public boolean canUndo() {
        return this.transferHandler;
    }

    @Override
    public boolean isEditable() {
        return this.expansionHandler;
    }

    private final RuleSpecification findOrCreateNode(String param1, boolean param2) {
        RuleSpecification v3 = this.lookupNode(param1, param2);
        if (v3 == null) {
            v3 = this.createElementNode(null, null, null, param1, param2);
        }
        this.setModel(v3);
        return v3;
    }

    private final RuleSpecification createItemGroup(ClassModelInfo param1) {
        if (this.dropHandler) {
            return this.findOrCreateNode(ProjectTree2.getItemName(param1.getName()), true);
        }
        return this.findOrCreateNode(param1.getName(), false);
    }

    private final TreeViewAction createPathGroup(String param1, boolean param2) {
        TreeViewAction v3 = this.createItemNode(param1, false);
        if (v3 == null) {
            v3 = this.createFolderNode(param1, param2);
        }
        this.setModel(v3);
        return v3;
    }

    private final FilterExpressionNode convertToMember(RuleCheckDescriptor param1) {
        RuleSpecification v2 = this.findOrCreateNode(param1.getTransferData().getName(), false);
        FilterExpressionNode v3 = v2.createReference(param1.getName(), param1.getDisplayName());
        if (v3 == null) {
            v3 = this.appendChild(v2, param1.getName(), param1.getDisplayName());
        }
        return v3;
    }

    private final SimplePatternNode createMatchEntry(InfoFieldTransferable param1) {
        RuleSpecification v2 = this.findOrCreateNode(param1.getTransferData().getName(), false);
        SimplePatternNode v3 = v2.parseName(param1.getName());
        if (v3 == null) {
            v3 = this.findPath(v2, param1.getName());
        }
        return v3;
    }

    public static /* synthetic */ int getRowForIndex(ProjectTree2 param0, int param1) {
        param0.rowHeight = param1;
        return param1;
    }

    public static /* synthetic */ int getRowHeightAt(ProjectTree2 param0, int param1) {
        param0.treeState = param1;
        return param1;
    }

    public static /* synthetic */ int getRowBoundsY(ProjectTree2 param0, int param1) {
        param0.editMode = param1;
        return param1;
    }

    public static /* synthetic */ int getRowWidthAt(ProjectTree2 param0, int param1) {
        param0.dragHandler = param1;
        return param1;
    }

    public static /* synthetic */ Insets adjustScrollInsets(ProjectTree2 param0, Insets param1) {
        param0.scrollPane = param1;
        return param1;
    }

    private class TreeDropTargetListener
    implements DropTargetListener {
        private DataFlavor[] supportedFlavors;

        public TreeDropTargetListener(DataFlavor[] param2) {
            this.supportedFlavors = param2;
        }

        @Override
        public void dragEnter(DropTargetDragEvent param1) {
            if (ProjectTree2.this.isEnabled() && this.isDragFlavorSupported(param1)) {
                param1.acceptDrag(1);
            } else {
                param1.rejectDrag();
            }
            ProjectTree2 projectTree2 = ProjectTree2.this;
            ProjectTree2.getRowForIndex(projectTree2, Math.abs(projectTree2.getLocation().y));
            ProjectTree2 projectTree22 = ProjectTree2.this;
            ProjectTree2.getRowHeightAt(projectTree22, projectTree22.rowHeight + ProjectTree2.this.getParent().getHeight());
            ProjectTree2 projectTree23 = ProjectTree2.this;
            ProjectTree2.getRowBoundsY(projectTree23, projectTree23.getClosestRowForLocation(0, ProjectTree2.this.rowHeight));
            ProjectTree2 projectTree24 = ProjectTree2.this;
            ProjectTree2.getRowWidthAt(projectTree24, projectTree24.getClosestRowForLocation(0, ProjectTree2.this.treeState));
            ProjectTree2.adjustScrollInsets(ProjectTree2.this, new Insets(ProjectTree2.this.rowHeight + 10, 0, ProjectTree2.this.treeState - 10, ProjectTree2.this.getWidth()));
        }

        private final boolean isDragFlavorSupported(DropTargetDragEvent param1) {
            for (DataFlavor v5 : this.supportedFlavors) {
                if (!param1.isDataFlavorSupported(v5)) continue;
                return true;
            }
            return false;
        }

        @Override
        public void dragExit(DropTargetEvent param1) {
        }

        @Override
        public void dragOver(DropTargetDragEvent param1) {
        }

        @Override
        public void dropActionChanged(DropTargetDragEvent param1) {
        }

        @Override
        public synchronized void drop(DropTargetDropEvent param1) {
            if (ProjectTree2.this.isEnabled()) {
                try {
                    Object v32;
                    Transferable v2 = param1.getTransferable();
                    if (v2.isDataFlavorSupported(InfoModule.FLAVOR)) {
                        param1.acceptDrop(1);
                        String v33 = ((InfoModule)v2.getTransferData(InfoModule.FLAVOR)).getName();
                        if (v33.length() == 0) {
                            ProjectTree2.this.findOrCreateNode("[^.]*", true);
                        } else if (ProjectTree2.this.dropHandler) {
                            ProjectTree2.this.findOrCreateNode(ProjectTree2.getItemName(v33 + ".") + ".**", true);
                        } else {
                            ProjectTree2.this.findOrCreateNode(v33 + ".**", false);
                        }
                        param1.dropComplete(true);
                        return;
                    }
                    if (v2.isDataFlavorSupported(GroupNodeRef.GROUP_HEADER)) {
                        param1.acceptDrop(1);
                        String v34 = ((GroupNodeRef)v2.getTransferData(GroupNodeRef.GROUP_HEADER)).getName();
                        if (v34.length() == 0) {
                            ProjectTree2.this.findOrCreateNode("[^.]*", true);
                        } else if (ProjectTree2.this.dropHandler) {
                            ProjectTree2.this.findOrCreateNode(ProjectTree2.getItemName(v34 + ".") + ".**", true);
                        } else {
                            ProjectTree2.this.findOrCreateNode(v34 + ".**", false);
                        }
                        param1.dropComplete(true);
                        return;
                    }
                    if (v2.isDataFlavorSupported(InfoItem.dataFlavor)) {
                        param1.acceptDrop(1);
                        if (ProjectTree2.this.dropHandler) {
                            ProjectTree2.this.createPathGroup(((InfoItem)v2.getTransferData(InfoItem.dataFlavor)).getClassName(), true);
                        } else {
                            ProjectTree2.this.createPathGroup(((InfoItem)v2.getTransferData(InfoItem.dataFlavor)).getName(), false);
                        }
                        param1.dropComplete(true);
                        return;
                    }
                    if (v2.isDataFlavorSupported(ClassModelInfo.DATA_FLAVOR)) {
                        param1.acceptDrop(1);
                        v32 = (ClassModelInfo)v2.getTransferData(ClassModelInfo.DATA_FLAVOR);
                        if (!((ClassModelInfo)v32).getName().contains("module-info")) {
                            ProjectTree2.this.createItemGroup((ClassModelInfo)v32);
                            param1.dropComplete(true);
                            return;
                        }
                    }
                    if (ProjectTree2.this.treeModel && v2.isDataFlavorSupported(RuleCheckDescriptor.CHECK_TYPE)) {
                        param1.acceptDrop(1);
                        v32 = (RuleCheckDescriptor)v2.getTransferData(RuleCheckDescriptor.CHECK_TYPE);
                        FilterExpressionNode v4 = ProjectTree2.this.convertToMember((RuleCheckDescriptor)v32);
                        ProjectTree2.this.setModel(v4);
                        param1.dropComplete(true);
                        return;
                    }
                    if (ProjectTree2.this.rootNode && v2.isDataFlavorSupported(InfoFieldTransferable.DATA_FLAVOR)) {
                        param1.acceptDrop(1);
                        v32 = (InfoFieldTransferable)v2.getTransferData(InfoFieldTransferable.DATA_FLAVOR);
                        SimplePatternNode v4 = ProjectTree2.this.createMatchEntry((InfoFieldTransferable)v32);
                        ProjectTree2.this.setModel(v4);
                        param1.dropComplete(true);
                        return;
                    }
                    if (v2.isDataFlavorSupported(InfoAnnotationTransferable.FLAVOR)) {
                        param1.acceptDrop(1);
                        v32 = (InfoAnnotationTransferable)v2.getTransferData(InfoAnnotationTransferable.FLAVOR);
                        AbstractModelType v4 = ((InfoAnnotationTransferable)v32).getSource();
                        AbstractRuleEditor v5 = null;
                        if (v4 instanceof ClassModelInfo) {
                            v5 = ProjectTree2.this.createItemGroup((ClassModelInfo)v4);
                        } else if (v4 instanceof RuleCheckDescriptor) {
                            v5 = ProjectTree2.this.convertToMember((RuleCheckDescriptor)v4);
                        } else if (v4 instanceof InfoFieldTransferable) {
                            v5 = ProjectTree2.this.createMatchEntry((InfoFieldTransferable)v4);
                        }
                        if (v5 != null) {
                            ProjectTree2.this.setModel(v5);
                            if (v5.getMessage().isEmpty()) {
                                String v6 = ((RuleCheckDescriptor)v32).getName();
                                if (v5.isEnabled()) {
                                    v6 = v6.replace(".", "\\.");
                                }
                                v5.setMessage(v6);
                                SwingUtilities.invokeLater(() -> ProjectTree2.this.itemFilter.createMenuItems());
                            }
                            param1.dropComplete(true);
                        }
                    }
                }
                catch (UnsupportedFlavorException | IOException exception) {}
            }
            param1.rejectDrop();
        }
    }

    public static abstract class NodeAction
    extends AbstractAction {
        public abstract void acceptNode(AbstractModelTreeNode var1);
    }

    public static class DisplayOptions {
        private boolean moveItems = false;
        private boolean copyItems = false;
        private boolean deleteItems = false;
        private boolean renameItems = false;
        private boolean excludeItems = false;
        private boolean includeItems = false;
        private boolean showResources = false;
        private boolean showMembers = false;

        public DisplayOptions setMoveItems(boolean param1) {
            this.moveItems = param1;
            return this;
        }

        public DisplayOptions setCopyItems(boolean param1) {
            this.copyItems = param1;
            return this;
        }

        public DisplayOptions setDeleteItems(boolean param1) {
            this.deleteItems = param1;
            return this;
        }

        public DisplayOptions setExcludeItems(boolean param1) {
            this.excludeItems = param1;
            return this;
        }

        public DisplayOptions setIncludeItems(boolean param1) {
            this.includeItems = param1;
            return this;
        }

        public DisplayOptions setShowResources(boolean param1) {
            this.showMembers = param1;
            return this;
        }

        public static DisplayOptions withDefaults() {
            DisplayOptions v0 = new DisplayOptions();
            v0.renameItems = true;
            return v0;
        }

        public static DisplayOptions copy() {
            DisplayOptions v0 = new DisplayOptions();
            v0.moveItems = true;
            v0.copyItems = true;
            v0.deleteItems = false;
            v0.renameItems = false;
            v0.excludeItems = false;
            v0.includeItems = true;
            v0.showResources = false;
            v0.showMembers = true;
            return v0;
        }
    }
}

