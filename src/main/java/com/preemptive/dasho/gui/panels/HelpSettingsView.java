package com.preemptive.dasho.gui.panels;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.rules.MakePublicOption;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;

public final class HelpSettingsView
extends HelpContentView
implements ProjectListener {
    private boolean updating;
    private final JCheckBox showTipsCheckBox = new JCheckBox();
    private final JComboBox topicComboBox = new JComboBox();
    private final PropertyChangeListener projectListener = new PropertyChangeListener(){

        @Override
        public void propertyChange(PropertyChangeEvent param1) {
            HelpSettingsView helpSettingsView = HelpSettingsView.this;
            helpSettingsView.projectChanged(helpSettingsView.getProject());
        }
    };

    public HelpSettingsView() {
        super(new GridBagLayout());
        this.showTipsCheckBox.setName("Bytecode");
        this.topicComboBox.setName("Makepublic");
        this.topicComboBox.addItem(MakePublicOption.AUTOMATIC);
        this.topicComboBox.addItem(MakePublicOption.ALWAYS);
        this.topicComboBox.addItem(MakePublicOption.NEVER);
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.add((Component)HelpSettingsView.e((String)"Optimization", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(2));
        this.add((Component)HelpSettingsView.a((String)"BytecodeLabel"), new GridBagConstraintsBuilder(1, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)HelpSettingsView.y((JComponent)this.showTipsCheckBox), new GridBagConstraintsBuilder(1, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)HelpSettingsView.a((String)"MakepublicLabel"), new GridBagConstraintsBuilder(2, 0).anchorSouth().insetTopLeft(v1));
        this.add((Component)HelpSettingsView.y((JComponent)this.topicComboBox), new GridBagConstraintsBuilder(2, 1).anchorSouthEast().insetTopCorner(v1));
        this.add((Component)HelpSettingsView.createContentPanel(), new GridBagConstraintsBuilder(3, 1).fillHorizontal().expandBoth().insetBottom(v1));
        this.showTipsCheckBox.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                Project v2;
                if (!HelpSettingsView.this.updating && (v2 = HelpSettingsView.this.getProject()) != null) {
                    boolean v3 = HelpSettingsView.this.showTipsCheckBox.isSelected();
                    if (v2.isOptionForDefault6() != v3) {
                        v2.setOption(v3);
                        HelpSettingsView.this.refresh();
                        HelpSettingsView.this.updateActions();
                    }
                }
            }
        });
        this.topicComboBox.addActionListener(new ActionListener(){

            @Override
            public void actionPerformed(ActionEvent param1) {
                MakePublicOption v3;
                Project v2;
                if (!HelpSettingsView.this.updating && HelpSettingsView.this.topicComboBox.getSelectedIndex() >= 0 && (v2 = HelpSettingsView.this.getProject()) != null && (v3 = (MakePublicOption)HelpSettingsView.this.topicComboBox.getSelectedItem()) != MakePublicOption.forFlags(v2.isMakePublic(), v2.isNoMakePublic())) {
                    v2.setMakePublic(v3.makesPublic());
                    v2.setNoMakePublic(v3.isNever());
                    HelpSettingsView.this.updateActions();
                }
            }
        });
        ResourceBundleHelper.localizeComponent("Optimization", this);
    }

    @Override
    public void refresh() {
        boolean v1 = this.isWrapText();
        this.showTipsCheckBox.setEnabled(v1);
        this.topicComboBox.setEnabled(v1);
    }

    @Override
    public void setProject2(Project param1) {
        if (param1 != null) {
            param1.removePropertyChangeListener("optimization", this.projectListener);
            param1.addPropertyChangeListener("optimization", this.projectListener);
        }
        this.projectChanged(param1);
    }

    private final void projectChanged(Project param1) {
        try {
            this.updating = true;
            if (param1 == null) {
                this.showTipsCheckBox.setSelected(false);
                this.topicComboBox.setSelectedIndex(-1);
            } else {
                this.showTipsCheckBox.setSelected(param1.isOptionForDefault6());
                this.topicComboBox.setSelectedItem(MakePublicOption.forFlags(param1.isMakePublic(), param1.isNoMakePublic()));
            }
            this.refresh();
            return;
        }
        finally {
            this.updating = false;
        }
    }

    @Override
    public void projectClosed(Project param1) {
    }

    public static boolean accessUpdating(HelpSettingsView inst) {
        return inst.updating;
    }

    public static JCheckBox accessCheckBox(HelpSettingsView inst) {
        return inst.showTipsCheckBox;
    }

    public static JComboBox accessComboBox(HelpSettingsView inst) {
        return inst.topicComboBox;
    }


    private static JLabel a(String param0) {
        return new JLabel(param0);
    }
    private static JComponent e(String param0, int param1, int param2) {
        JTextArea v3 = new JTextArea(param0, param1, param2);
        v3.setLineWrap(true);
        v3.setWrapStyleWord(true);
        return new JScrollPane(v3);
    }
    private static JComponent y(JComponent param0) {
        return param0;
    }
}
