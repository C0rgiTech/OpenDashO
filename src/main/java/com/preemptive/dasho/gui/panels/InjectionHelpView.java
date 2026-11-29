package com.preemptive.dasho.gui.panels;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.gui.controls.EnumComboBox;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.project.model.InjectionSettings;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.rules.ProjectListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.engine.protection.ShelfLifeTarget;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.JCheckBox;
import javax.swing.JLabel;

public final class InjectionHelpView
extends HelpContentView
implements ProjectListener {
    /** CFR dropped this helper; rebuild the label used in grid layouts. */
    private boolean enableCheckBox;
    private final JCheckBox titleLabel = new JCheckBox();
    private final JLabel descriptionLabel = InjectionHelpView.a((String)"EnableLabel");
    private final JCheckBox optionCheckBox = new JCheckBox();
    private final JCheckBox verboseCheckBox = new JCheckBox();
    private JLabel hintLabel;
    private final EnumComboBox<ShelfLifeTarget> controller = new EnumComboBox<ShelfLifeTarget>(){

        public void onSelectionChanged(ShelfLifeTarget param1) {
            if (!InjectionHelpView.this.enableCheckBox) {
                InjectionSettings v3;
                Project v2 = InjectionHelpView.this.getProject();
                InjectionSettings injectionSettings = v3 = v2 == null ? null : v2.getInjectionSettings();
                if (v3 != null && v3.getTarget() != param1) {
                    v3.setTarget(param1);
                    InjectionHelpView.this.updateActions();
                }
            }
        }
    };

    public InjectionHelpView() {
        super(new GridBagLayout());
        this.titleLabel.setName("Enable");
        this.optionCheckBox.setName("Honor");
        this.verboseCheckBox.setName("Strip");
        this.controller.setName("JavaEnv");
        this.controller.addEntry("Java 5 and up", ShelfLifeTarget.JAVA);
        this.controller.addEntry("Android 1.6 and up", ShelfLifeTarget.ANDROID);
    }

    @Override
    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        int v2 = UiMetrics.getCharWidth(this);
        this.add((Component)InjectionHelpView.e((String)"Checks", (int)v1, (int)v1), new GridBagConstraintsBuilder(0, 0).fillBoth().gridWidth(2));
        this.addToggleRow(this.descriptionLabel, this.optionCheckBox, 1, v1, v2);
        this.add((Component)InjectionHelpView.createContentPanel(), new GridBagConstraintsBuilder(2, 1).insetVertical(v1));
        this.createButtonRow("HonorLabel", this.optionCheckBox, 3, v1, v2);
        this.add((Component)InjectionHelpView.createContentPanel(), new GridBagConstraintsBuilder(4, 1).insetVertical(v1));
        this.createButtonRow("StripLabel", this.verboseCheckBox, 5, v1, v2);
        this.add((Component)InjectionHelpView.createContentPanel(), new GridBagConstraintsBuilder(6, 1).insetVertical(v1));
        this.hintLabel = InjectionHelpView.a((String)"JavaEnvLabel");
        this.add((Component)this.hintLabel, new GridBagConstraintsBuilder(7, 0).anchorSouth().insetsEach(v2, 0, 0, v1));
        this.add(this.controller, new GridBagConstraintsBuilder(7, 1).anchorSouthEast().insetsEach(v2, v2, 0, v1));
        this.add((Component)InjectionHelpView.createContentPanel(), new GridBagConstraintsBuilder(8, 1).expandBoth().insetBottom(v1));
        this.refreshCheckBoxes();
        this.layoutExtras();
    }

    private final void refreshCheckBoxes() {
        this.titleLabel.addItemListener(new OptionCheckBoxListener(){

            @Override
            public final boolean isSelected(InjectionSettings param1) {
                return param1.isInjectionActive();
            }

            @Override
            public final void setSelected(InjectionSettings param1, boolean param2) {
                param1.setEnabled(param2);
                InjectionHelpView injectionHelpView = InjectionHelpView.this;
                injectionHelpView.setProject2(injectionHelpView.getProject());
                InjectionHelpView.this.refresh();
            }
        });
        this.optionCheckBox.addItemListener(new OptionCheckBoxListener(){

            @Override
            public final boolean isSelected(InjectionSettings param1) {
                return param1.isHonorAnnotations();
            }

            @Override
            public final void setSelected(InjectionSettings param1, boolean param2) {
                param1.setHonorAnnotations(param2);
            }
        });
        this.verboseCheckBox.addItemListener(new OptionCheckBoxListener(){

            @Override
            public final boolean isSelected(InjectionSettings param1) {
                return param1.isStripAnnotations();
            }

            @Override
            public final void setSelected(InjectionSettings param1, boolean param2) {
                param1.setStripAnnotations(param2);
            }
        });
        this.controller.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                if (!InjectionHelpView.this.enableCheckBox) {
                    InjectionSettings v3;
                    Project v2 = InjectionHelpView.this.getProject();
                    InjectionSettings injectionSettings = v3 = v2 == null ? null : v2.getInjectionSettings();
                    if (v3 != null) {
                        ShelfLifeTarget v4 = (ShelfLifeTarget)((Object)InjectionHelpView.this.controller.getSelectedValue());
                        if (v3.getTarget() != v4) {
                            v3.setTarget(v4);
                            InjectionHelpView.this.updateActions();
                        }
                    }
                }
            }
        });
    }

    private final void layoutExtras() {
        ResourceBundleHelper.localizeComponent("Checks", this);
        this.titleLabel.setName("Enable");
    }

    @Override
    public void updateActions() {
        if (!this.enableCheckBox) {
            super.setEditable(false);
        }
    }

    @Override
    public void refresh() {
        Project v1 = this.getProject();
        int v2 = this.getComponentCount();
        if (!this.isWrapText()) {
            for (int v3 = 0; v3 < v2; ++v3) {
                if (this.getComponent(v3) instanceof JLabel) continue;
                this.getComponent(v3).setEnabled(false);
            }
        } else {
            boolean v3 = v1.getInjectionSettings().isInjectionActive();
            for (int v4 = 0; v4 < v2; ++v4) {
                if (this.getComponent(v4) instanceof JLabel) continue;
                this.getComponent(v4).setEnabled(v3);
            }
            this.titleLabel.setEnabled(true);
            this.descriptionLabel.setEnabled(true);
        }
        this.hintLabel.setVisible(v1 == null || !v1.isMode());
        this.controller.setVisible(v1 == null || !v1.isMode());
    }

    @Override
    public void setProject2(Project param1) {
        InjectionSettings v2 = param1 == null ? null : param1.getInjectionSettings();
        this.updateOptionCheckBox(v2);
        this.updateOptionLabel(v2);
        this.bindOption(v2);
        this.initOption(v2);
    }

    @Override
    public void projectClosed(Project param1) {
    }

    private final void initOption(InjectionSettings param1) {
        try {
            this.enableCheckBox = true;
            if (param1 == null) {
                this.controller.setSelectedIndex(-1);
            } else {
                this.controller.selectValue(param1.getTarget());
            }
            return;
        }
        finally {
            this.enableCheckBox = false;
        }
    }

    private final void bindOption(InjectionSettings param1) {
        try {
            this.enableCheckBox = true;
            this.verboseCheckBox.setSelected(param1 != null && param1.isStripAnnotations());
            return;
        }
        finally {
            this.enableCheckBox = false;
        }
    }

    private final void updateOptionLabel(InjectionSettings param1) {
        try {
            this.enableCheckBox = true;
            this.optionCheckBox.setSelected(param1 != null && param1.isHonorAnnotations());
            return;
        }
        finally {
            this.enableCheckBox = false;
        }
    }

    private final void updateOptionCheckBox(InjectionSettings param1) {
        try {
            this.enableCheckBox = true;
            boolean v2 = param1 != null && param1.isInjectionActive();
            this.titleLabel.setSelected(v2);
            return;
        }
        finally {
            this.enableCheckBox = false;
        }
    }

    private abstract class OptionCheckBoxListener
    implements ItemListener {
        private OptionCheckBoxListener() {
        }

        @Override
        public final void itemStateChanged(ItemEvent param1) {
            if (!InjectionHelpView.this.enableCheckBox) {
                InjectionSettings v3;
                Project v2 = InjectionHelpView.this.getProject();
                InjectionSettings injectionSettings = v3 = v2 == null ? null : v2.getInjectionSettings();
                if (v3 != null) {
                    boolean v4 = ((JCheckBox)param1.getSource()).isSelected();
                    if (this.isSelected(v3) != v4) {
                        this.setSelected(v3, v4);
                        InjectionHelpView.this.updateActions();
                    }
                }
            }
        }

        public abstract boolean isSelected(InjectionSettings var1);

        public abstract void setSelected(InjectionSettings var1, boolean var2);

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
}
