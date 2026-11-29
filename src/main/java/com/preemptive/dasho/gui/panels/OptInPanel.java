package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.HyperlinkActionListener;
import com.preemptive.dasho.project.rules.HyperlinkMatcher;
import com.preemptive.dasho.gui.controls.LookAndFeelHelper;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.app.UserPreferences;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.text.StyledDocument;
import javax.swing.text.html.HTMLEditorKit;

public final class OptInPanel
extends PaddingPanel {
    private JScrollPane scrollPane = new JScrollPane();
    private final JRadioButton optInButton = new JRadioButton("Yes, I am willing to participate in the Customer Feedback Program.");
    private final JRadioButton optOutButton = new JRadioButton("No, I choose to not participate.");
    private final AbstractAction optInAction = new AbstractAction(ResourceBundleHelper.getVersion()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            if (OptInPanel.this.optInButton.isEnabled()) {
                UserPreferences.setTelemetryOptIn(OptInPanel.this.optInButton.isSelected());
            }
            OptInPanel.this.firePropertyChange("OptInPanel.Action", 0, 1);
        }
    };
    private final AbstractAction optOutAction = new AbstractAction(ResourceBundleHelper.getProductName()){

        @Override
        public void actionPerformed(ActionEvent param1) {
            OptInPanel.this.firePropertyChange("OptInPanel.Action", 0, 2);
        }
    };

    public OptInPanel(ProductInfo param1) {
        ButtonGroup v2 = new ButtonGroup();
        v2.add(this.optInButton);
        v2.add(this.optOutButton);
        HTMLEditorKit v3 = new HTMLEditorKit();
        StyledDocument v4 = (StyledDocument)v3.createDefaultDocument();
        this.scrollPane.setHorizontalScrollBarPolicy(31);
        this.scrollPane.setVerticalScrollBarPolicy(20);
        this.scrollPane.setBorder(null);
        JPanel v5 = this.buildContent(v3, v4, "<h3>Help improve <i>PreEmptive Protection DashO</i></h3><p>Help us help you! One of our goals at PreEmptive is to make our products as effective and useful as possible for our customers, and one of the ways we do that is by collecting application usage data on a voluntary basis from our users. We use this information to improve the quality, reliability, and usability of the software you use.</p><p>If you choose to participate in this program:</p><div style=\"padding: 8px;\"><h4 style=\"margin: 0;\">PreEmptive <b><i>will</i></b></h4><ul style=\"margin-top: 0; margin-bottom: 0;\"><li>Collect information about your software and hardware configurations.</li><li>Collect information about how you use our software to identify trends and usage patterns.</li></ul></div><div style=\"padding: 8px;\"><h4 style=\"margin: 0;\">PreEmptive <b><i>will not</i></b></h4><ul style=\"margin-top: 0; margin-bottom: 0;\"><li>Collect your source code or proprietary data.</li></ul></div><p>This is a voluntary program and you can stop participating at any time.</p>", this.scrollPane);
        JPanel v6 = this.buildContent(v3, v4, "<p>Read our <a href=\"https://www.sembi.com/legal/preemptive/\">privacy policy</a>.</p>", null);
        int v7 = this.padding / 2;
        int v8 = 3 * this.padding / 2;
        int v9 = 2 * this.padding;
        v5.setPreferredSize(new Dimension((int)((double)this.optInButton.getPreferredSize().width * 1.3), this.optInButton.getPreferredSize().height * 17));
        this.add((Component)v5, new GridBagConstraintsBuilder(0, 0).fillHorizontal().expandBoth().insetsEach(v8, this.padding, v7, v9));
        this.add((Component)OptInPanel.applyOpaqueBorder((JComponent)this.optInButton), new GridBagConstraintsBuilder(1, 0).fillBoth().anchorNorth().expandX().insetsEach(v7, this.padding, 0, v9));
        this.add((Component)OptInPanel.applyOpaqueBorder((JComponent)this.optOutButton), new GridBagConstraintsBuilder(2, 0).fillBoth().anchorNorth().insetsEach(0, this.padding, 0, v9));
        this.add((Component)v6, new GridBagConstraintsBuilder(3, 0).fillBoth().anchorNorth().insetsEach(0, this.padding, v8, v9));
        this.add((Component)this.createPanel(), new GridBagConstraintsBuilder(4, 0).fillBoth().anchorNorthWest());
        this.optInAction.setEnabled(false);
        ChangeListener v10 = new ChangeListener(){

            @Override
            public void stateChanged(ChangeEvent param1) {
                OptInPanel.this.optInAction.setEnabled(OptInPanel.this.optInButton.isSelected() || OptInPanel.this.optOutButton.isSelected());
            }
        };
        this.optInButton.addChangeListener(v10);
        this.optOutButton.addChangeListener(v10);
        if (param1.isEvaluationLicense()) {
            this.optInButton.setSelected(true);
            this.optInButton.setEnabled(false);
            this.optOutButton.setEnabled(false);
            return;
        }
        (UserPreferences.isTelemetryOptIn() ? this.optInButton : this.optOutButton).setSelected(true);
    }

    private final JPanel buildContent(HTMLEditorKit param1, StyledDocument param2, String param3, JScrollPane param4) {
        JTextPane v5 = new JTextPane(param2);
        v5.setEditorKit(param1);
        v5.setEditable(false);
        v5.setBorder(new EmptyBorder(0, 0, 0, 0));
        Color v6 = LookAndFeelHelper.getColor("Label.background");
        v5.setBackground(v6);
        String v7 = Integer.toHexString(v6.getRGB() & 0xFFFFFF);
        v5.setText("<html><body bgcolor=\"#" + v7 + "\">" + param3 + "</body></html>");
        if (param3.contains("href=")) {
            v5.addHyperlinkListener(new HyperlinkActionListener(new HyperlinkMatcher[0]));
        }
        JPanel v8 = new JPanel();
        if (param4 != null) {
            v8.setLayout(new BorderLayout());
            param4.setViewportView(v5);
            v8.add((Component)param4, "Center");
            return v8;
        }
        v8.setLayout(new GridBagLayout());
        v8.add((Component)v5, new GridBagConstraintsBuilder(0, 0).fillBoth().anchorNorth().expandBoth().insetsEach(0, 0, 0, 0));
        return v8;
    }

    @Override
    public JPanel createPanel() {
        this.contentPanel.setLayout(new GridLayout(1, 2, this.padding, 0));
        this.contentPanel.add(OptInPanel.applyOpaqueBorder((JComponent)new JButton(this.optInAction)));
        this.contentPanel.add(OptInPanel.applyOpaqueBorder((JComponent)new JButton(this.optOutAction)));
        return super.createPanel();
    }

    public void applySelection() {
        SwingUtilities.invokeLater(new Runnable(){

            public void run() {
                OptInPanel.this.scrollPane.getViewport().setViewPosition(new Point(0, 0));
            }
        });
    }

    public static JRadioButton accessOptInButton(OptInPanel inst) {
        return inst.optInButton;
    }

    public static JRadioButton accessOptOutButton(OptInPanel inst) {
        return inst.optOutButton;
    }

    public static AbstractAction accessOptInAction(OptInPanel inst) {
        return inst.optInAction;
    }

    public static JScrollPane accessScrollPane(OptInPanel inst) {
        return inst.scrollPane;
    }
}
