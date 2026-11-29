package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.bytecode.model.AggregatingElementProvider;
import com.preemptive.dasho.support.collections.CategorizedTypeReferences;
import com.preemptive.dasho.gui.controls.ClassIconRegistry;
import com.preemptive.dasho.bytecode.model.ClassMemberReference;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.project.rules.ConfigurableNode;
import com.preemptive.dasho.project.rules.EndpointConfigBuilder;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.support.collections.MappingEntryBuilder;
import com.preemptive.dasho.bytecode.model.MemberDescriptor;
import com.preemptive.dasho.bytecode.model.MemberType;
import com.preemptive.dasho.bytecode.attributes.MethodParameters;
import com.preemptive.dasho.support.collections.Pair;
import com.preemptive.dasho.support.http.RequestConfigBuilder;
import com.preemptive.dasho.project.rules.RuleKind;
import com.preemptive.dasho.project.rules.RuleSetProvider;
import com.preemptive.dasho.project.rules.ScopeMembers;
import com.preemptive.dasho.support.io.WarArchive;
import com.preemptive.dasho.project.xml.XmlDocument;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTree;
import javax.swing.ToolTipManager;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import org.netbeans.spi.wizard.Wizard;
import org.netbeans.spi.wizard.WizardPanelNavResult;

public class AnnotationEntryPointWizard
extends ProjectWizardPage {
    private final DefaultMutableTreeNode entryTree = new DefaultMutableTreeNode();
    private final JTree entities;
    private final Set<AnnotationTreeNode2> embeddables;
    private final List<CategoryTreeNode> selection;
    private final List<AnnotationToggle> treeModel = new ArrayList<AnnotationToggle>();
    private boolean owner = false;

    private final RuleSetProvider getTreeModel() {
        ClassName v1 = new ClassName("javax.persistence.Embeddable");
        ClassName v2 = new ClassName("jakarta.persistence.Embeddable");
        List<ClassName> v3 = Arrays.asList(new ClassName("javax.persistence.Entity"), v1, new ClassName("jakarta.persistence.Entity"), v2);
        ArrayList<MemberDescriptor> v4 = new ArrayList<MemberDescriptor>();
        ConfigurableNode v5 = (ConfigurableNode)new RequestConfigBuilder().reset().clearParameters().withHeaderAsAddress(RuleKind.ACCESSOR_RULE);
        List<Pair> v6 = Arrays.asList(Pair.createc9y("is*", MethodParameters.EMPTY), Pair.createc9y("get*", MethodParameters.EMPTY), Pair.createc9y("set*", MethodParameters.VOID));
        MappingEntryBuilder v7 = (MappingEntryBuilder)new EndpointConfigBuilder().getBaseUrl().withHeaderAsAddress(RuleKind.ACCESSOR_RULE);
        for (ClassName v9 : v3) {
            if (v9.equals(v1) || v9.equals(v2)) {
                v5.clearHeaders().setFollowRedirects(false);
                v7.clearHeaders().setFollowRedirects(false);
            }
            v5.withPathAsHeader(v9.getDottedName());
            v4.add(v5.build());
            v7.withPathAsHeader(v9.getDottedName());
            for (Pair v11 : v6) {
                v7.withPathAsHeader((String)v11.getLeft()).setModifiers((MethodParameters)v11.getRight());
                v4.add(v7.build());
            }
        }
        return new ScopeMembers(v3, v4, "Hibernate");
    }

    public AnnotationEntryPointWizard() {
        super("appEditAnnotationEntryPoints", "Select Annotation Entry Points");
        this.setLayout(new GridBagLayout());
        this.embeddables = new HashSet<AnnotationTreeNode2>();
        this.selection = new ArrayList<CategoryTreeNode>();
        this.entities = new JTree(this.entryTree);
        this.entities.setRootVisible(false);
        this.entities.setShowsRootHandles(true);
        this.entities.addMouseListener(new MouseAdapter(){

            @Override
            public void mouseClicked(MouseEvent param1) {
                TreePath v2 = AnnotationEntryPointWizard.this.entities.getPathForLocation(param1.getX(), param1.getY());
                if (v2 == null) {
                    return;
                }
                var v3 = v2.getLastPathComponent();
                if (v3 instanceof AnnotationTreeNode2) {
                    ((AnnotationTreeNode2)v3).getCheckBox().doClick();
                    AnnotationEntryPointWizard.this.entities.updateUI();
                }
            }
        });
        this.entities.setCellRenderer(new AnnotationTreeCellRenderer());
        ToolTipManager.sharedInstance().registerComponent(this.entities);
        this.treeModel.add(new AnnotationToggle(this.getTreeModel(), "<html><p>Generate Entry Point rules based on Hibernate annotations</p></html>", this::reset));
        int v1 = 0;
        for (AnnotationToggle v3 : this.treeModel) {
            this.add(v3.getCheckBox(), new GridBagConstraintsBuilder(v1++, 0).insetsAll(8).fillBoth());
        }
        JSeparator v2 = new JSeparator();
        v2.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        this.add(v2, new GridBagConstraintsBuilder(v1++, 0).fillBoth().insetsAll(8));
        this.add(new JLabel("<html><p>Check the boxes to configure Entry Points by annotations.</p></html>"), new GridBagConstraintsBuilder(v1++, 0).fillBoth().insetsAll(8));
        this.add(new JScrollPane(this.entities), new GridBagConstraintsBuilder(v1, 0).gridHeight(8).fillHorizontal().expandBoth().insetsAll(8));
    }

    public void renderingPage() {
        super.renderingPage();
        XmlDocument v1 = this.getAnalyzerInstance();
        AggregatingElementProvider v2;
        if (v1 instanceof WarArchive) {
            List<XmlDocument> v3 = this.getSelectedEntries();
            v2 = new AggregatingElementProvider(v3.stream().map(XmlDocument::getClassRegistry).collect(Collectors.toList()));
        } else {
            List<String> v4 = this.getInputList();
            Stream<XmlDocument> v5 = v4.stream().map(v1::getElementById).filter(Objects::nonNull);
            v2 = new AggregatingElementProvider(v5.map(XmlDocument::getClassRegistry).collect(Collectors.toList()));
        }
        Collection<CategorizedTypeReferences> v6 = v2.getUsageIndexes();
        Collection v7 = this.getAnnotationFrameworks();
        Collection v8 = this.getEntryPoints();
        if (v8 == null) {
            for (AnnotationToggle v9 : this.treeModel) {
                v9.setEntries(v6);
                if (!this.owner) continue;
                v9.setSelected(true);
                v9.getCheckBox().setSelected(true);
                v9.getCheckBox().setEnabled(false);
            }
        } else {
            for (AnnotationToggle v9 : this.treeModel) {
                v9.setSelected(v8.contains(v9.getEntry()));
                if (!this.owner) continue;
                v9.setSelected(true);
                v9.getCheckBox().setSelected(true);
                v9.getCheckBox().setEnabled(false);
            }
        }
        this.embeddables.clear();
        this.selection.clear();
        v6.stream().sorted(Comparator.comparing(param0 -> param0.getType().getDottedName())).forEach(param2 -> {
            CategoryTreeNode v10 = new CategoryTreeNode(param2);
            for (MemberType v11 : param2.getNonEmptyCategories()) {
                AnnotationTreeNode2 v12 = new AnnotationTreeNode2(param2, v11);
                v12.setSelected(v7 != null && v7.contains(v12.getToggle()));
                if (this.owner && (v12.getToggle().getClassName().getName().startsWith("org.springframework") || v12.getToggle().getClassName().getName().startsWith("javax.persistence") || v12.getToggle().getClassName().getName().startsWith("jakarta.persistence"))) {
                    v12.setSelected(true);
                    v12.getCheckBox().setEnabled(false);
                }
                v10.add(v12);
                this.embeddables.add(v12);
            }
            this.selection.add(v10);
            this.entities.expandPath(new TreePath(new Object[]{this.entryTree, v10}));
        });
        this.refresh();
        this.entities.expandPath(new TreePath(this.entryTree));
        super.renderingPage();
    }

    private final List<XmlDocument> getSelectedEntries() {
        WarArchive v1 = (WarArchive)this.getAnalyzerInstance();
        ArrayList<XmlDocument> v2 = new ArrayList<XmlDocument>();
        v2.add(v1.getInnerArchive());
        this.owner = v1.isSpringBoot();
        return v2;
    }

    private final void refresh() {
        this.entryTree.removeAllChildren();
        for (CategoryTreeNode v2 : this.selection) {
            this.entryTree.add(v2);
        }
        this.reset();
    }

    private final void reset() {
        Map<ClassName, RuleSetProvider> v1 = this.getGroupedEntries();
        for (CategoryTreeNode v3 : this.selection) {
            ClassName v4 = v3.toggle.getType();
            if (v1.containsKey(v4)) {
                v3.addEntry(v1.get(v4));
                continue;
            }
            v3.expand();
        }
        this.entities.updateUI();
    }

    private static String getAnnotationValue(ClassName param0, String param1) {
        return param0.getDottedName() + " is covered by the checkbox for " + param1;
    }

    private static String formatCollection(Collection<String> param0, String param1) {
        return "<html>" + param1 + "<br/>" + param0.stream().map(AnnotationEntryPointWizard::normalizeName).collect(Collectors.joining("<br/>")) + "</html>";
    }

    private static String normalizeName(String param0) {
        if (param0.equals("+")) {
            return "(default package)";
        }
        return param0;
    }

    private final Collection<ClassMemberReference> getEntities() {
        Set<ClassName> v1 = this.getGroupedEntries().keySet();
        return this.embeddables.parallelStream().filter(AnnotationTreeNode2::isSelected).map(AnnotationTreeNode2::getToggle).filter(param1 -> !v1.contains(param1.getClassName())).collect(Collectors.toList());
    }

    private final Collection<RuleSetProvider> getEmbeddables() {
        return this.treeModel.parallelStream().filter(AnnotationToggle::isSelected).map(AnnotationToggle::getEntry).collect(Collectors.toSet());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public WizardPanelNavResult allowNext(String param1, Map param2, Wizard param3) {
        try {
            this.setBusy(true);
            this.setAnnotationEntryPoints(this.getEntities());
            this.setAnnotationFrameworks(this.getEmbeddables());
            return super.allowNext(param1, param2, param3);
        }
        finally {
            this.setBusy(false);
        }
    }

    public static String getDescription() {
        return "Select Annotation Entry Points";
    }

    public static String getStep() {
        return "appEditAnnotationEntryPoints";
    }

    private final Map<ClassName, RuleSetProvider> getGroupedEntries() {
        return this.treeModel.parallelStream().filter(AnnotationToggle::isSelected).flatMap(param0 -> param0.getEntry().getSymbols().stream().map(param1 -> Pair.createc9y(param1, param0.getEntry()))).collect(Collectors.toMap(Pair::getLeft, Pair::getRight));
    }

    private static class AnnotationToggle {
        private final JCheckBox entries;
        private final RuleSetProvider checkBoxes;

        public AnnotationToggle(RuleSetProvider param12, String param2, Runnable param3) {
            this.entries = new JCheckBox(param2);
            this.checkBoxes = param12;
            this.entries.addChangeListener(param1 -> param3.run());
        }

        private final JCheckBox getCheckBox() {
            return this.entries;
        }

        public void setSelected(boolean param1) {
            this.entries.setSelected(param1);
        }

        public boolean isSelected() {
            return this.entries.isSelected();
        }

        public RuleSetProvider getEntry() {
            return this.checkBoxes;
        }

        public void setEntries(Collection<CategorizedTypeReferences> param1) {
            if (this.checkBoxes.containsAnySymbol(param1)) {
                this.entries.setSelected(true);
            }
        }
    }

    private static class AnnotationTreeCellRenderer
    extends DefaultTreeCellRenderer {
        public AnnotationTreeCellRenderer() {
            this.setOpenIcon(ClassIconRegistry.ANNOTATION_ICON);
            this.setClosedIcon(ClassIconRegistry.ANNOTATION_ICON);
        }

        @Override
        public Component getTreeCellRendererComponent(JTree param1, Object param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
            if (param2 instanceof AnnotationTreeNode2) {
                JCheckBox v8 = ((AnnotationTreeNode2)param2).getCheckBox();
                v8.setForeground(param1.getForeground());
                v8.setBackground(param1.getBackground());
                return v8;
            }
            if (param2 instanceof LabelledNode) {
                this.setToolTipText(((LabelledNode)param2).getLabel());
            }
            return super.getTreeCellRendererComponent(param1, param2, param3, param4, param5, param6, param7);
        }
    }

    private static interface LabelledNode {
        public String getLabel();
    }

    public static class AnnotationTreeNode2
    extends DefaultMutableTreeNode {
        private final JCheckBox toggle;
        private final ClassMemberReference checkBox;
        private final CategorizedTypeReferences selected;
        private final String category;
        private boolean entry = false;
        private boolean owner = false;

        public AnnotationTreeNode2(CategorizedTypeReferences param1, MemberType param2) {
            super((Object)param2);
            this.toggle = new JCheckBox(param2.toString());
            this.category = AnnotationEntryPointWizard.formatCollection(param1.getOrCreateCategory(param2), "Used on " + param2.toString().toLowerCase(Locale.ROOT) + " in the following packages:");
            this.toggle.setToolTipText(this.category);
            this.checkBox = new ClassMemberReference(param1.getType(), param2);
            this.selected = param1;
        }

        public JCheckBox getCheckBox() {
            return this.toggle;
        }

        public ClassMemberReference getToggle() {
            return this.checkBox;
        }

        public boolean isSelected() {
            if (this.owner) {
                return false;
            }
            return this.toggle.isSelected();
        }

        public void setSelected(boolean param1) {
            this.entry = param1;
            if (!this.owner) {
                this.toggle.setSelected(param1);
            }
        }

        public void setEntry(RuleSetProvider param1) {
            if (!this.owner) {
                this.entry = this.toggle.isSelected();
            }
            this.owner = true;
            this.toggle.setToolTipText(AnnotationEntryPointWizard.getAnnotationValue(this.selected.getType(), param1.getScopeName()));
            this.toggle.setEnabled(false);
            this.toggle.setSelected(true);
        }

        public void refresh() {
            if (this.owner) {
                this.owner = false;
                this.toggle.setToolTipText(this.category);
                this.toggle.setEnabled(true);
                this.toggle.setSelected(this.entry);
            }
        }
    }

    public static class CategoryTreeNode
    extends DefaultMutableTreeNode
    implements LabelledNode {
        private final CategorizedTypeReferences toggle;
        private String entryList;
        private final String expanded;

        public CategoryTreeNode(CategorizedTypeReferences param1) {
            super(param1.getType().getDottedName());
            this.toggle = param1;
            this.expanded = AnnotationEntryPointWizard.formatCollection(param1.getAllValues(), "Used in the following packages:");
        }

        @Override
        public String getLabel() {
            return this.entryList;
        }

        public void addEntry(RuleSetProvider param12) {
            this.entryList = AnnotationEntryPointWizard.getAnnotationValue(this.toggle.getType(), param12.getScopeName());
            this.forEachChild(param1 -> param1.setEntry(param12));
        }

        public void expand() {
            this.entryList = this.expanded;
            this.forEachChild(AnnotationTreeNode2::refresh);
        }

        private final void forEachChild(Consumer<AnnotationTreeNode2> param1) {
            Enumeration<TreeNode> v2 = this.children();
            while (v2.hasMoreElements()) {
                TreeNode v3 = v2.nextElement();
                if (!(v3 instanceof AnnotationTreeNode2)) continue;
                param1.accept((AnnotationTreeNode2)v3);
            }
        }
    }
}
