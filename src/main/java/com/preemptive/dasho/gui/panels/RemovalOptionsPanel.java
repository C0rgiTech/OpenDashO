package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.bytecode.attributes.AttributeSelection2;
import com.preemptive.dasho.bytecode.attributes.DebugInfoConfig;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.project.rules.RemovalOptionItem;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.UiMetrics;
import com.preemptive.dasho.engine.optimize.UnusedMemberMode;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;

public class RemovalOptionsPanel
extends HelpContentView
implements ProjectListener {
    private boolean updating;
    private final JComboBox scopeCombo = new JComboBox();
    private final JComboBox levelCombo = new JComboBox();
    private final List<JCheckBox> removalCheckBoxes = new ArrayList<JCheckBox>();
    private final List<JCheckBox> keepCheckBoxes = new ArrayList<JCheckBox>();
    private final JCheckBox typeAnnotationsCheckBox = RemovalOptionsPanel.createCheckBox("TypeAnnotations");
    private final Action allDebugAction = ResourceBundleHelper.localizeAction("Removal.AllDebugAction", new AbstractAction(){

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public void actionPerformed(ActionEvent param1) {
            try {
                RemovalOptionsPanel.setUpdating(RemovalOptionsPanel.this, true);
                Project v2 = RemovalOptionsPanel.this.getProject();
                DebugInfoConfig v3 = v2.getRemovalForDefault2();
                v3.selectAll();
                v2.setRemovalForBj(v3);
                RemovalOptionsPanel.this.applyRemovalSettings(v3);
                RemovalOptionsPanel.this.refresh();
                RemovalOptionsPanel.this.updateActions();
                return;
            }
            finally {
                RemovalOptionsPanel.setUpdating(RemovalOptionsPanel.this, false);
            }
        }

        @Override
        public void setEnabled(boolean param1) {
            if (param1) {
                param1 = !RemovalOptionsPanel.this.getProject().getRemovalForDefault2().isAllSelected();
            }
            super.setEnabled(param1);
        }
    });
    private final Action allKeepAction = ResourceBundleHelper.localizeAction("Removal.NoneDebugAction", new AbstractAction(){

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public void actionPerformed(ActionEvent param1) {
            try {
                RemovalOptionsPanel.setUpdating(RemovalOptionsPanel.this, true);
                Project v2 = RemovalOptionsPanel.this.getProject();
                DebugInfoConfig v3 = v2.getRemovalForDefault2();
                v3.clearSelection();
                v2.setRemovalForBj(v3);
                RemovalOptionsPanel.this.applyRemovalSettings(v3);
                RemovalOptionsPanel.this.refresh();
                RemovalOptionsPanel.this.updateActions();
                return;
            }
            finally {
                RemovalOptionsPanel.setUpdating(RemovalOptionsPanel.this, false);
            }
        }

        @Override
        public void setEnabled(boolean param1) {
            if (param1) {
                param1 = !RemovalOptionsPanel.this.getProject().getRemovalForDefault2().isNoneSelected();
            }
            super.setEnabled(param1);
        }
    });
    private final Action selectAllAction = ResourceBundleHelper.localizeAction("Removal.AllAttributesAction", new AbstractAction(){

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public void actionPerformed(ActionEvent param1) {
            try {
                RemovalOptionsPanel.setUpdating(RemovalOptionsPanel.this, true);
                Project v2 = RemovalOptionsPanel.this.getProject();
                AttributeSelection2 v3 = v2.getRemoval();
                v3.selectAll();
                v2.setRemoval(v3);
                RemovalOptionsPanel.this.applyKeepSettings(v3);
                RemovalOptionsPanel.this.refresh();
                RemovalOptionsPanel.this.updateActions();
                return;
            }
            finally {
                RemovalOptionsPanel.setUpdating(RemovalOptionsPanel.this, false);
            }
        }

        @Override
        public void setEnabled(boolean param1) {
            if (param1) {
                param1 = !RemovalOptionsPanel.this.getProject().getRemoval().isAllSelected();
            }
            super.setEnabled(param1);
        }
    });
    private final Action selectNoneAction = ResourceBundleHelper.localizeAction("Removal.NoneAttributesAction", new AbstractAction(){

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public void actionPerformed(ActionEvent param1) {
            try {
                RemovalOptionsPanel.setUpdating(RemovalOptionsPanel.this, true);
                Project v2 = RemovalOptionsPanel.this.getProject();
                AttributeSelection2 v3 = v2.getRemoval();
                v3.clearSelection();
                v2.setRemoval(v3);
                RemovalOptionsPanel.this.applyKeepSettings(v3);
                RemovalOptionsPanel.this.refresh();
                RemovalOptionsPanel.this.updateActions();
                return;
            }
            finally {
                RemovalOptionsPanel.setUpdating(RemovalOptionsPanel.this, false);
            }
        }

        @Override
        public void setEnabled(boolean param1) {
            if (param1) {
                param1 = !RemovalOptionsPanel.this.getProject().getRemoval().isNoneSelected();
            }
            super.setEnabled(param1);
        }
    });
    private final Action refreshAction = ResourceBundleHelper.localizeAction("Removal.DefaultAttributesAction", new AbstractAction(){

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public void actionPerformed(ActionEvent param1) {
            try {
                RemovalOptionsPanel.setUpdating(RemovalOptionsPanel.this, true);
                Project v2 = RemovalOptionsPanel.this.getProject();
                AttributeSelection2 v3 = v2.getRemoval().resetToDefault();
                v2.setRemoval(v3);
                RemovalOptionsPanel.this.applyKeepSettings(v3);
                RemovalOptionsPanel.this.refresh();
                RemovalOptionsPanel.this.updateActions();
                return;
            }
            finally {
                RemovalOptionsPanel.setUpdating(RemovalOptionsPanel.this, false);
            }
        }

        @Override
        public void setEnabled(boolean param1) {
            if (param1) {
                param1 = !RemovalOptionsPanel.this.getProject().getRemoval().isDefault();
            }
            super.setEnabled(param1);
        }
    });

    public RemovalOptionsPanel() {
        super(new GridBagLayout());
        this.selectAll();
        this.selectNone();
        this.scopeCombo.setName("UnusedClasses");
        this.levelCombo.setName("UnusedMembers");
        this.levelCombo.addItem(RemovalOptionItem.nonPublics);
        this.levelCombo.addItem(RemovalOptionItem.all);
        this.levelCombo.addItem(RemovalOptionItem.none);
        this.scopeCombo.addItem(RemovalOptionItem.nonPublics);
        this.scopeCombo.addItem(RemovalOptionItem.all);
        this.scopeCombo.addItem(RemovalOptionItem.none);
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        int v2 = UiMetrics.getCharWidth(this);
        JPanel v3 = new JPanel(new GridLayout(2, 3, v1, v2));
        for (JCheckBox jCheckBox : this.removalCheckBoxes) {
            v3.add(RemovalOptionsPanel.wrapComponent((JComponent)jCheckBox));
        }
        JPanel v4 = new JPanel(new GridLayout(5, 3, v1, v2));
        for (final JCheckBox v6 : this.keepCheckBoxes) {
            v4.add(RemovalOptionsPanel.wrapComponent((JComponent)v6));
        }
        this.add((Component)RemovalOptionsPanel.createFieldLabel((String)"Removal", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(4));
        this.add((Component)RemovalOptionsPanel.createHeadingLabel((String)"Removal.UnusedClassesLabel"), new GridBagConstraintsBuilder(4, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)RemovalOptionsPanel.wrapComponent((JComponent)this.scopeCombo), new GridBagConstraintsBuilder(4, 1).anchorSouthEast().fillBoth().insetTopCorner(v1));
        this.add((Component)RemovalOptionsPanel.createHeadingLabel((String)"Removal.UnusedMembersLabel"), new GridBagConstraintsBuilder(5, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)RemovalOptionsPanel.wrapComponent((JComponent)this.levelCombo), new GridBagConstraintsBuilder(5, 1).anchorSouthEast().fillBoth().insetTopCorner(v1));
        this.add((Component)RemovalOptionsPanel.createHeadingLabel((String)"Removal.DebuggingLabel"), new GridBagConstraintsBuilder(6, 0).anchorEast().insetTopLeft(v1));
        this.add((Component)RemovalOptionsPanel.wrapComponent((JComponent)v3), new GridBagConstraintsBuilder(6, 1).anchorNorth().fillBoth().gridWidth(2).insetTopCorner(v1));
        this.add((Component)RemovalOptionsPanel.createRowPanel((JButton)RemovalOptionsPanel.isTableEditable((String)"AllDebug", (Action)this.allDebugAction), (JButton)RemovalOptionsPanel.isTableEditable((String)"NoneDebug", (Action)this.allKeepAction), (int)v2), new GridBagConstraintsBuilder(6, 3).anchorNorth().fillBoth().insetTopCorner(v1));
        this.add((Component)RemovalOptionsPanel.createHeadingLabel((String)"Removal.AttributesLabel"), new GridBagConstraintsBuilder(7, 0).anchorEast().insetTopLeft(v1));
        this.add((Component)RemovalOptionsPanel.wrapComponent((JComponent)v4), new GridBagConstraintsBuilder(7, 1).anchorNorth().fillBoth().gridSize(2, 2).insetTopCorner(v1));
        this.add((Component)RemovalOptionsPanel.createRowPanel((JButton)RemovalOptionsPanel.isTableEditable((String)"AllAttributes", (Action)this.selectAllAction), (JButton)RemovalOptionsPanel.isTableEditable((String)"NoneAttributes", (Action)this.selectNoneAction), (int)v2), new GridBagConstraintsBuilder(7, 3).anchorNorth().fillBoth().insetTopCorner(v1));
        this.add((Component)RemovalOptionsPanel.isTableEditable((String)"DefaultAttributes", (Action)this.refreshAction), new GridBagConstraintsBuilder(8, 3).anchorNorth().fillBoth().insetTopCorner(v1));
        this.add((Component)RemovalOptionsPanel.createContentPanel(), new GridBagConstraintsBuilder(9, 1).fillHorizontal().gridWidth(2).expandBoth().insetBottom(v1));
        this.scopeCombo.addActionListener(new ActionListener(){

            @Override
            public void actionPerformed(ActionEvent param1) {
                UnusedMemberMode v3;
                Project v2;
                if (!RemovalOptionsPanel.this.updating && RemovalOptionsPanel.this.scopeCombo.getSelectedIndex() >= 0 && (v2 = RemovalOptionsPanel.this.getProject()) != null && (v3 = ((RemovalOptionItem)RemovalOptionsPanel.this.scopeCombo.getSelectedItem()).getRemovalOption()) != v2.getClasses()) {
                    v2.setRemovalForMe3(v3);
                    RemovalOptionsPanel.this.updateActions();
                }
            }
        });
        this.levelCombo.addActionListener(new ActionListener(){

            @Override
            public void actionPerformed(ActionEvent param1) {
                UnusedMemberMode v3;
                Project v2;
                if (!RemovalOptionsPanel.this.updating && RemovalOptionsPanel.this.levelCombo.getSelectedIndex() >= 0 && (v2 = RemovalOptionsPanel.this.getProject()) != null && (v3 = ((RemovalOptionItem)RemovalOptionsPanel.this.levelCombo.getSelectedItem()).getRemovalOption()) != v2.getMembers()) {
                    v2.setRemovalForMe(v3);
                    RemovalOptionsPanel.this.updateActions();
                }
            }
        });
        for (final JCheckBox v6 : this.removalCheckBoxes) {
            v6.addItemListener(new RemovalCheckBoxListener(){

                @Override
                public boolean isSelected() {
                    boolean v1;
                    boolean bl = v1 = this.settings.contains(v6.getName()) != this.selected;
                    if (v1) {
                        if (this.selected) {
                            this.settings.add(v6.getName());
                        } else {
                            this.settings.remove(v6.getName());
                        }
                    }
                    return v1;
                }
            });
        }
        for (final JCheckBox v6 : this.keepCheckBoxes) {
            if (v6 == this.typeAnnotationsCheckBox) continue;
            v6.addItemListener(new KeepCheckBoxListener(){

                @Override
                public boolean isSelected() {
                    boolean v1;
                    boolean bl = v1 = this.settings.contains(v6.getName()) != this.selected;
                    if (v1) {
                        if (this.selected) {
                            this.settings.add(v6.getName());
                        } else {
                            this.settings.remove(v6.getName());
                        }
                    }
                    return v1;
                }
            });
        }
        ResourceBundleHelper.localizeComponent("Removal", this);
    }

    @Override
    public void refresh() {
        boolean v1 = this.isWrapText();
        this.scopeCombo.setEnabled(v1);
        this.levelCombo.setEnabled(v1);
        this.allDebugAction.setEnabled(v1);
        this.allKeepAction.setEnabled(v1);
        for (JCheckBox v3 : this.removalCheckBoxes) {
            v3.setEnabled(v1);
        }
        this.selectAllAction.setEnabled(v1);
        this.selectNoneAction.setEnabled(v1);
        this.refreshAction.setEnabled(v1);
        for (JCheckBox v3 : this.keepCheckBoxes) {
            v3.setEnabled(v1);
        }
        this.typeAnnotationsCheckBox.setEnabled(false);
    }

    @Override
    public void setProject2(Project param1) {
        try {
            this.updating = true;
            if (param1 == null) {
                this.scopeCombo.setSelectedIndex(-1);
                this.levelCombo.setSelectedIndex(-1);
                this.applyRemovalSettings(null);
                this.applyKeepSettings(null);
            } else {
                this.scopeCombo.setSelectedItem(RemovalOptionItem.fromOption(param1.getClasses()));
                this.levelCombo.setSelectedItem(RemovalOptionItem.fromOption(param1.getMembers()));
                this.applyRemovalSettings(param1.getRemovalForDefault2());
                this.applyKeepSettings(param1.getRemoval());
            }
            this.refresh();
            return;
        }
        finally {
            this.updating = false;
        }
    }

    private final void applyKeepSettings(AttributeSelection2 param1) {
        if (param1 == null) {
            for (JCheckBox v3 : this.keepCheckBoxes) {
                v3.setSelected(false);
            }
            this.typeAnnotationsCheckBox.setSelected(true);
        } else {
            for (JCheckBox v3 : this.keepCheckBoxes) {
                v3.setSelected(param1.contains(v3.getName()));
            }
        }
        this.typeAnnotationsCheckBox.setSelected(true);
    }

    private final void applyRemovalSettings(DebugInfoConfig param1) {
        if (param1 == null) {
            for (JCheckBox v3 : this.removalCheckBoxes) {
                v3.setSelected(false);
            }
        } else {
            for (JCheckBox v3 : this.removalCheckBoxes) {
                v3.setSelected(param1.contains(v3.getName()));
            }
        }
    }

    @Override
    public void projectClosed(Project param1) {
    }

    private final void selectAll() {
        this.removalCheckBoxes.add(RemovalOptionsPanel.createCheckBox("SourceFile"));
        this.removalCheckBoxes.add(RemovalOptionsPanel.createCheckBox("SourceDir"));
        this.removalCheckBoxes.add(RemovalOptionsPanel.createCheckBox("SourceDebugExtension"));
        this.removalCheckBoxes.add(RemovalOptionsPanel.createCheckBox("LineNumberTable"));
        this.removalCheckBoxes.add(RemovalOptionsPanel.createCheckBox("LocalVariableTable"));
        this.removalCheckBoxes.add(RemovalOptionsPanel.createCheckBox("LocalVariableTypeTable"));
    }

    private final void selectNone() {
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("RuntimeInvisibleAnnotations"));
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("RuntimeVisibleAnnotations"));
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("AnnotationDefault"));
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("RuntimeInvisibleParameterAnnotations"));
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("RuntimeVisibleParameterAnnotations"));
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("EnclosingMethod"));
        this.keepCheckBoxes.add(this.typeAnnotationsCheckBox);
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("Signature"));
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("InnerClasses"));
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("Deprecated"));
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("Exceptions"));
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("Unknown"));
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("Synthetic"));
        this.keepCheckBoxes.add(RemovalOptionsPanel.createCheckBox("MethodParameters"));
    }

    private static JCheckBox createCheckBox(String param0) {
        JCheckBox v1 = new JCheckBox(param0);
        v1.setName(param0);
        return v1;
    }

    public static /* synthetic */ boolean setUpdating(RemovalOptionsPanel param0, boolean param1) {
        param0.updating = param1;
        return param1;
    }

    private abstract class KeepCheckBoxListener
    implements ItemListener {
        private Project project;
        public AttributeSelection2 settings;
        public boolean selected;

        private KeepCheckBoxListener() {
        }

        @Override
        public void itemStateChanged(ItemEvent param1) {
            if (!RemovalOptionsPanel.this.updating) {
                this.project = RemovalOptionsPanel.this.getProject();
                if (this.project != null) {
                    this.settings = this.project.getRemoval();
                    this.selected = ((JCheckBox)param1.getSource()).isSelected();
                    if (this.isSelected()) {
                        this.project.setRemoval(this.settings);
                        RemovalOptionsPanel.this.refresh();
                        RemovalOptionsPanel.this.updateActions();
                    }
                }
            }
        }

        public abstract boolean isSelected();

    }

    private abstract class RemovalCheckBoxListener
    implements ItemListener {
        private Project project;
        public DebugInfoConfig settings;
        public boolean selected;

        private RemovalCheckBoxListener() {
        }

        @Override
        public void itemStateChanged(ItemEvent param1) {
            if (!RemovalOptionsPanel.this.updating) {
                this.project = RemovalOptionsPanel.this.getProject();
                if (this.project != null) {
                    this.settings = this.project.getRemovalForDefault2();
                    this.selected = ((JCheckBox)param1.getSource()).isSelected();
                    if (this.isSelected()) {
                        this.project.setRemovalForBj(this.settings);
                        RemovalOptionsPanel.this.refresh();
                        RemovalOptionsPanel.this.updateActions();
                    }
                }
            }
        }

        public abstract boolean isSelected();

    }
}
