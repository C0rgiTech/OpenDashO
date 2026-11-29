package com.preemptive.dasho.gui.panels;

import com.preemptive.dasho.gui.controls.DescriptionTableModel;
import com.preemptive.dasho.gui.controls.GridBagConstraintsBuilder;
import com.preemptive.dasho.support.text.HtmlTextFormatter;
import com.preemptive.dasho.gui.controls.IconLoader;
import com.preemptive.dasho.support.logging.SeverityMessage;
import com.preemptive.dasho.gui.controls.UiMetrics;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

public final class MessagePanel
extends JPanel {
    private static final Icon ERROR_ICON = IconLoader.loadIcon("ErrorMessage.png");
    private static final Icon WARNING_ICON = IconLoader.loadIcon("WarningMessage.png");
    private static final Icon INFO_ICON = IconLoader.loadIcon("InfoMessage.png");
    private int iconTextGap = 0;
    private final DescriptionTableModel model;
    private final TableCellRenderer messageRenderer = new DefaultTableCellRenderer(){

        @Override
        public void setValue(Object param1) {
            if (param1 instanceof SeverityMessage) {
                SeverityMessage v2 = (SeverityMessage)param1;
                String v3 = v2.getMessage();
                this.setText(v3);
                this.setToolTipText(HtmlTextFormatter.toHtml(v3));
                this.setIconTextGap(MessagePanel.this.iconTextGap);
                switch (v2.getSeverity()) {
                    case 0: {
                        this.setIcon(ERROR_ICON);
                        break;
                    }
                    case 1: {
                        this.setIcon(WARNING_ICON);
                        break;
                    }
                    case 2: {
                        this.setIcon(INFO_ICON);
                        break;
                    }
                    default: {
                        throw new IllegalStateException(v2.getClass().getName());
                    }
                }
            } else {
                this.setIcon(null);
                super.setValue(param1);
            }
        }
    };
    private final JTable table;
    private final JScrollPane scrollPane;
    private final JLabel messageLabel = new JLabel();

    public MessagePanel(DescriptionTableModel param1) {
        super(new GridBagLayout());
        this.model = param1;
        param1.addPropertyChangeListener(new PropertyChangeListener(){

            @Override
            public void propertyChange(PropertyChangeEvent param1) {
                MessagePanel.this.updateMessage();
            }
        });
        this.table = new JTable(this.model){
            {
                this.setDefaultRenderer(SeverityMessage.class, MessagePanel.this.messageRenderer);
            }

            @Override
            public boolean getScrollableTracksViewportHeight() {
                return this.getPreferredSize().height < this.getParent().getHeight();
            }
        };
        this.scrollPane = new JScrollPane(this.table);
    }

    public void initialize() {
        int v1 = UiMetrics.getLineHeightOf(this);
        this.iconTextGap = UiMetrics.getCharWidth(this);
        this.table.setRowHeight(Math.max(ERROR_ICON.getIconHeight(), this.table.getRowHeight()) + this.iconTextGap);
        this.messageLabel.setOpaque(false);
        this.setOpaque(false);
        this.scrollPane.setOpaque(true);
        this.table.setPreferredScrollableViewportSize(new Dimension(24 * v1, 8 * v1));
        this.scrollPane.setVerticalScrollBarPolicy(22);
        this.scrollPane.setHorizontalScrollBarPolicy(30);
        this.add((Component)this.messageLabel, new GridBagConstraintsBuilder(0, 0).fillBoth().insetHorizontal(this.iconTextGap));
        this.add((Component)this.scrollPane, new GridBagConstraintsBuilder(1, 0).fillHorizontal().expandBoth());
        this.updateMessage();
    }

    private final void updateMessage() {
        this.messageLabel.setText(this.model.getSummary());
    }
}
