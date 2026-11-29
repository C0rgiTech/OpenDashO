package com.preemptive.dasho;

import com.preemptive.dasho.ConsolePanel;
import com.preemptive.dasho.DescriptionTableModel;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.MessagePanel;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.SeverityMessage;
import javax.swing.JTabbedPane;

public final class OutputArea
extends JTabbedPane {
    private final DescriptionTableModel descriptionModel;
    private final ConsolePanel consolePanel;
    private final MessagePanel messagePanel;
    private final LogPrintStream logStream;

    public OutputArea(final DescriptionTableModel param1) {
        this.descriptionModel = param1;
        this.consolePanel = new ConsolePanel(param1);
        this.messagePanel = new MessagePanel(param1);
        this.logStream = new LogPrintStream(this.consolePanel.getOutputStream()){

            @Override
            public void printMessage2(SeverityMessage param12) {
                super.printMessage2(param12);
                param1.addDescription(param12);
            }
        };
    }

    public final boolean hasDescription() {
        return this.descriptionModel.isModified();
    }

    public final void clearOutput() {
        this.setSelectedComponent(this.messagePanel);
    }

    public final void showConsole() {
        this.setSelectedComponent(this.consolePanel);
    }

    public final void showMessages() {
        this.addTab(ResourceBundleHelper.getString("OutputArea.ConsoleTab"), this.consolePanel);
        this.consolePanel.appendPrompt();
        this.addTab(ResourceBundleHelper.getString("OutputArea.ProblemsTab"), this.messagePanel);
        this.messagePanel.initialize();
    }

    public ConsolePanel getConsolePanel() {
        return this.consolePanel;
    }

    public void reset() {
        if (this.getTabCount() < 2) {
            this.removeAll();
            this.addTab(ResourceBundleHelper.getString("OutputArea.ConsoleTab"), this.consolePanel);
            this.addTab(ResourceBundleHelper.getString("OutputArea.ProblemsTab"), this.messagePanel);
        }
        this.consolePanel.setLogging(true);
    }

    public final LogPrintStream getLogStream() {
        return this.logStream;
    }

    public final void clearDescriptions() {
        this.consolePanel.closeConsole();
    }
}

