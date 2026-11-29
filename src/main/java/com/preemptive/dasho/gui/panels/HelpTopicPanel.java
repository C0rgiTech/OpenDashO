package com.preemptive.dasho.gui.panels;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextArea;

import com.preemptive.dasho.gui.controls.AnnotationTreeNode;
import com.preemptive.dasho.gui.controls.ClassIconRegistry;
import com.preemptive.dasho.gui.controls.ClassModelInfo;
import com.preemptive.dasho.gui.controls.ClassTreeNode;
import com.preemptive.dasho.gui.controls.DoubleClickMouseListener;
import com.preemptive.dasho.gui.controls.ElementDescription;
import com.preemptive.dasho.project.rules.EntryPointType;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.GroupNodeRef;
import com.preemptive.dasho.gui.controls.HtmlTextConverter;
import com.preemptive.dasho.gui.controls.IconLoader;
import com.preemptive.dasho.gui.controls.InfoAnnotationTransferable;
import com.preemptive.dasho.engine.LibraryScanner;
import com.preemptive.dasho.gui.controls.ListModelAdapter;
import com.preemptive.dasho.gui.controls.MarkupColors;
import com.preemptive.dasho.project.model.ObfuscationEntry;
import com.preemptive.dasho.gui.controls.OptionEditingModel;
import com.preemptive.dasho.gui.controls.PackageTreeNode2;
import com.preemptive.dasho.gui.controls.PopupMenuMouseListener;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ProjectTree;
import com.preemptive.dasho.gui.controls.ProjectTree2;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.project.rules.RuleFilter;
import com.preemptive.dasho.gui.controls.RuleFilteringVisitor;
import com.preemptive.dasho.gui.controls.RuleTreeNode;
import com.preemptive.dasho.gui.controls.UiEventCallback;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.dnd.DropTargetListener;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.Collection;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;

