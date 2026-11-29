package com.preemptive.dasho.gui.panels;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Action;
import javax.swing.JTextArea;

import com.preemptive.dasho.project.model.AbstractPatternRule;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.gui.controls.ClassTreeItem;
import com.preemptive.dasho.gui.controls.ClassTreeNode2;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.HtmlTreeCellRenderer;
import com.preemptive.dasho.gui.controls.IconTreeNode;
import com.preemptive.dasho.gui.controls.MemberTreeNode;
import com.preemptive.dasho.gui.controls.MemberTreeNode2;
import com.preemptive.dasho.bytecode.model.BytecodeFieldModel;
import com.preemptive.dasho.gui.controls.PackageTreeNode;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.ToolTipManager;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.MutableTreeNode;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

public final class ClassTreePanel
extends HelpContentView {
    private final JTree classTree = new JTree(){
        {
            this.setName("ClassTree");
            this.setCellRenderer(new HtmlTreeCellRenderer());
            this.setRowHeight(0);
            this.setVisibleRowCount(1);
            this.setRootVisible(false);
            this.setShowsRootHandles(true);
            ToolTipManager.sharedInstance().registerComponent(this);
            this.setLargeModel(true);
        }

        @Override
        public String getToolTipText(MouseEvent param1) {
            if (param1 == null) {
                return null;
            }
            TreePath v2 = this.getPathForLocation(param1.getX(), param1.getY());
            if (v2 != null) {
                return ((IconTreeNode)v2.getLastPathComponent()).getTooltipText();
            }
            return null;
        }
    };

    public ClassTreePanel() {
        super(new GridBagLayout());
        this.clearTree();
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.add((Component)ClassTreePanel.e((String)"Results", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth());
        this.add((Component)new JScrollPane(this.classTree), new GridBagConstraintsBuilder(1, 0).fillHorizontal().expandBoth().insetBottomSides(v1));
        ResourceBundleHelper.localizeComponent("Results", this);
    }

    public void clearTree() {
        this.classTree.setModel(new DefaultTreeModel(new PackageTreeNode(null)));
    }

    public void populateTree(Set<ClassInfo> param1, Project param2) {
        if (param1 == null || param1.isEmpty()) {
            this.clearTree();
        } else {
            this.classTree.setModel(ClassTreePanel.buildTreeModel(param1, param2));
            TreePath v3 = new TreePath(this.classTree.getModel().getRoot());
            TreeNode v4 = (TreeNode)v3.getLastPathComponent();
            if (v4.getChildCount() >= 0) {
                Enumeration<? extends TreeNode> v5 = v4.children();
                while (v5.hasMoreElements()) {
                    TreeNode v6 = v5.nextElement();
                    TreePath v7 = v3.pathByAddingChild(v6);
                    this.classTree.expandPath(v7);
                }
            }
            this.classTree.expandPath(v3);
        }
    }

    @Override
    public void refresh() {
        IconTreeNode v1 = (IconTreeNode)this.classTree.getModel().getRoot();
        this.classTree.setEnabled(v1 != null && v1.getChildCount() > 0);
    }

    /*
     * WARNING - void declaration
     */
   private static TreeModel buildTreeModel(Set<ClassInfo> param0, Project param1) {
      TreeSet<ClassTreeItem> v2 = new TreeSet<ClassTreeItem>();

      for (ClassInfo v4 : param0) {
         if (!AbstractPatternRule.matchesTypeList(param1.getRuleList(), v4)) {
            String v5 = "";
            String v6 = v4.getSimpleName();
            int v7 = v6.lastIndexOf(46);
            if (v7 >= 0) {
               v5 = v6.substring(0, v7);
            }

            ClassTreeItem v8 = null;

            for (ClassTreeItem v10 : v2) {
               if (v5.equals(v10.getDisplayName())) {
                  v8 = v10;
                  break;
               }
            }

            if (v8 == null) {
               v8 = new ClassTreeItem(v5);
               v2.add(v8);
            }

            v8.setClassNode(v4);
         }
      }

      PackageTreeNode var11 = new PackageTreeNode(null);

      for (ClassTreeItem var13 : v2) {
         if (!var13.getDisplayName().startsWith("com.preemptive.instrumentation.")) {
            PackageTreeNode var14 = new PackageTreeNode(var13.getDisplayName());

            for (ClassInfo var16 : var13) {
               var14.add(createClassNode(var16));
            }

            if (var14.getChildCount() > 0) {
               var11.add(var14);
            }
         }
      }

      return new DefaultTreeModel(var11);
   }

    private static IconTreeNode createClassNode(ClassInfo param0) {
        ClassTreeNode2 v1 = new ClassTreeNode2(param0);
        ArrayList<BytecodeFieldModel> v2 = new ArrayList<BytecodeFieldModel>(param0.getMethods());
        Collections.sort(v2);
        for (BytecodeFieldModel obfuscationRule : v2) {
            v1.add(new MemberTreeNode(obfuscationRule));
        }
        ArrayList<BytecodeMethodModel> v3 = new ArrayList<BytecodeMethodModel>(param0.getFields());
        Collections.sort(v3);
        Iterator iterator = v3.iterator();
        while (iterator.hasNext()) {
            BytecodeMethodModel v5 = (BytecodeMethodModel)iterator.next();
            v1.add(new MemberTreeNode2(v5));
        }
        return v1;
    }


    private static JComponent e(String param0, int param1, int param2) {
        JTextArea v3 = new JTextArea(param0, param1, param2);
        v3.setLineWrap(true);
        v3.setWrapStyleWord(true);
        return new JScrollPane(v3);
    }
}
