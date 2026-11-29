package com.preemptive.dasho;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.AbstractHelpAction;
import com.preemptive.dasho.AbstractPropertyModel;
import com.preemptive.dasho.AbstractRuleTreeView;
import com.preemptive.dasho.BuilderPanel;
import com.preemptive.dasho.ClassNameEntryAction;
import com.preemptive.dasho.DocumentFileType;
import com.preemptive.dasho.DoubleClickMouseListener;
import com.preemptive.dasho.FileIconRegistry;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.GridBagConstraintsBuilder;
import com.preemptive.dasho.HelpContentView;
import com.preemptive.dasho.HelpFileList;
import com.preemptive.dasho.LibraryPathElement;
import com.preemptive.dasho.LibraryScanner;
import com.preemptive.dasho.ListModelAdapter;
import com.preemptive.dasho.MainWindow;
import com.preemptive.dasho.PopupMenuMouseListener;
import com.preemptive.dasho.Project;
import com.preemptive.dasho.ProjectListener;
import com.preemptive.dasho.ProjectPropertySource;
import com.preemptive.dasho.ProjectTree;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.RuleFilter;
import com.preemptive.dasho.RuleFilteringVisitor;
import com.preemptive.dasho.RuleTreeNode;
import com.preemptive.dasho.UiEventCallback;
import com.preemptive.dasho.UiMetrics;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.util.Collection;
import java.util.Comparator;
import java.util.stream.Collectors;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;

