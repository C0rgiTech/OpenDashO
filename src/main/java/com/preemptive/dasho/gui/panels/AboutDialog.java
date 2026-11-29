package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.BufferedImageLoader;
import com.preemptive.dasho.support.time.CurrentDateProvider;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.support.text.HtmlTextUtils;
import com.preemptive.dasho.app.licensing.License;
import com.preemptive.dasho.gui.controls.LinkTextPane;
import com.preemptive.dasho.gui.controls.LookAndFeelHelper;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.Pair;
import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.support.text.StringUtils;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import javax.annotation.Nullable;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.ToolTipManager;
import javax.swing.border.MatteBorder;

public final class AboutDialog
extends JDialog {
    private static final String TITLE = ResourceBundleHelper.getString("About.title");
    private final BufferedImage logoImage = BufferedImageLoader.loadImage("about.png");
    private final JLabel iconLabel = AboutDialog.getMessageLabel();
    private final JLabel nameLabel = AboutDialog.getMessageLabel();
    private final JTextField versionField = AboutDialog.getVersionField();
    private final JLabel buildLabel = AboutDialog.getMessageLabel();
    private final JLabel vendorLabel = AboutDialog.getMessageLabel();
    private final JLabel copyrightLabel = new JLabel();
    private final JTextField licenseField = AboutDialog.getVersionField();
    private final JTextPane creditsPane = new LinkTextPane("ignored");
    private final JButton closeButton = new JButton(ResourceBundleHelper.getVersion());
    private final JLabel licenseLabel = new JLabel();
    private final JFrame parentFrame;
    private boolean modal;

    public AboutDialog(JFrame param12, ProductInfo param2) {
        super(param12, TITLE + param2.getProductName(), true);
        Platform v3 = PlatformUtils.getInstance();
        if (!v3.isWindows() && !v3.isMacOs()) {
            this.versionField.setForeground(Color.BLACK);
        }
        this.parentFrame = param12;
        this.buildLabel.setForeground(Color.WHITE);
        this.setResizable(false);
        this.addWindowListener(new WindowAdapter(){

            @Override
            public void windowClosing(WindowEvent param1) {
                AboutDialog.this.buildDialog();
            }
        });
        this.closeButton.addActionListener(param1 -> this.buildDialog());
        this.setProductInfo(param2);
        this.showDialog();
    }

    public AboutDialog(JFrame param1, ProductInfo param2, @Nullable License param3) {
        this(param1, param2);
        this.setLicense(param3 != null ? param3 : new License());
        this.showDialog();
    }

    private static String resolveResource(String param0) {
        return HtmlTextUtils.nullToEmpty(param0).replaceAll("&", "&amp;").replaceAll(" ", "&nbsp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;");
    }

    private final void setLicense(@NonNull License param1) {
        Pair<String, String> v6;
        StringBuilder v2 = new StringBuilder("Licensed to: ");
        StringBuilder v3 = new StringBuilder("<html><font size=\"3\">");
        v2.append(param1.getKeyId());
        v3.append(param1.getLicenseKey());
        if (!param1.getDirty()) {
            v3.append(" (from ");
            if (param1.getModified()) {
                v3.append("environment)");
            } else {
                v3.append("file)");
            }
        }
        this.versionField.setText(v2.toString());
        this.buildLabel.setText(v3.append("</font></html>").toString());
        StringBuilder v4 = new StringBuilder().append("<html><font size=\"3\">").append(param1.getLicenseDescription()).append("<br/>").append(param1.getUsageStatement(true));
        this.vendorLabel.setText(v4.append("</font></html>").toString());
        String v5 = param1.getExpirationMessage(new CurrentDateProvider());
        if (v5 != null) {
            v6 = this.createLink(v5);
            this.copyrightLabel.setText(String.format("%s%s%s", param1.isExpired() ? "<html><font size=\"3\">" : "<html><font style=\"color:red\" size=\"3\">", v6.getLeft(), "</font></html>"));
            this.copyrightLabel.setToolTipText(v6.getRight());
        }
        if ((v5 = StringUtils.reverse(param1.getLicensee())) != null) {
            this.modal = true;
            v6 = this.createLink(v5);
            this.licenseField.setText(v6.getLeft());
            this.licenseField.setForeground(param1.isValid() ? Color.RED : Color.BLACK);
            this.licenseField.setToolTipText(v6.getRight());
        }
        this.showDialog();
    }

    public final void buildDialog() {
        this.setVisible(false);
        this.dispose();
    }

    @Override
    public void setVisible(boolean param1) {
        if (param1) {
            JLabel jLabel = this.buildLabel;
            jLabel.setVisible(StringUtils.reverse(jLabel.getText()) != null);
            this.pack();
            this.setLocationRelativeTo(this.parentFrame);
            this.closeButton.requestFocus();
        }
        super.setVisible(param1);
    }

    private final void setProductInfo(ProductInfo param1) {
        ToolTipManager.sharedInstance().setInitialDelay(0);
        JPanel v2 = new JPanel(new GridBagLayout());
        ImagePreviewPanel v3 = new ImagePreviewPanel(this.logoImage, 0.5);
        this.setContentPane(v2);
        v2.add((Component)v3, new GridBagConstraintsBuilder(0, 0).gridHeight(7).gridWidth(2));
        this.iconLabel.setText("<html><font size=\"3\">v" + AboutDialog.resolveResource(param1.getVersionWithBuild()) + "</font></html>");
        this.nameLabel.setText("<html><font size=\"3\">Java " + AboutDialog.resolveResource(System.getProperty("java.version")) + "</font></html>");
        this.creditsPane.setForeground(Color.BLACK);
        this.creditsPane.setText(String.format("<html><div align=\"right\"><font size=\"3\">Copyright&nbsp;1998-%d<br>PreEmptive&nbsp;Solutions,&nbsp;LLC.<br>All Rights Reserved.<br><a href=\"https://www.preemptive.com\">www.preemptive.com</a></font></div></html>", param1.getReleaseYear()));
        this.licenseLabel.setBorder(new MatteBorder(1, 0, 0, 0, LookAndFeelHelper.getColor("controlDkShadow")));
        v3.add(this.iconLabel);
        v3.add(this.nameLabel);
        v3.add(this.versionField);
        v3.add(this.buildLabel);
        v3.add(this.creditsPane);
        v3.add(this.vendorLabel);
        v3.add(this.copyrightLabel);
        v3.add(this.licenseField);
        this.licenseField.setFont(new Font(null, 0, 12));
        v2.add((Component)this.licenseLabel, new GridBagConstraintsBuilder(7, 0).gridWidth(2).fillBoth().anchorNorth());
        v2.add((Component)this.closeButton, new GridBagConstraintsBuilder(8, 0).gridWidth(2).expandBoth().anchorWest().insetsAll(5));
    }

    private final void showDialog() {
        int v1 = (int)this.iconLabel.getPreferredSize().getHeight();
        int v2 = Math.max(170, 164 + (117 - (int)Math.round(6.5 * (double)v1)) / 2);
        AboutDialog.addHeader(this.iconLabel, v2);
        AboutDialog.addHeader(this.nameLabel, v2 += v1);
        v2 = (int)((double)v2 + (double)v1 * 1.5);
        AboutDialog.addHeader(this.versionField, v2);
        this.versionField.setBounds(5, v2, this.versionField.getWidth(), v1);
        AboutDialog.addHeader(this.buildLabel, v2 += v1);
        AboutDialog.addHeader(this.vendorLabel, v2 + v1);
        int v3 = (int)this.creditsPane.getPreferredSize().getWidth();
        int v4 = (int)this.creditsPane.getPreferredSize().getHeight();
        AboutDialog.addField(this.creditsPane, Math.max(440, 615 - v3), Math.max(165, 282 - v4));
        if (this.modal) {
            AboutDialog.addField(this.copyrightLabel, 5, 285);
            AboutDialog.addField(this.licenseField, 5, 285 + v1);
        } else {
            AboutDialog.addField(this.copyrightLabel, 5, 285 + v1);
        }
    }

    private static void addHeader(JComponent param0, int param1) {
        AboutDialog.addField(param0, 5, param1);
    }

    private static void addField(JComponent param0, int param1, int param2) {
        Dimension v3 = param0.getPreferredSize();
        param0.setBounds(param1, param2, v3.width, v3.height);
    }

    private static JLabel getMessageLabel() {
        JLabel v0 = new JLabel();
        v0.setForeground(Color.WHITE);
        return v0;
    }

    private static JTextField getVersionField() {
        JTextField v0 = new JTextField();
        v0.setForeground(Color.WHITE);
        v0.setBackground(new Color(0, 0, 0, 0));
        v0.setOpaque(false);
        v0.setBorder(BorderFactory.createEmptyBorder());
        v0.setEditable(false);
        v0.setFont(new Font(null, 0, 12));
        return v0;
    }

    private final Pair<String, String> createLink(@NonNull String param1) {
        int v4;
        String v2 = param1;
        int v3 = this.getParent().getGraphics().getFontMetrics().stringWidth(param1);
        if (v3 > (v4 = this.logoImage.getWidth() / 2 - 10)) {
            double v5 = (double)v3 / (double)param1.length();
            int v7 = (int)((double)v4 / v5) - 1;
            param1 = StringUtils.abbreviate(param1, v7);
        } else {
            v2 = null;
        }
        return Pair.createc9y(param1, v2);
    }
}
