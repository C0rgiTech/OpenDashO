package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.DescriptionTableModel;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.gui.controls.PopupMenuMouseListener;
import com.preemptive.dasho.gui.controls.ResourceBundleHelper;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.OutputStream;
import java.util.Vector;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public final class ConsolePanel
extends JPanel {
    private final DescriptionTableModel textArea;
    private final JTextArea output = new JTextArea();
    private boolean input = false;
    private Vector<String> commandField = new Vector();
    private Thread logBuffer;
    private final OutputStream filterField = new OutputStream(){
        private final byte[] buffer = new byte[1];

        @Override
        public void write(byte[] param1) {
            this.writeLine(new String(param1));
        }

        @Override
        public void write(byte[] param1, int param2, int param3) {
            this.writeLine(new String(param1, param2, param3));
        }

        @Override
        public void write(int param1) {
            this.buffer[0] = (byte)param1;
            this.writeLine(new String(this.buffer));
        }

        @Override
        public void flush() {
            if (!ConsolePanel.this.input) {
                ConsolePanel.this.output.setCaretPosition(ConsolePanel.this.output.getDocument().getLength());
            }
        }

        private final void writeLine(String param1) {
            try {
                if (SwingUtilities.isEventDispatchThread()) {
                    ConsolePanel.this.output.append(param1);
                    this.flush();
                } else {
                    ConsolePanel.this.commandField.add(param1);
                }
            }
            catch (Exception exception) {}
        }
    };
    private final Action tableModel = ResourceBundleHelper.localizeAction("Console.CopyAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            ConsolePanel.this.output.copy();
        }

        @Override
        public void setEnabled(boolean param1) {
            super.setEnabled(param1 && ConsolePanel.this.output.getSelectionStart() != ConsolePanel.this.output.getSelectionEnd());
        }
    });
    private final Action scrollPane = ResourceBundleHelper.localizeAction("Console.SelectAllAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            ConsolePanel.this.output.selectAll();
        }
    });
    private final Action toolBar = ResourceBundleHelper.localizeAction("Console.ClearAction", new AbstractAction(){

        @Override
        public void actionPerformed(ActionEvent param1) {
            ConsolePanel.this.closeConsole();
        }
    });
    private final JCheckBoxMenuItem clearAction = new JCheckBoxMenuItem(){

        @Override
        public synchronized void setState(boolean param1) {
            super.setState(param1);
            ConsolePanel.setPaused(ConsolePanel.this, param1);
        }
    };
    public final JScrollPane copyAction = new JScrollPane(this.output);
    public final JLabel autoScrollItem = new JLabel();

    public ConsolePanel(DescriptionTableModel param1) {
        super(new GridBagLayout());
        this.textArea = param1;
        param1.addPropertyChangeListener(new PropertyChangeListener(){

            @Override
            public void propertyChange(PropertyChangeEvent param1) {
                ConsolePanel.this.showPopupMenu();
            }
        });
        this.output.setName("Out");
        this.clearAction.setName("ScrollLock");
        this.clearConsole();
    }

    private final void clearConsole() {
        this.logBuffer = new Thread(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            public void run() {
                while (true) {
                    if (ConsolePanel.this.commandField.size() > 0) {
                        while (Toolkit.getDefaultToolkit().getSystemEventQueue().peekEvent() != null && ConsolePanel.this.commandField.size() < 50) {
                            Thread.yield();
                        }
                        Vector v1 = ConsolePanel.this.commandField;
                        synchronized (v1) {
                            StringBuilder v2 = new StringBuilder();
                            for (String v4 : ConsolePanel.this.commandField) {
                                v2.append(v4);
                            }
                            ConsolePanel.this.commandField.clear();
                            final String v3 = v2.toString();
                            v2 = null;
                            SwingUtilities.invokeLater(new Runnable(){

                                public void run() {
                                    ConsolePanel.this.output.append(v3);
                                    if (!ConsolePanel.this.input) {
                                        ConsolePanel.this.output.setCaretPosition(ConsolePanel.this.output.getDocument().getLength());
                                    }
                                }
                            });
                        }
                    }
                    try {
                        Thread.sleep(500L);
                        continue;
                    }
                    catch (Exception exception) {
                        continue;
                    }
                }
            }
        });
        this.logBuffer.setDaemon(true);
        this.logBuffer.start();
    }

    public void appendPrompt() {
        int v1 = UiMetrics.getCharWidth(this);
        this.autoScrollItem.setOpaque(false);
        this.setOpaque(false);
        this.output.setEditable(false);
        this.output.setLineWrap(true);
        this.output.setWrapStyleWord(true);
        this.copyAction.setVerticalScrollBarPolicy(22);
        this.copyAction.setHorizontalScrollBarPolicy(30);
        this.add((Component)this.autoScrollItem, new GridBagConstraintsBuilder(0, 0).fillBoth().insetHorizontal(v1));
        this.add((Component)this.copyAction, new GridBagConstraintsBuilder(1, 0).fillHorizontal().expandBoth());
        this.showPopupMenu();
        JPopupMenu v2 = new JPopupMenu();
        v2.add(new JMenuItem(this.tableModel));
        v2.add(new JMenuItem(this.scrollPane));
        v2.addSeparator();
        v2.add(new JMenuItem(this.toolBar));
        v2.addSeparator();
        v2.add(this.clearAction);
        this.output.addMouseListener(new PopupMenuMouseListener(v2){

            @Override
            public void showPopup(JPopupMenu param1, Component param2, int param3, int param4) {
                ConsolePanel.this.tableModel.setEnabled(true);
                super.showPopup(param1, param2, param3, param4);
            }
        });
        this.clearAction.addItemListener(new ItemListener(){

            @Override
            public void itemStateChanged(ItemEvent param1) {
                ConsolePanel consolePanel = ConsolePanel.this;
                ConsolePanel.setPaused(consolePanel, consolePanel.clearAction.getState());
            }
        });
        ResourceBundleHelper.localizeComponent("Console", this);
        ResourceBundleHelper.localizeComponent("Console", v2);
    }

    public OutputStream getOutputStream() {
        return this.filterField;
    }

    public void closeConsole() {
        this.output.setText(null);
        JTextArea jTextArea = this.output;
        jTextArea.setCaretPosition(jTextArea.getDocument().getLength());
        this.textArea.clearDescriptions();
    }

    public void setLogging(boolean param1) {
        this.autoScrollItem.setVisible(param1);
    }

    private final void showPopupMenu() {
        this.autoScrollItem.setText(this.textArea.getSummary());
    }

    public static /* synthetic */ boolean setPaused(ConsolePanel param0, boolean param1) {
        param0.input = param1;
        return param1;
    }
}
