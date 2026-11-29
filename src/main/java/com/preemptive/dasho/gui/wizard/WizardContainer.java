package com.preemptive.dasho.gui.wizard;

import com.preemptive.dasho.gui.controls.EventDispatchRunnable;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.app.licensing.LicenseManager;
import com.preemptive.dasho.gui.controls.LinkActionListener;
import com.preemptive.dasho.gui.controls.LinkTextPane;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.support.logging.ScanException;
import com.preemptive.dasho.bytecode.analysis.StacklessException;
import com.preemptive.dasho.support.logging.StringMessageListener;
import com.preemptive.dasho.gui.controls.SwingSupport;
import com.preemptive.dasho.app.UpdateChecker;
import com.preemptive.dasho.gui.controls.UrlLauncher;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.net.MalformedURLException;
import java.net.URL;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.LineBorder;

public class WizardContainer
extends JPanel
implements StringMessageListener<String> {
    private static final boolean HEADLESS = UrlLauncher.isDesktopSupported();
    private final WizardPanel controller;
    private final ProductInfo productInfo;
    private final LicenseManager license;
    private final String startupErrorMessage;
    private JPanel contentPanel;
    private LinkTextPane linkTextPane;
    private JButton cancelButton;
    private JButton finishButton;
    private JLabel statusLabel;
    private final LinkActionListener linkListener = new LinkActionListener(this);
    private final UpdateChecker activationAssistant;
    private WizardState state;
    private String activationToken = "";
    private URL activationUrl;
    private boolean activated;

    public WizardContainer(WizardPanel param1, ProductInfo param2, LicenseManager param3, String param4) {
        this.controller = param1;
        this.productInfo = param2;
        this.license = param3;
        this.startupErrorMessage = param4;
        this.activationAssistant = new UpdateChecker(param2);
        Dimension v5 = new Dimension(480, 340);
        this.setBackground(Color.WHITE);
        this.setPreferredSize(v5);
        this.setMinimumSize(v5);
        try {
            this.activationUrl = this.activationAssistant.getUpdateUrl();
            return;
        }
        catch (ScanException | MalformedURLException exception) {
            this.activationUrl = null;
            return;
        }
    }

    public void activationSucceeded(String param1) {
        if (this.state != WizardState.BROWSER) {
            return;
        }
        EventDispatchRunnable.runOnEventDispatchThread(() -> {
            if (param1 == null) {
                this.setActivated(true);
                return;
            }
            this.activationToken = param1;
            this.activateManually(param1);
        });
    }

    public void showErrorMessage() {
        if (this.startupErrorMessage != null) {
            JOptionPane.showMessageDialog(SwingSupport.findFrameAncestor(this), this.startupErrorMessage, "Error", 0);
        }
    }

    public boolean isActivated() {
        return this.activated;
    }

    public WizardState getState() {
        return this.state;
    }

    public void openBrowser() {
        this.activationAssistant.checkForUpdates();
    }

    public void layoutComponents() {
        this.setLayout(new BorderLayout());
        JLabel v1 = new JLabel(String.format("<html><h1>%s</h1></html>", this.productInfo.getProductNameForDisplay()), 0);
        v1.setBackground(Color.WHITE);
        v1.setOpaque(true);
        this.add((Component)v1, "North");
        this.contentPanel = new JPanel();
        this.contentPanel.setBackground(Color.WHITE);
        this.contentPanel.setLayout(new GridBagLayout());
        this.cancelButton = new JButton("Cancel");
        this.cancelButton.addActionListener(this.controller);
        this.cancelButton.setAlignmentX(0.0f);
        this.finishButton = new JButton("Finish");
        this.finishButton.addActionListener(this.controller);
        this.finishButton.setAlignmentX(1.0f);
        this.linkTextPane = new LinkTextPane("", this.linkListener);
        this.linkTextPane.setAlignmentX(0.0f);
        this.statusLabel = new JLabel();
        this.statusLabel.setVisible(false);
        this.statusLabel.setHorizontalAlignment(0);
        this.statusLabel.setBackground(Color.BLACK);
        this.statusLabel.setForeground(Color.WHITE);
        this.statusLabel.setBorder(new LineBorder(Color.BLACK));
        this.statusLabel.setOpaque(true);
        JPanel v2 = new JPanel(){

            @Override
            public Insets getInsets() {
                return new Insets(5, 20, 15, 20);
            }
        };
        v2.setBackground(Color.WHITE);
        v2.setLayout(new GridBagLayout());
        v2.add((Component)this.cancelButton, new GridBagConstraintsBuilder(0, 0).insetsAll(5).anchorSouthEast());
        v2.add((Component)this.linkTextPane, new GridBagConstraintsBuilder(0, 1).fillBoth().expandBoth().insetsAll(5).gridWidth(2).anchorSouthEast());
        v2.add((Component)this.statusLabel, new GridBagConstraintsBuilder(0, 1).fillBoth().insetsAll(5).gridWidth(2).anchorCenter());
        v2.add((Component)this.finishButton, new GridBagConstraintsBuilder(0, 2).expandBoth().insetsAll(5).anchorSouth());
        v2.setComponentZOrder(this.linkTextPane, 1);
        v2.setComponentZOrder(this.statusLabel, 0);
        this.add((Component)v2, "South");
        this.add((Component)this.contentPanel, "Center");
        this.state = WizardState.INITIAL;
        this.setButtonsEnabled(false, false, false);
        this.setMessage("<font size=\"+1\">You must activate DashO before use.<br>This activation information will be saved for future runs of DashO on this machine.<br><br><br><center><b><a href=\"activate\">Click here to activate DashO</a></strong></center></font>");
    }

    private final void stateBrowser() {
        this.state = WizardState.BROWSER;
        this.setButtonsEnabled(true, false, true);
        this.setMessage("<font size=\"+1\"><strong>We've launched a new tab in your web browser.</strong> (If you do not see the tab, <a href=\"relaunch_jetty\">click here to re-launch it</a> or <a href=\"copy_manual\">click here to copy the URL to the clipboard</a>.)<br><br>Follow the instructions shown in the browser to activate DashO on this machine.</font>");
        this.linkTextPane.setText("If you have an <i>activation token</i>, you can instead <a href=\"manual\">click here to activate manually</a>.");
        this.relaunchBrowser();
    }

    private final void stateBrowserManual() {
        this.state = WizardState.BROWSER_MANUAL;
        this.setButtonsEnabled(true, false, true);
        if (this.activationUrl != null) {
            this.setMessage("<font size=\"+1\">A web browser could not be launched. <a href=\"copy_manual\">Click here to copy the URL to the clipboard</a> and then use a browser.<br><br>Follow the instructions shown in the browser to activate DashO on this machine.</font>");
        } else {
            this.setMessage("<font size=\"+1\">Please <a href=\"copy_support\">contact support</a> for an <i>activation token</i>.</font>");
        }
        this.linkTextPane.setText("Once you have an <i>activation token</i>, <a href=\"manual_non_standard\">click here to enter it</a>.");
        this.relaunchBrowser();
    }

    private final void stateDone() {
        this.state = WizardState.VALIDATING;
        this.setButtonsEnabled(true, false, true);
        this.linkTextPane.setText("&nbsp;");
        this.setMessage("<font size=\"+1\">Checking DashO license, please wait...</font>");
        JProgressBar v1 = new JProgressBar();
        v1.setIndeterminate(true);
        this.contentPanel.add((Component)v1, new GridBagConstraintsBuilder(1, 0).fillBoth().insetsSymmetric(5, 25));
        this.relaunchBrowser();
    }

    private final void setStatusMessage(String param1) {
        this.state = WizardState.FAILED;
        this.setButtonsEnabled(true, false, true);
        if (HEADLESS) {
            this.setFinishEnabled(true);
        } else {
            this.linkTextPane.setText("&nbsp;");
        }
        this.contentPanel.removeAll();
        LinkTextPane v2 = this.createLinkPane("<font color=\"#FF0000\"size=\"+1\">&#10008; Product activation failed. The error is shown below.</font>");
        this.contentPanel.add((Component)v2, new GridBagConstraintsBuilder(0, 0).fillBoth().insetsEach(0, 20, 5, 20));
        JTextArea v3 = new JTextArea(param1);
        v3.setEditable(false);
        v3.setLineWrap(true);
        v3.setWrapStyleWord(true);
        v3.setForeground(Color.RED);
        v3.setBorder(new LineBorder(Color.BLACK, 1, false));
        this.contentPanel.add((Component)v3, new GridBagConstraintsBuilder(1, 0).gridHeight(3).expandY().fillHorizontal().insetsSymmetric(5, 20).anchorSouthEast());
        LinkTextPane v4 = this.createLinkPane("<font size=\"+1\"><a href=\"manual\">Click here to retry activation</a> with an activation token.</font>");
        this.contentPanel.add((Component)v4, new GridBagConstraintsBuilder(4, 0).expandBoth().fillHorizontal().anchorSouthEast().insetsSymmetric(5, 20));
        this.relaunchBrowser();
    }

    private final void setActivated(boolean param1) {
        this.state = WizardState.MANUAL;
        this.setButtonsEnabled(true, false, true);
        this.setMessage("<font size=\"+1\">To activate manually, you will need to enter an <strong>activation token</strong>. You might receive this token from the activation process in your browser, or from PreEmptive support.</font>");
        this.setFinishEnabled(param1);
        JPanel v2 = new JPanel();
        v2.setLayout(new GridBagLayout());
        v2.setBackground(Color.WHITE);
        JLabel v3 = new JLabel("Activation Token:");
        v3.setBackground(Color.WHITE);
        v3.setOpaque(true);
        v2.add((Component)v3, new GridBagConstraintsBuilder(0, 0).gridWidth(3).fillBoth().anchorSouthEast());
        final JButton v4 = new JButton("Activate");
        final JTextField v5 = new JTextField();
        v5.addKeyListener(new KeyAdapter(){

            @Override
            public void keyReleased(KeyEvent param1) {
                super.keyReleased(param1);
                v4.setEnabled(!v5.getText().trim().isEmpty());
            }
        });
        v5.setText(this.activationToken);
        v4.setEnabled(!this.activationToken.isEmpty());
        v2.add((Component)v5, new GridBagConstraintsBuilder(1, 0).gridWidth(3).fillBoth().insetsSymmetric(5, 0).anchorSouthEast());
        v2.add((Component)v4, new GridBagConstraintsBuilder(2, 2).gridWidth(1).expandBoth().insetsSymmetric(5, 0).anchorSouth());
        this.contentPanel.add((Component)v2, new GridBagConstraintsBuilder(1, 0).gridHeight(4).fillHorizontal().insetsSymmetric(5, 25));
        v4.addActionListener(param2 -> {
            this.activationToken = v5.getText().trim();
            this.activateManually(this.activationToken);
        });
        this.relaunchBrowser();
    }

    private final void setFinishEnabled(boolean param1) {
        this.linkTextPane.setText(param1 ? "You can instead <a href=\"browser\">click here to activate with your web browser</a>." : "If necessary, <a href=\"manual_browser\">click here to return to the browser page</a>.");
    }

    private final void clearStatusMessage() {
        this.state = WizardState.FINISHED;
        this.finishButton.setText("Finish");
        this.setButtonsEnabled(false, true, false);
        this.setMessage("<center><font size=\"+1\" style=\"color:green\">&#10003; You have successfully activated DashO on this machine.</font></center>");
        this.relaunchBrowser();
    }

    private final void setMessage(String param1) {
        this.contentPanel.removeAll();
        LinkTextPane v2 = this.createLinkPane(param1);
        this.contentPanel.add((Component)v2, new GridBagConstraintsBuilder(0, 0).fillBoth().expandX().insetsEach(0, 20, 5, 20));
    }

    private final void relaunchBrowser() {
        this.revalidate();
        this.repaint();
    }

    private final void setButtonsEnabled(boolean param1, boolean param2, boolean param3) {
        this.cancelButton.setVisible(param1);
        this.finishButton.setVisible(param2);
        this.linkTextPane.setVisible(param3);
    }

    private final void cancel() {
        if (!HEADLESS) {
            this.stateBrowserManual();
            return;
        }
        this.activationAssistant.applyResponse(this);
    }

    private final void activateManually(@NonNull String param1) {
        this.stateDone();
        new Thread(() -> {
            try {
                this.license.setValidationStatus(param1, true);
                this.activated = true;
                EventDispatchRunnable.runOnEventDispatchThread(this::clearStatusMessage);
            }
            catch (StacklessException v2) {
                this.activated = false;
                EventDispatchRunnable.runOnEventDispatchThread(() -> this.setStatusMessage(v2.getMessage()));
            }
        }).start();
    }

    private final LinkTextPane createLinkPane(String param1) {
        LinkTextPane v2 = new LinkTextPane("", this.linkListener);
        v2.setText(param1);
        return v2;
    }

    private final void setActivationUrl(URL param1) {
        if (HEADLESS) {
            UrlLauncher.tryOpenUrl(param1);
        }
    }

    private final void copyUrlToClipboard(String param1) {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(param1), null);
        this.statusLabel.setText("<html>Copied URL to clipboard</html>");
        this.statusLabel.setVisible(true);
        new Thread(() -> {
            try {
                Thread.sleep(3000L);
            }
            catch (InterruptedException interruptedException) {}
            EventDispatchRunnable.runOnEventDispatchThread(() -> this.statusLabel.setVisible(false));
        }).start();
    }

    public static /* synthetic */ UpdateChecker getAssistant(WizardContainer param0) {
        return param0.activationAssistant;
    }

    public static /* synthetic */ void setInitialState(WizardContainer param0) {
        param0.stateBrowser();
    }

    public static /* synthetic */ void showActivationMessage(WizardContainer param0) {
        param0.cancel();
    }

    public static /* synthetic */ boolean isFinishAllowed() {
        return HEADLESS;
    }

    public static /* synthetic */ void setActivatedFlag(WizardContainer param0, boolean param1) {
        param0.setActivated(param1);
    }

    public static /* synthetic */ void resetState(WizardContainer param0) {
        param0.stateBrowserManual();
    }

    public static /* synthetic */ URL getActivationUrl(WizardContainer param0) {
        return param0.activationUrl;
    }

    public static /* synthetic */ void setTokenField(WizardContainer param0, String param1) {
        param0.copyUrlToClipboard(param1);
    }

    public static /* synthetic */ void setUrl(WizardContainer param0, URL param1) {
        param0.setActivationUrl(param1);
    }

    @Override
    public void onMessage(String param1) {
        if (this.statusLabel != null) {
            this.statusLabel.setText(param1);
        }
    }
}
