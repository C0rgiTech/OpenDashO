package com.preemptive.dasho;

import com.preemptive.dasho.HierarchyTreeNode;
import com.preemptive.dasho.RuleTreeNode;
import com.preemptive.dasho.ShelfTreeCellRenderer;
import java.awt.Rectangle;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.DragGestureEvent;
import java.awt.dnd.DragGestureListener;
import java.awt.dnd.DragSource;
import java.awt.dnd.DragSourceContext;
import java.awt.dnd.DragSourceDragEvent;
import java.awt.dnd.DragSourceDropEvent;
import java.awt.dnd.DragSourceEvent;
import java.awt.dnd.DragSourceListener;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.JTree;
import javax.swing.JViewport;
import javax.swing.ToolTipManager;
import javax.swing.event.TreeModelEvent;
import javax.swing.event.TreeModelListener;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

public abstract class ProjectTree<T>
extends JTree {
    private boolean stateValid;
    private TreeModelListener modelListener = new TreeModelListener(){

        @Override
        public void treeNodesChanged(TreeModelEvent param1) {
            if (!ProjectTree.this.stateValid) {
                RuleTreeNode v2 = (RuleTreeNode)param1.getTreePath().getLastPathComponent();
                for (int v6 : param1.getChildIndices()) {
                    RuleTreeNode v7 = (RuleTreeNode)v2.getChildAt(v6);
                    if (!v7.isSelected()) continue;
                    ProjectTree.setStateValid(ProjectTree.this, true);
                }
            }
        }

        @Override
        public void treeNodesInserted(TreeModelEvent param1) {
        }

        @Override
        public void treeNodesRemoved(TreeModelEvent param1) {
        }

        @Override
        public void treeStructureChanged(TreeModelEvent param1) {
        }
    };

    public abstract void setRootObject(T var1);

    public ProjectTree() {
        this.resetModel();
        this.setCellRenderer(new ShelfTreeCellRenderer());
        this.setRowHeight(0);
        this.setVisibleRowCount(1);
        this.setRootVisible(false);
        this.setShowsRootHandles(true);
        ToolTipManager.sharedInstance().registerComponent(this);
        DragSource v1 = DragSource.getDefaultDragSource();
        v1.createDefaultDragGestureRecognizer(this, 1, new TreeDragHandler());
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
    public void setModel(TreeModel param1) {
        TreeModel v2 = this.getModel();
        if (v2 != null) {
            v2.removeTreeModelListener(this.modelListener);
        }
        param1.addTreeModelListener(this.modelListener);
        super.setModel(param1);
        this.stateValid = false;
    }

    public boolean areAllNodesExpanded() {
        DefaultMutableTreeNode v1 = (DefaultMutableTreeNode)this.getModel().getRoot();
        return v1 == null || v1.getChildCount() == 0;
    }

    public void clearState() {
        this.stateValid = false;
        ((RuleTreeNode)this.getModel().getRoot()).selectDescendants(false);
    }

    public List<RuleTreeNode> getSelectedNodes() {
        ArrayList<RuleTreeNode> v1 = new ArrayList<RuleTreeNode>();
        ((RuleTreeNode)this.getModel().getRoot()).collectSelected(v1);
        return v1;
    }

    public boolean isStateValid() {
        return this.stateValid;
    }

    public void toggleExpansion() {
        if (this.stateValid) {
            this.areChildrenExpanded((RuleTreeNode)this.getModel().getRoot());
        }
    }

    private final boolean areChildrenExpanded(RuleTreeNode param1) {
        for (int v2 = 0; v2 < param1.getChildCount(); ++v2) {
            TreeNode v3 = param1.getChildAt(v2);
            if (!(v3 instanceof RuleTreeNode)) continue;
            RuleTreeNode v4 = (RuleTreeNode)v3;
            if (!v4.getAllowsChildren() && v4.isSelected()) {
                this.restoreExpansion(v4);
                return true;
            }
            if (this.areChildrenExpanded(v4)) {
                return true;
            }
            if (!v4.isSelected()) continue;
            this.restoreExpansion(v4);
            return true;
        }
        return false;
    }

    private final void restoreExpansion(RuleTreeNode param1) {
        TreePath v2 = new TreePath(param1.getPath());
        this.expandPath(v2);
        Rectangle v3 = this.getPathBounds(v2);
        if (v3 != null) {
            v3.width = 1;
            this.scrollRectToVisible(v3);
        }
    }

    @Override
    public String getToolTipText(MouseEvent param1) {
        if (param1 == null) {
            return null;
        }
        TreePath v2 = this.getPathForLocation(param1.getX(), param1.getY());
        if (v2 != null) {
            return ((RuleTreeNode)v2.getLastPathComponent()).getSignature();
        }
        return null;
    }

    public void resetModel() {
        this.setModel(new DefaultTreeModel(new HierarchyTreeNode()));
    }

    public static /* synthetic */ boolean setStateValid(ProjectTree param0, boolean param1) {
        param0.stateValid = param1;
        return param1;
    }

    private class TreeDragHandler
    implements DragGestureListener,
    DragSourceListener {
        private TreeDragHandler() {
        }

        @Override
        public void dragGestureRecognized(DragGestureEvent param1) {
            TreePath v2 = ProjectTree.this.getSelectionPath();
            if (v2 == null) {
                ProjectTree.this.getToolkit().beep();
            } else {
                RuleTreeNode v3 = (RuleTreeNode)v2.getLastPathComponent();
                var v4 = v3.getUserObject();
                if (v4 instanceof Transferable) {
                    param1.startDrag(DragSource.DefaultCopyNoDrop, (Transferable)v4, this);
                }
            }
        }

        @Override
        public void dragDropEnd(DragSourceDropEvent param1) {
        }

        @Override
        public void dragEnter(DragSourceDragEvent param1) {
            DragSourceContext v2 = param1.getDragSourceContext();
            int v3 = param1.getDropAction();
            if ((v3 & 1) != 0) {
                v2.setCursor(DragSource.DefaultCopyDrop);
            } else {
                v2.setCursor(DragSource.DefaultCopyNoDrop);
            }
        }

        @Override
        public void dragExit(DragSourceEvent param1) {
            DragSourceContext v2 = param1.getDragSourceContext();
            v2.setCursor(DragSource.DefaultCopyNoDrop);
        }

        @Override
        public void dragOver(DragSourceDragEvent param1) {
        }

        @Override
        public void dropActionChanged(DragSourceDragEvent param1) {
        }

    }

    public static abstract class TreeNodeAction
    extends AbstractAction {
        public abstract void updateTree(RuleTreeNode var1);
    }
}