public final class InputSupportPanel2
extends HelpContentView
implements UiEventCallback,
ProjectListener {
    /** CFR dropped this helper; passthrough keeps the call chain compiling. */
    /** CFR dropped this helper; rebuild the labelled button. */
    private static final Comparator ENTRY_COMPARATOR = new Comparator(){

        public int compare(Object param1, Object param2) {
            if (((LibraryPathElement)((Object)param2)).getHandler() != null) {
                return ((LibraryPathElement)((Object)param1)).getLocation().compareTo(((LibraryPathElement)((Object)param2)).getLocation()) | ((LibraryPathElement)((Object)param1)).getHandler().compareTo(((LibraryPathElement)((Object)param2)).getHandler());
            }
            return ((LibraryPathElement)((Object)param1)).getLocation().compareTo(((LibraryPathElement)((Object)param2)).getLocation());
        }
    };
    private boolean updating;
    private final JPopupMenu treePopupMenu = new JPopupMenu();
    private final ListModelAdapter<LibraryPathElement> pathsModel = new ListModelAdapter();
    private final HelpFileList listModel = new HelpFileList(this, this.pathsModel){

        @Override
        public Object createEntry(File param1, File param2) {
            return new LibraryPathElement(FileUtils.getRelativePathOrAbsolute(param1, param2), "none", null);
        }

        @Override
        public boolean containsEntry(Object param1) {
            return InputSupportPanel2.this.pathsModel.containsUsing(param1, ENTRY_COMPARATOR);
        }

        @Override
        public int getImportIndex(Object param1) {
            return InputSupportPanel2.this.pathsModel.indexOfUsing(param1, ENTRY_COMPARATOR);
        }
    };
    private int iconTextGap;
    private final ProjectPropertySource entryRenderer = new ProjectPropertySource(){

        @Override
        public Component getListCellRendererComponent(JList param1, Object param2, int param3, boolean param4, boolean param5) {
            super.renderEntry(param1, param2, param3, param4, param5, true);
            LibraryPathElement v6 = (LibraryPathElement)((Object)param2);
            this.setIcon(FileIconRegistry.forPathElement(v6, "InputPathElementPropEditor"));
            this.setIconTextGap(InputSupportPanel2.this.iconTextGap);
            return this;
        }
    };
    private final Action upAction = ResourceBundleHelper.localizeAction("Input.UpAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = InputSupportPanel2.this.pathsModel.moveUp(InputSupportPanel2.this.listModel.getSelectedIndex());
            InputSupportPanel2.this.listModel.setSelectedIndex(v2);
            InputSupportPanel2.this.listModel.ensureIndexIsVisible(v2);
            InputSupportPanel2.this.refresh();
            InputSupportPanel2.this.updateActions();
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 & InputSupportPanel2.scrollToList(InputSupportPanel2.this.listModel) > 0);
        }
    });
    private final Action downAction = ResourceBundleHelper.localizeAction("Input.DownAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = InputSupportPanel2.this.pathsModel.moveDown(InputSupportPanel2.this.listModel.getSelectedIndex());
            InputSupportPanel2.this.listModel.setSelectedIndex(v2);
            InputSupportPanel2.this.listModel.ensureIndexIsVisible(v2);
            InputSupportPanel2.this.refresh();
            InputSupportPanel2.this.updateActions();
        }

        @Override
        public void setEnabled(boolean param1) {
            int v2 = InputSupportPanel2.scrollToList(InputSupportPanel2.this.listModel);
            super.setEnabled(param1 & v2 >= 0 && v2 != InputSupportPanel2.this.pathsModel.size() - 1);
        }
    });
    private final Action newAction = ResourceBundleHelper.localizeAction("Input.NewAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = InputSupportPanel2.this.pathsModel.addAndGetIndex(new LibraryPathElement("New Path", "none", null));
            InputSupportPanel2.this.listModel.setSelectedIndex(v2);
            InputSupportPanel2.this.listModel.ensureIndexIsVisible(v2);
            InputSupportPanel2.this.refresh();
            InputSupportPanel2.this.updateActions();
            InputSupportPanel2.this.editAction.actionPerformed(null);
        }
    });
    private final Action addAction = ResourceBundleHelper.localizeAction("Input.AddAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            InputSupportPanel2.this.addEntries();
        }
    });
    private final Action removeAction = ResourceBundleHelper.localizeAction("Input.RemoveAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            if (InputSupportPanel2.getSelectedListIndex(InputSupportPanel2.this.listModel, InputSupportPanel2.this.pathsModel)) {
                InputSupportPanel2.this.updateActions();
                InputSupportPanel2.this.clearContent();
            }
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 & InputSupportPanel2.this.listModel.getSelectedIndex() >= 0);
        }
    });
    private final PropertyChangeListener pathChangeListener = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            InputSupportPanel2.this.updateActions();
        }
    };
    private Action editAction = new AbstractHelpAction(this, this.pathChangeListener){

        @Override
        public AbstractPropertyModel access$createEditor() {
            return new ClassNameEntryAction(InputSupportPanel2.this.getSelectedEntry(), InputSupportPanel2.this.pathsModel, InputSupportPanel2.this.listModel.getSelectedIndex(), InputSupportPanel2.this);
        }

        @Override
        public int access$getRowCount() {
            return InputSupportPanel2.this.listModel.getSelectedIndex();
        }

        @Override
        public void access$updateButtons() {
            InputSupportPanel2.this.clearContent();
        }
    };
    private final RuleFilteringVisitor pathTree;
    private final ProjectTree.TreeNodeAction refreshAction = ResourceBundleHelper.localizeAction("Input.RefreshAction", new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            InputSupportPanel2.this.clearContent();
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(true);
        }
    });
    private final BuilderPanel headerPanel = new BuilderPanel();
    private LibraryScanner pendingSource;

    private final LibraryPathElement getSelectedEntry() {
        int v1 = this.listModel.getSelectedIndex();
        if (v1 >= 0) {
            return (LibraryPathElement)((Object)this.pathsModel.get(v1));
        }
        return null;
    }

    public InputSupportPanel2() {
        super(new BorderLayout());
        this.listModel.setCellRenderer(this.entryRenderer);
        this.pathTree = new RuleFilteringVisitor(RuleFilter.NONE);
        this.pathTree.addTreeSelectionListener(new TreeSelectionListener(){

            @Override
            public void valueChanged(TreeSelectionEvent param1) {
                InputSupportPanel2.this.updateTreeSelection();
            }
        });
        this.headerPanel.setOpaque(false);
        this.headerPanel.configureStretch(false, false);
        this.headerPanel.setHorizontalLayout(false);
        this.headerPanel.setVerticalLayout(false);
        this.listModel.addMouseListener(new DoubleClickMouseListener(){

            @Override
            public void mouseClicked(MouseEvent param1) {
                if (this.isDoubleClick(param1)) {
                    InputSupportPanel2.this.editAction.actionPerformed(null);
                }
            }
        });
        this.listModel.addKeyListener(new KeyAdapter(){

            @Override
            public void keyPressed(KeyEvent param1) {
                if (10 == param1.getKeyCode()) {
                    InputSupportPanel2.this.editAction.actionPerformed(null);
                }
            }
        });
        ResourceBundleHelper.localizeAction("Input.PropertiesAction", this.editAction);
    }

    @Override
    public void initialize() {
        this.listModel.setCellRenderer(this.entryRenderer);
        int v1 = UiMetrics.getLineHeightOf(this);
        this.headerPanel.setGap(v1);
        this.headerPanel.setBorder(new EmptyBorder(0, v1, v1, v1));
        this.add((Component)this.headerPanel, "Center");
        this.add((Component)InputSupportPanel2.createFieldLabel("Input", v1, v1), "North");
        this.headerPanel.getPrimaryComponent().newItem().addComponentSpanned(new JScrollPane(this.pathTree)).setColumnSpan(3).addComponentSpanned(this.createListPanel()).setColumnSpan(4).finishRow();
        this.listModel.getInputMap().put(KeyStroke.getKeyStroke(127, 0), "X-delete");
        this.listModel.getActionMap().put("X-delete", this.removeAction);
        this.addSelectionListener();
        this.createListPopupMenu();
        this.createTreePopupMenu();
        ResourceBundleHelper.localizeComponent("Input", this.headerPanel);
    }

    private final JPanel createListPanel() {
        int v1 = UiMetrics.getLineHeightOf(this);
        int v2 = UiMetrics.getCharWidth(this);
        JPanel v3 = new JPanel(new GridBagLayout());
        v3.setOpaque(false);
        v3.add((Component)new JScrollPane(this.listModel), new GridBagConstraintsBuilder(0, 0).expandBoth().fillHorizontal().gridSize(5, 2));
        v3.add((Component)InputSupportPanel2.y((JComponent)InputSupportPanel2.i((String)"New", (Action)this.newAction)), new GridBagConstraintsBuilder(0, 2).fillBoth().anchorNorth().insetBottomLeft(v1));
        v3.add((Component)InputSupportPanel2.y((JComponent)InputSupportPanel2.i((String)"Add", (Action)this.addAction)), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetBottomLeft(v1));
        v3.add((Component)InputSupportPanel2.createRowPanel((JButton)InputSupportPanel2.i((String)"Up", (Action)this.upAction), (JButton)InputSupportPanel2.i((String)"Down", (Action)this.downAction), (int)v2), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v3.add((Component)InputSupportPanel2.y((JComponent)InputSupportPanel2.i((String)"Edit", (Action)this.editAction)), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v3.add((Component)InputSupportPanel2.y((JComponent)InputSupportPanel2.i((String)"Remove", (Action)this.removeAction)), new GridBagConstraintsBuilder(4, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        this.entryRenderer.setIconTextGap(UiMetrics.getLineHeightOf(this.listModel));
        this.listModel.getInputMap().put(KeyStroke.getKeyStroke(127, 0), "X-delete");
        this.listModel.getActionMap().put("X-delete", this.removeAction);
        return v3;
    }

    private final void addSelectionListener() {
        this.listModel.addListSelectionListener(new ListSelectionListener(){

            @Override
            public void valueChanged(ListSelectionEvent param1) {
                InputSupportPanel2.this.refresh();
            }
        });
    }

    private final void createListPopupMenu() {
        JPopupMenu v1 = new JPopupMenu();
        v1.add(new JMenuItem(this.newAction));
        v1.add(new JMenuItem(this.addAction));
        JMenuItem v2 = new JMenuItem(this.editAction);
        AbstractRuleTreeView.registerMenuItem(v2);
        v1.add(v2);
        v1.addSeparator();
        v1.add(new JMenuItem(this.upAction));
        v1.add(new JMenuItem(this.downAction));
        v1.add(new JMenuItem(this.removeAction));
        this.listModel.addMouseListener(new PopupMenuMouseListener(v1));
    }

    private final void createTreePopupMenu() {
        this.treePopupMenu.add(new JMenuItem(this.refreshAction));
        this.pathTree.addMouseListener(new PopupMenuMouseListener(this.treePopupMenu){

            @Override
            public void showPopup(JPopupMenu param1, Component param2, int param3, int param4) {
                InputSupportPanel2.this.refreshAction.updateTree(null);
                super.showPopup(param1, param2, param3, param4);
            }
        });
    }

    @Override
    public void projectClosed(Project param1) {
        param1.setClassPathEntries(this.pathsModel.snapshot());
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.updating = true;
            this.entryRenderer.setProject(param1);
            if (param1 == null) {
                this.listModel.setEnabled(false);
                this.pathsModel.clear();
            } else {
                param1.addPropertyChangeListener("file", new PropertyChangeListener(){

                    @Override
                    public void propertyChange(PropertyChangeEvent param1) {
                        InputSupportPanel2.this.listModel.repaint();
                    }
                });
                this.listModel.setEnabled(true);
                this.pathsModel.clear();
                this.pathsModel.addAll((Collection)param1.getClassPathEntries());
            }
            this.refresh();
            return;
        }
        finally {
            this.updating = false;
        }
    }

    @Override
    public void setVisible(boolean param1) {
        super.setVisible(param1);
        if (param1 && this.pendingSource != null) {
            this.setTreeSource(this.pendingSource);
            this.refresh();
            this.pendingSource = null;
        }
    }

    public void setTreeSource(LibraryScanner param1) {
        if (this.isVisible()) {
            this.pathTree.visit(param1);
            this.refresh();
            this.updateTreeSelection();
        } else {
            this.pathTree.resetModel();
            this.pendingSource = param1;
        }
    }

    @Override
    public void updateActions() {
        if (!this.updating) {
            super.updateActions();
        }
    }

    private final void updateTreeSelection() {
    }

    @Override
    public void setModel(LibraryScanner param1) {
        this.setTreeSource(param1);
    }

    @Override
    public void refresh() {
        this.listModel.setEnabled(contentLock && this.getProject() != null);
        boolean v1 = this.listModel.isEnabled();
        this.newAction.setEnabled(v1);
        this.removeAction.setEnabled(v1);
        this.addAction.setEnabled(v1);
        this.upAction.setEnabled(v1);
        this.downAction.setEnabled(v1);
        this.editAction.setEnabled(v1);
    }

    private final void addEntries() {
        String[] v1 = this.resolveSection("Add Input Entries", DocumentFileType.DOX_SUB_E_Y);
        if (v1 != null) {
            this.getProject();
            boolean v2 = false;
            int v3 = -1;
            for (String v6 : v1) {
                LibraryPathElement v7 = new LibraryPathElement(v6, "none");
                v2 |= this.pathsModel.containsUsing(v7, ENTRY_COMPARATOR);
                v3 = this.pathsModel.indexOfUsing(v7, ENTRY_COMPARATOR);
            }
            if (v3 >= 0) {
                this.listModel.setSelectedIndex(v3);
                this.listModel.ensureIndexIsVisible(v3);
            }
            if (v2) {
                this.refresh();
                this.updateActions();
                this.clearContent();
            }
        }
    }

    @Override
    public void clearContent() {
        MainWindow v1 = this.getMainWindow();
        if (v1 != null) {
            if (this.pathsModel != null && this.pathsModel.size() > 0) {
                v1.getProject().setClassPathEntriesForList(null);
                v1.getProject().setClassPathEntriesForList(this.pathsModel.stream().map(param0 -> param0.getLocation()).collect(Collectors.toList()));
            } else {
                v1.getProject().setClassPathEntriesForList(null);
            }
            v1.handleWindowClosing();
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

