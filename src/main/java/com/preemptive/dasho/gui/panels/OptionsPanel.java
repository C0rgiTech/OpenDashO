package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.LookAndFeelHelper;
import com.preemptive.dasho.gui.controls.OptionNode;
import com.preemptive.dasho.gui.controls.OutputArea;
import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.project.rules.ProjectPlatform;
import com.preemptive.dasho.support.concurrent.RefreshListener;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Point;
import java.util.Enumeration;
import java.util.HashMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.event.TreeWillExpandListener;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.plaf.basic.BasicTreeUI;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.ExpandVetoException;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;

public final class OptionsPanel
extends HelpContentView
implements ProjectListener {
    private static final int dividerLocation;
    private static final Dimension preferredPanelSize;
    private static final Dimension minimumPanelSize;
    private final HashMap<JComponent, OptionNode> nodeCache = new HashMap();
    private final Color backgroundSelectionColor = UIManager.getColor("controlShadow");
    private final DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode("Standard Options Root");
    private final DefaultMutableTreeNode optionsRootNode = new DefaultMutableTreeNode("Android Options Root");
    private final JTree tree = new JTree(this.rootNode){
        {
            this.setUI(new BasicTreeUI(){

                @Override
                public boolean shouldPaintExpandControl(TreePath param1, int param2, boolean param3, boolean param4, boolean param5) {
                    return false;
                }
            });
            this.setRootVisible(false);
            this.setRowHeight(0);
            this.setVisibleRowCount(1);
            this.setShowsRootHandles(false);
            this.getSelectionModel().setSelectionMode(1);
            this.setCellRenderer(new DefaultTreeCellRenderer(){
                {
                    this.setOpenIcon(null);
                    this.setClosedIcon(null);
                    this.setLeafIcon(null);
                }
            });
            this.addTreeWillExpandListener(new TreeWillExpandListener(){

                @Override
                public void treeWillCollapse(TreeExpansionEvent param1) throws ExpandVetoException {
                    throw new ExpandVetoException(param1);
                }

                @Override
                public void treeWillExpand(TreeExpansionEvent param1) {
                }
            });
        }
    };
    private final JPanel optionsPanel = new JPanel(new CardLayout()){
        {
            this.setOpaque(false);
            this.setBorder(new MatteBorder(0, 0, 1, 0, OptionsPanel.this.backgroundSelectionColor));
        }
    };
    private final JPanel helpPanel = new JPanel(new BorderLayout()){
        {
            this.setBorder(new MatteBorder(0, 0, 0, 1, OptionsPanel.this.backgroundSelectionColor));
            this.setBackground(LookAndFeelHelper.stripAlpha(OptionsPanel.this.tree.getBackground()));
            this.add((Component)new JScrollPane(OptionsPanel.this.tree){
                {
                    this.setBorder(new EmptyBorder(0, 0, 0, 0));
                    this.setHorizontalScrollBarPolicy(31);
                }
            }, "Center");
            this.setMinimumSize(preferredPanelSize);
            this.setPreferredSize(preferredPanelSize);
            this.setMaximumSize(minimumPanelSize);
        }
    };
    private final JSplitPane splitPane = new JSplitPane(0){
        {
            BasicSplitPaneDivider v3;
            if (this.getUI() instanceof BasicSplitPaneUI && (v3 = ((BasicSplitPaneUI)this.getUI()).getDivider()) != null) {
                v3.setBorder(null);
            }
            this.setBorder(new EmptyBorder(0, 0, 0, 0));
            this.setOneTouchExpandable(true);
        }
    };
    private final OutputArea outputArea;

    public final Component getComponentAtPoint(Point param1) {
        Component v2 = SwingUtilities.getDeepestComponentAt(this, param1.x, param1.y);
        return v2 != null && !SwingUtilities.isDescendingFrom(v2, this.helpPanel) && !SwingUtilities.isDescendingFrom(v2, this.optionsPanel) ? v2 : null;
    }

    public OptionsPanel(OutputArea param1) {
        super(new BorderLayout());
        this.setBorder(new MatteBorder(1, 0, 0, 0, this.backgroundSelectionColor));
        this.add((Component)this.helpPanel, "Before");
        JPanel v2 = new JPanel();
        v2.setLayout(new BorderLayout(1, 1));
        v2.add((Component)this.splitPane, "Center");
        this.add((Component)v2, "Center");
        this.outputArea = param1;
        this.helpContextChanged(ProjectPlatform.STANDARD);
    }

    @Override
    public void initialize() {
        this.outputArea.showMessages();
        int v1 = UiMetrics.getLineHeightOf(this);
        this.tree.setBorder(new EmptyBorder(v1, v1, v1, v1));
        this.splitPane.setTopComponent(this.optionsPanel);
        this.splitPane.setBottomComponent(this.outputArea);
        this.splitPane.setDividerSize(v1);
        this.tree.addTreeSelectionListener(new TreeSelectionListener(){

            @Override
            public void valueChanged(TreeSelectionEvent param1) {
                OptionsPanel optionsPanel = OptionsPanel.this;
                optionsPanel.expandNode((DefaultMutableTreeNode)optionsPanel.tree.getLastSelectedPathComponent());
            }
        });
        this.refresh();
    }

    @Override
    public void refresh() {
        int v1 = this.optionsPanel.getComponentCount();
        for (int v2 = 0; v2 < v1; ++v2) {
            Component v3 = this.optionsPanel.getComponent(v2);
            if (!v3.isVisible()) continue;
            if (!(v3 instanceof HelpContentView)) break;
            ((HelpContentView)v3).refresh();
            break;
        }
    }

    @Override
    public void setProject2(Project param1) {
        this.helpContextChanged(param1.isMode() ? ProjectPlatform.ANDROID : ProjectPlatform.STANDARD);
    }

    @Override
    public void projectClosed(Project param1) {
    }

    public final DefaultMutableTreeNode getRootNode() {
        return this.rootNode;
    }

    public final DefaultMutableTreeNode getOptionsRootNode() {
        return this.optionsRootNode;
    }

    private final DefaultMutableTreeNode getSelectedNode() {
        return (DefaultMutableTreeNode)this.tree.getModel().getRoot();
    }

    public final DefaultMutableTreeNode createNode(DefaultMutableTreeNode param1, String param2, JComponent param3) {
        OptionNode v4 = this.nodeCache.get(param3);
        if (v4 == null) {
            v4 = new OptionNode(param2, param3);
            this.nodeCache.put(param3, v4);
            this.optionsPanel.add((Component)param3, v4.getUniqueId());
        }
        DefaultMutableTreeNode v5 = new DefaultMutableTreeNode(v4);
        param1.add(v5);
        return v5;
    }

    public final void buildTree() {
        this.selectPath(new TreePath(this.getSelectedNode()));
    }

    private final void selectPath(TreePath param1) {
        TreeNode v2 = (TreeNode)param1.getLastPathComponent();
        if (v2.getChildCount() >= 0) {
            Enumeration<? extends TreeNode> v3 = v2.children();
            while (v3.hasMoreElements()) {
                TreeNode v4 = v3.nextElement();
                TreePath v5 = param1.pathByAddingChild(v4);
                this.selectPath(v5);
            }
        }
        this.tree.expandPath(param1);
    }

    public final void expandNode(DefaultMutableTreeNode param1) {
        if (param1 == null) {
            this.expandNode((DefaultMutableTreeNode)this.getSelectedNode().getChildAt(0));
        } else {
            Object v3;
            var v2 = param1.getUserObject();
            if (v2 instanceof OptionNode) {
                v3 = (OptionNode)v2;
                JComponent v4 = ((OptionNode)v3).getComponent();
                if (v4.isVisible()) {
                    v4.setVisible(true);
                } else {
                    ((CardLayout)this.optionsPanel.getLayout()).show(this.optionsPanel, ((OptionNode)v3).getUniqueId());
                }
                if (v4 instanceof RefreshListener) {
                    ((RefreshListener)((Object)v4)).addProperty();
                }
                v4.requestDefaultFocus();
            }
            if (param1 != this.tree.getLastSelectedPathComponent()) {
                v3 = new TreePath(((DefaultTreeModel)this.tree.getModel()).getPathToRoot(param1));
                this.tree.scrollPathToVisible((TreePath)v3);
                this.tree.setSelectionPath((TreePath)v3);
            }
        }
    }

    private final void helpContextChanged(ProjectPlatform param1) {
        DefaultMutableTreeNode v3;
        ConsolePanel v2 = this.outputArea.getConsolePanel();
        switch (param1) {
            case ANDROID: {
                v3 = this.optionsRootNode;
                this.splitPane.setBottomComponent(v2);
                v2.setLogging(false);
                break;
            }
            default: {
                this.splitPane.setBottomComponent(this.outputArea);
                this.outputArea.reset();
                v3 = this.rootNode;
            }
        }
        this.tree.setModel(new DefaultTreeModel(v3));
    }

    static {
        Platform v0 = PlatformUtils.getInstance();
        dividerLocation = v0.isWindows() ? 115 : 150;
        preferredPanelSize = new Dimension(dividerLocation, 100);
        minimumPanelSize = new Dimension(dividerLocation, Integer.MAX_VALUE);
    }
}
