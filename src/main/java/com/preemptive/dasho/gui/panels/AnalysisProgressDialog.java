package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.support.logging.ProgressListener;
import com.preemptive.dasho.gui.wizard.ProjectWizardPage;
import com.preemptive.dasho.gui.controls.SwingSupport;
import com.preemptive.dasho.project.xml.XmlDocument;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.Toolkit;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import javax.swing.border.LineBorder;

public class AnalysisProgressDialog
extends JDialog
implements ProgressListener {
    private final JLabel statusLabel = new JLabel();
    private final JProgressBar progressBar = new JProgressBar();
    private boolean finished;
    private String message = null;

    public static AnalysisProgressDialog createDialog(ProjectWizardPage param0) {
        AnalysisProgressDialog v1 = new AnalysisProgressDialog(SwingSupport.findDialogAncestor((Component)((Object)param0)));
        v1.setLocationRelativeTo(SwingUtilities.getRoot((Component)((Object)param0)));
        return v1;
    }

    private AnalysisProgressDialog(Dialog param1) {
        super(param1, "Analyzer", true);
        this.setUndecorated(true);
        this.statusLabel.setPreferredSize(new Dimension(512, 32));
        this.statusLabel.setOpaque(true);
        this.statusLabel.setBackground(Color.WHITE);
        this.progressBar.setIndeterminate(true);
        JPanel v2 = (JPanel)this.getContentPane();
        v2.setOpaque(true);
        v2.setBackground(Color.WHITE);
        this.setBackground(Color.WHITE);
        v2.setBorder(new LineBorder(Color.BLACK));
        v2.setLayout(new GridBagLayout());
        v2.add((Component)this.statusLabel, new GridBagConstraintsBuilder(0, 0).fillBoth().insetsAll(8).expandBoth());
        v2.add((Component)this.progressBar, new GridBagConstraintsBuilder(1, 0).fillBoth().insetsAll(8).expandX());
        this.pack();
    }

    public void startTask(final XmlDocument param1) {
        java.util.Objects.requireNonNull(param1, "Analysis task");
        java.util.concurrent.atomic.AtomicReference<Throwable> failure = new java.util.concurrent.atomic.AtomicReference<>();
        Thread worker = new Thread(){

            public void run() {
                try {
                    param1.setEntityResolver(AnalysisProgressDialog.this);
                    AnalysisProgressDialog.accessFinished(AnalysisProgressDialog.this, true);
                    param1.readEntries();
                    AnalysisProgressDialog.accessFinished(AnalysisProgressDialog.this, true);
                    AnalysisProgressDialog.this.showStatus("");
                }
                catch (Exception v1) {
                    failure.set(v1);
                    System.err.println("Exception during '" + AnalysisProgressDialog.this.message + "'");
                    v1.printStackTrace();
                }
                finally {
                    param1.setErrorHandler(AnalysisProgressDialog.this);
                    SwingUtilities.invokeLater(AnalysisProgressDialog.this::dispose);
                }
            }

            @Override
            public synchronized void start() {
                this.setPriority(6);
                this.setName("WizardAnalysisThread");
                super.start();
            }
        };
        SwingUtilities.invokeLater(worker::start);
        this.setVisible(true);
        if (failure.get() != null) {
            throw new java.lang.reflect.UndeclaredThrowableException(failure.get());
        }
    }

    private final void showStatus(final String param1) {
        this.message = param1;
        Runnable v2 = new Runnable(){

            public void run() {
                AnalysisProgressDialog.this.statusLabel.setText(param1);
            }
        };
        try {
            if (this.finished) {
                SwingUtilities.invokeAndWait(v2);
                this.finished = false;
            } else {
                SwingUtilities.invokeLater(v2);
                while (Toolkit.getDefaultToolkit().getSystemEventQueue().peekEvent() != null) {
                    Thread.yield();
                }
            }
        }
        catch (Exception exception) {}
    }

    @Override
    public void addProjectEntry(XmlDocument param1, String param2) {
        this.showStatus("Analyzing " + param2 + "\u2026");
    }

    @Override
    public void addProjectDirectory(XmlDocument param1, String param2) {
        this.showStatus("Analyzing " + XmlDocument.getAttributeValue(param2) + "\u2026");
    }

    @Override
    public void removeProject(XmlDocument param1) {
        this.showStatus("Analysis complete.");
    }

    @Override
    public void addProject(XmlDocument param1) {
        this.showStatus("Beginning analysis\u2026");
    }

    @Override
    public void removeProjectEntry(XmlDocument param1, String param2) {
        this.showStatus(param2 + "\u2026");
    }

    public static /* synthetic */ boolean accessFinished(AnalysisProgressDialog param0, boolean param1) {
        param0.finished = param1;
        return param1;
    }

    public static String accessProgressText(AnalysisProgressDialog inst) {
        return inst.message;
    }

    public static JLabel accessStatusLabel(AnalysisProgressDialog inst) {
        return inst.statusLabel;
    }
}