public final class HelpTopicPanel
extends HelpContentView
implements UiEventCallback,
ProjectListener {
    private static final ImageIcon TOPIC_LIST_KEY = IconLoader.loadIcon("Applet16.png");
    private static final ImageIcon TOPIC_TREE_KEY = IconLoader.loadIcon("Servlet16.png");
    private static final ImageIcon SEARCH_FIELD_KEY = IconLoader.loadIcon("Android16.png");
    private static final ImageIcon DETAIL_PANE_KEY = IconLoader.loadIcon("EJB16.png");
    private static final ImageIcon PRINT_BUTTON_KEY = IconLoader.loadIcon("Midlet16.png");
    private static final ImageIcon BACK_BUTTON_KEY = IconLoader.loadIcon("SpringBean16.png");
    private static final ImageIcon FORWARD_BUTTON_KEY = IconLoader.loadIcon("Iappli16.png");
    private static final String HOME_BUTTON_KEY = "&nbsp;&nbsp;" + HtmlTextConverter.colorizeText("\u2731", MarkupColors.infoColor);
    private static final String SPLIT_PANE_KEY = "&nbsp;&nbsp;" + HtmlTextConverter.colorizeText("\u271a ", MarkupColors.successColor);
    private static final String TOOLBAR_KEY = HtmlTextConverter.colorizeText("/", MarkupColors.successColor);
    private static final String SCROLL_PANE_KEY = "&nbsp;&nbsp;" + HtmlTextConverter.colorizeText("\u271a C", MarkupColors.successColor);
    private static final String CONTENT_PANEL_KEY = "&nbsp;&nbsp;" + HtmlTextConverter.colorizeText("\u271a M", MarkupColors.successColor);
    private static final String STATUS_LABEL_KEY = "&nbsp;&nbsp;" + HtmlTextConverter.colorizeText("\u271a C/M", MarkupColors.successColor);
    private static final String POPUP_MENU_KEY = HtmlTextConverter.colorizeText("P", MarkupColors.successColor);
    private static final String LINK_LIST_KEY = HtmlTextConverter.colorizeText("E", MarkupColors.successColor);
    private static final String INDEX_COMBO_KEY = HtmlTextConverter.colorizeText("P/E", MarkupColors.successColor);
    private static final String HELP_SET_KEY = HtmlTextConverter.colorizeText("\u2718", Color.RED);
    private boolean currentIndex;
    private final JPopupMenu topicTree = new JPopupMenu();
    private final ListModelAdapter<ObfuscationEntry> topicList = new ListModelAdapter();
    private int historyIndex;
    private final JList searchField = new JList(this.topicList){
        {
            new DropTarget(this, new ClassFileDropListener());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return HelpTopicPanel.this.topicList.isEmpty() ? this.getPreferredSize() : super.getPreferredScrollableViewportSize();
        }
    };
    private final ListCellRenderer detailPane = new DefaultListCellRenderer(){

        @Override
        public Component getListCellRendererComponent(JList param1, Object param2, int param3, boolean param4, boolean param5) {
            super.getListCellRendererComponent((JList<?>)param1, param2, param3, param4, param5);
            ObfuscationEntry v6 = (ObfuscationEntry)HelpTopicPanel.this.topicList.getElementAt(param3);
            StringBuilder v7 = new StringBuilder("<html>");
            String v8 = v6.getName();
            if (v6.isEnabled()) {
                v7.append(HELP_SET_KEY).append("&nbsp;&nbsp;");
            }
            ElementDescription v9 = new ElementDescription();
            v9.setElement(v8);
            v9.setType(v6.getSupertype());
            v9.setAnnotations(v6.getAnnotations());
            v7.append(v9.toString());
            if (v6.isRegex()) {
                v7.append(HOME_BUTTON_KEY);
            }
            boolean v10 = false;
            switch ((v6.isRenameClass() && v6.isDefaultPackage() ? 1 : 0) + (v6.isRenameMembers() && v6.isRenamePackage() ? 2 : 0)) {
                case 1: {
                    v7.append(SCROLL_PANE_KEY);
                    v10 = true;
                    break;
                }
                case 2: {
                    v7.append(CONTENT_PANEL_KEY);
                    v10 = true;
                    break;
                }
                case 3: {
                    v7.append(STATUS_LABEL_KEY);
                    v10 = true;
                }
            }
            if (v6.getType().getTypeId() == 8) {
                String v11 = "";
                switch ((v6.getFlagAttribute("rpm", false) ? 1 : 0) + (v6.getFlagAttribute("rep", false) ? 2 : 0)) {
                    case 1: {
                        v11 = POPUP_MENU_KEY;
                        break;
                    }
                    case 2: {
                        v11 = LINK_LIST_KEY;
                        break;
                    }
                    case 3: {
                        v11 = INDEX_COMBO_KEY;
                    }
                }
                if (v11.length() > 0) {
                    v7.append(v10 ? TOOLBAR_KEY : SPLIT_PANE_KEY).append(v11);
                }
            }
            this.setText(v7.append("</html>").toString());
            switch (v6.getType().getTypeId()) {
                case 0: {
                    this.setIcon(TOPIC_LIST_KEY);
                    break;
                }
                case 1: {
                    this.setIcon(TOPIC_TREE_KEY);
                    break;
                }
                case 4: {
                    this.setIcon(DETAIL_PANE_KEY);
                    break;
                }
                case 2: {
                    this.setIcon(PRINT_BUTTON_KEY);
                    break;
                }
                case 7: {
                    this.setIcon(SEARCH_FIELD_KEY);
                    break;
                }
                case 6: {
                    this.setIcon(ClassIconRegistry.getClassIcon());
                    break;
                }
                case 3: {
                    this.setIcon(ClassIconRegistry.getDefaultOverlayIcon());
                    break;
                }
                case 5: {
                    this.setIcon(FORWARD_BUTTON_KEY);
                    break;
                }
                case 8: {
                    this.setIcon(BACK_BUTTON_KEY);
                    break;
                }
                default: {
                    throw new IllegalStateException("type = " + v6.getType());
                }
            }
            this.setIconTextGap(HelpTopicPanel.this.historyIndex);
            if (v6.isEnabled()) {
                this.setToolTipText("<html><tt><pre>" + v6.getDescription() + "</pre></tt></html>");
            } else {
                this.setToolTipText("");
            }
            return this;
        }
    };
    private final RuleFilteringVisitor printButton;
    private final PropertyChangeListener backButton = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            HelpTopicPanel.this.topicList.fireContentsChanged(HelpTopicPanel.getSelectedListIndex(HelpTopicPanel.this.searchField), HelpTopicPanel.getSelectedListIndex(HelpTopicPanel.this.searchField));
            HelpTopicPanel.this.updateActions();
        }
    };
    private final Action forwardButton = ResourceBundleHelper.localizeAction("SpecialClasses.PropertiesAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = HelpTopicPanel.getSelectedListIndex(HelpTopicPanel.this.searchField);
            if (v2 >= 0) {
                OptionEditingModel v3 = new OptionEditingModel((ObfuscationEntry)HelpTopicPanel.this.topicList.get(v2));
                v3.addPropertyChangeListener(HelpTopicPanel.this.backButton);
                new TextInputDialog(HelpTopicPanel.this.getMainWindow(), v3).setVisible(true);
            }
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 & HelpTopicPanel.getSelectedListIndex(HelpTopicPanel.this.searchField) >= 0);
        }
    });
    private final Action homeButton = ResourceBundleHelper.localizeAction("SpecialClasses.NewAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            int v2 = HelpTopicPanel.this.topicList.addAndGetIndex(new ObfuscationEntry("", EntryPointType.ALL_MEMBER_CLASS, "", "", (param1.getModifiers() & 1) != 0, false, false));
            HelpTopicPanel.this.searchField.setSelectedIndex(v2);
            HelpTopicPanel.this.searchField.ensureIndexIsVisible(v2);
            HelpTopicPanel.this.refresh();
            HelpTopicPanel.this.updateActions();
            HelpTopicPanel.this.forwardButton.actionPerformed(null);
        }
    });
    private final Action splitPane = ResourceBundleHelper.localizeAction("SpecialClasses.DeleteAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            if (HelpTopicPanel.getSelectedListIndex((JList)HelpTopicPanel.this.searchField, (ListModelAdapter)HelpTopicPanel.this.topicList)) {
                HelpTopicPanel.this.updateActions();
            }
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 & HelpTopicPanel.this.searchField.getSelectedIndex() >= 0);
        }
    });
    private final ProjectTree.TreeNodeAction toolbar = ResourceBundleHelper.localizeAction("SpecialClasses.CreatePackageEntryAction", new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            HelpTopicPanel helpTopicPanel = HelpTopicPanel.this;
            helpTopicPanel.applyClassRule((PackageTreeNode2)helpTopicPanel.getCurrentNode(), HelpTopicPanel.handleAction(param1));
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(HelpTopicPanel.this.searchField.isEnabled() && param1 instanceof PackageTreeNode2 && !((PackageTreeNode2)param1).isDefaultPackage());
        }
    });
    private final ProjectTree.TreeNodeAction contentPanel = ResourceBundleHelper.localizeAction("SpecialClasses.CreateClassEntryAction", new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            HelpTopicPanel helpTopicPanel = HelpTopicPanel.this;
            helpTopicPanel.createRuleForMember((ClassTreeNode)helpTopicPanel.getCurrentNode(), HelpTopicPanel.handleAction(param1));
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(HelpTopicPanel.this.searchField.isEnabled() && param1 instanceof ClassTreeNode);
        }
    });
    private final ProjectTree.TreeNodeAction statusLabel = ResourceBundleHelper.localizeAction("SpecialClasses.CreateAnnotationEntryAction", new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            AnnotationTreeNode v2 = (AnnotationTreeNode)HelpTopicPanel.this.getCurrentNode();
            boolean v3 = HelpTopicPanel.handleAction(param1);
            ObfuscationEntry v4 = HelpTopicPanel.this.createRuleForMember((ClassTreeNode)v2.getParent(), v3);
            if (v4 != null && v4.getAnnotations().isEmpty()) {
                String v5 = v2.toString();
                if (v3) {
                    v5 = v5.replace(".", "\\.");
                }
                v4.setAnnotations(v5);
                SwingUtilities.invokeLater(() -> HelpTopicPanel.this.forwardButton.actionPerformed(null));
            }
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(HelpTopicPanel.this.searchField.isEnabled() && param1 instanceof AnnotationTreeNode);
        }
    });
    private final ProjectTree.TreeNodeAction popupMenu = ResourceBundleHelper.localizeAction("SpecialClasses.RefreshListAction", new ProjectTree.TreeNodeAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            HelpTopicPanel.this.clearContent();
        }

        @Override
        public void updateTree(RuleTreeNode param1) {
            this.setEnabled(true);
        }
    });
    private final JMenuItem linkList = new JMenuItem(this.toolbar);
    private final JMenuItem indexCombo = new JMenuItem(this.contentPanel);
    private final JMenuItem helpSet = new JMenuItem(this.statusLabel);
    private final JMenuItem propertyListener = new JMenuItem(this.popupMenu);
    private final BuilderPanel selectionHandler = new BuilderPanel(){
        {
            this.setOpaque(false);
        }
    };
    private LibraryScanner searchGeneration;

    public HelpTopicPanel() {
        super(new BorderLayout());
        this.searchField.setVisibleRowCount(1);
        this.printButton = new RuleFilteringVisitor(new RuleFilter(false, false));
        this.printButton.addTreeSelectionListener(new TreeSelectionListener(){

            @Override
            public void valueChanged(TreeSelectionEvent param1) {
                HelpTopicPanel.this.updateNavigation();
            }
        });
    }

    @Override
    public void initialize() {
        this.searchField.setCellRenderer(this.detailPane);
        int v1 = UiMetrics.getLineHeightOf(this);
        this.selectionHandler.setGap(v1);
        this.selectionHandler.setBorder(new EmptyBorder(0, v1, v1, v1));
        this.add((Component)this.selectionHandler, "Center");
        this.add((Component)HelpTopicPanel.createFieldLabel((String)"SpecialClasses", (int)v1, (int)v1), "North");
        this.selectionHandler.getPrimaryComponent().newItem().addComponentSpanned(new JScrollPane(this.printButton)).setColumnSpan(3).addComponentSpanned(this.getButtonPanel()).setColumnSpan(4).finishRow();
        this.historyIndex = UiMetrics.getCharWidth(this.searchField);
        this.searchField.getInputMap().put(KeyStroke.getKeyStroke(127, 0), "X-delete");
        this.searchField.getActionMap().put("X-delete", this.splitPane);
        this.buildUi();
        this.printTopic();
        this.openHome();
        ResourceBundleHelper.localizeComponent("SpecialClasses", this);
    }

    private final JPanel getButtonPanel() {
        int v1 = UiMetrics.getLineHeightOf(this);
        JPanel v2 = new JPanel(new GridBagLayout());
        v2.setOpaque(false);
        v2.add((Component)new JScrollPane(this.searchField), new GridBagConstraintsBuilder(1, 0).fillHorizontal().expandBoth().gridSize(3, 2));
        v2.add((Component)new JButton(this.homeButton), new GridBagConstraintsBuilder(1, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        v2.add((Component)new JButton(this.forwardButton), new GridBagConstraintsBuilder(2, 2).fillBoth().anchorNorth().insetTopLeft(v1));
        v2.add((Component)new JButton(this.splitPane), new GridBagConstraintsBuilder(3, 2).fillBoth().anchorNorth().insetTopLeftBottom(v1));
        return v2;
    }

    private final void buildUi() {
        this.searchField.addListSelectionListener(new ListSelectionListener(){

            @Override
            public void valueChanged(ListSelectionEvent param1) {
                HelpTopicPanel.this.refresh();
            }
        });
        this.searchField.addMouseListener(new DoubleClickMouseListener(){

            @Override
            public void mouseClicked(MouseEvent param1) {
                if (HelpTopicPanel.this.getSelectedListIndex(HelpTopicPanel.this.searchField, HelpTopicPanel.this.topicList)) {
                    HelpTopicPanel.this.forwardButton.actionPerformed(null);
                }
            }
        });
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.currentIndex = true;
            if (param1 == null) {
                this.searchField.setEnabled(false);
                this.topicList.clear();
            } else {
                this.searchField.setEnabled(true);
                this.topicList.clear();
                this.topicList.addAll((Collection)param1.getMethodCallRemovals());
            }
            this.refresh();
            return;
        }
        finally {
            this.currentIndex = false;
        }
    }

    @Override
    public void projectClosed(Project param1) {
        param1.setEmpty(java.util.Collections.<ObfuscationEntry>emptyList());
    }

    @Override
    public void updateActions() {
        if (!this.currentIndex) {
            super.updateActions();
        }
    }

    @Override
    public void setVisible(boolean param1) {
        super.setVisible(param1);
        if (param1 && this.searchGeneration != null) {
            this.showTopic(this.searchGeneration);
            this.refresh();
            this.searchGeneration = null;
        }
    }

    public void showTopic(LibraryScanner param1) {
        if (this.isVisible()) {
            this.printButton.visit(param1);
            this.refresh();
            this.updateNavigation();
        } else {
            this.printButton.resetModel();
            this.searchGeneration = param1;
        }
    }

    @Override
    public void refresh() {
        this.searchField.setEnabled(this.isWrapText());
        boolean v1 = this.searchField.isEnabled();
        this.homeButton.setEnabled(v1);
        this.splitPane.setEnabled(v1);
        this.forwardButton.setEnabled(v1);
        this.searchField.getSelectedIndex();
    }

    private final void updateNavigation() {
        RuleTreeNode v1 = this.getCurrentNode();
        this.toolbar.updateTree(v1);
        this.contentPanel.updateTree(v1);
        this.statusLabel.updateTree(v1);
    }

    private final RuleTreeNode getCurrentNode() {
        return (RuleTreeNode)this.printButton.getLastSelectedPathComponent();
    }

    private final void printTopic() {
        JPopupMenu v1 = new JPopupMenu();
        v1.add(new JMenuItem(this.homeButton));
        JMenuItem v2 = new JMenuItem(this.forwardButton);
        AbstractRuleTreeView.registerMenuItem(v2);
        v1.add(v2);
        v1.addSeparator();
        v1.add(new JMenuItem(this.splitPane));
        this.searchField.addMouseListener(new PopupMenuMouseListener(v1));
    }

    private final void openHome() {
        this.printButton.addMouseListener(new PopupMenuMouseListener(this.topicTree){

            @Override
            public void showPopup(JPopupMenu param1, Component param2, int param3, int param4) {
                HelpTopicPanel.getHistorySize(HelpTopicPanel.this);
                HelpTopicPanel.this.showContextMenu(HelpTopicPanel.this.getCurrentNode(), param1);
                if (param1.getComponentCount() > 0) {
                    super.showPopup(param1, param2, param3, param4);
                }
            }
        });
    }

    private final void showContextMenu(RuleTreeNode param1, JPopupMenu param2) {
        if (param1 instanceof PackageTreeNode2) {
            if (!((PackageTreeNode2)param1).isDefaultPackage()) {
                param2.add(this.linkList);
            }
        } else if (param1 instanceof ClassTreeNode) {
            param2.add(this.indexCombo);
        } else if (param1 instanceof AnnotationTreeNode) {
            param2.add(this.helpSet);
        }
        if (param2.getComponentCount() > 0) {
            param2.addSeparator();
        }
        param2.add(this.propertyListener);
        this.popupMenu.updateTree(null);
    }

    private static String describeMember(ClassTreeNode param0, boolean param1) {
        if (param1) {
            return ProjectTree2.getItemName(param0.getDisplayText());
        }
        return param0.getDisplayText();
    }

    private final ObfuscationEntry createRuleForMember(ClassTreeNode param1, boolean param2) {
        if (param1 != null) {
            return this.describeName(HelpTopicPanel.describeMember(param1, param2), param2);
        }
        return null;
    }

    private final ObfuscationEntry describeName(String param1, boolean param2) {
        for (int v3 = 0; v3 < this.topicList.getSize(); ++v3) {
            ObfuscationEntry v4 = (ObfuscationEntry)this.topicList.get(v3);
            if (!v4.getName().equals(param1)) continue;
            this.searchField.setSelectedIndex(v3);
            this.searchField.ensureIndexIsVisible(v3);
            return v4;
        }
        ObfuscationEntry v3 = new ObfuscationEntry(param1, EntryPointType.ALL_MEMBER_CLASS, "", "", param2, false, false);
        int v4 = this.topicList.addAndGetIndex(v3);
        this.searchField.setSelectedIndex(v4);
        this.searchField.ensureIndexIsVisible(v4);
        this.refresh();
        this.updateActions();
        return v3;
    }

    private static String describeClass(PackageTreeNode2 param0, boolean param1) {
        if (param1) {
            return ProjectTree2.getItemName(param0.getDisplayText() + ".") + ".*";
        }
        return param0.getDisplayText() + ".**";
    }

    private final void applyClassRule(PackageTreeNode2 param1, boolean param2) {
        if (param1 != null) {
            int v4;
            String v3 = HelpTopicPanel.describeClass(param1, param2);
            for (v4 = 0; v4 < this.topicList.getSize(); ++v4) {
                ObfuscationEntry v5 = (ObfuscationEntry)this.topicList.get(v4);
                if (!v5.getName().equals(v3)) continue;
                this.searchField.setSelectedIndex(v4);
                this.searchField.ensureIndexIsVisible(v4);
                return;
            }
            v4 = this.topicList.addAndGetIndex(new ObfuscationEntry(v3, EntryPointType.ALL_MEMBER_CLASS, "", "", param2, false, false));
            this.searchField.setSelectedIndex(v4);
            this.searchField.ensureIndexIsVisible(v4);
            this.refresh();
            this.updateActions();
        }
    }

    private static boolean handleAction(ActionEvent param0) {
        return (param0.getModifiers() & 1) != 0;
    }

    private class ClassFileDropListener
    implements DropTargetListener {
        private ClassFileDropListener() {
        }

        @Override
        public void dragEnter(DropTargetDragEvent param1) {
            if (HelpTopicPanel.this.isEnabled() && (param1.isDataFlavorSupported(GroupNodeRef.GROUP_HEADER) || param1.isDataFlavorSupported(ClassModelInfo.DATA_FLAVOR) || param1.isDataFlavorSupported(InfoAnnotationTransferable.FLAVOR))) {
                param1.acceptDrag(1);
            } else {
                param1.rejectDrag();
            }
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
            if (HelpTopicPanel.this.isEnabled()) {
                try {
                    Transferable v2 = param1.getTransferable();
                    if (v2.isDataFlavorSupported(GroupNodeRef.GROUP_HEADER)) {
                        param1.acceptDrop(1);
                        String v3 = ((GroupNodeRef)v2.getTransferData(GroupNodeRef.GROUP_HEADER)).getName();
                        if (v3.length() == 0) {
                            HelpTopicPanel.this.describeName("[^.]*", true);
                        } else {
                            HelpTopicPanel.this.describeName(v3 + ".**", false);
                        }
                        param1.dropComplete(true);
                        return;
                    }
                    if (v2.isDataFlavorSupported(ClassModelInfo.DATA_FLAVOR)) {
                        param1.acceptDrop(1);
                        ClassModelInfo v3 = (ClassModelInfo)v2.getTransferData(ClassModelInfo.DATA_FLAVOR);
                        HelpTopicPanel.this.describeName(v3.getName(), false);
                        param1.dropComplete(true);
                        return;
                    }
                    if (v2.isDataFlavorSupported(InfoAnnotationTransferable.FLAVOR)) {
                        param1.acceptDrop(1);
                        InfoAnnotationTransferable v3 = (InfoAnnotationTransferable)v2.getTransferData(InfoAnnotationTransferable.FLAVOR);
                        ObfuscationEntry v4 = HelpTopicPanel.this.describeName(v3.getSource().getName(), false);
                        if (v4.getAnnotations().isEmpty()) {
                            v4.setAnnotations(v3.getName());
                            SwingUtilities.invokeLater(() -> HelpTopicPanel.this.forwardButton.actionPerformed(null));
                        }
                        param1.dropComplete(true);
                    }
                }
                catch (IOException iOException) {
                }
                catch (UnsupportedFlavorException unsupportedFlavorException) {}
            }
            param1.rejectDrop();
        }

    }

    private static ListModelAdapter getChangeSupport(HelpTopicPanel param0) {
        return param0.topicList;
    }

    private static int getHistorySize(HelpTopicPanel param0) {
        return param0.historyIndex;
    }

    private static JList getTopicList(HelpTopicPanel param0) {
        return param0.searchField;
    }

    private static int getListIndex(JList param0) {
        return param0.getSelectedIndex();
    }

    private static int getSelectedListIndex(JList param0) {
        return param0.getSelectedIndex();
    }

    private static int getListRowCount(JList param0) {
        return param0.getModel().getSize();
    }

    private String getHelpSetName() {
        return INDEX_COMBO_KEY;
    }


    @Override
    public void setModel(LibraryScanner param1) {
        this.searchGeneration = param1;
    }

}
