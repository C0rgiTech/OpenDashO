package com.preemptive.dasho;

import com.preemptive.dasho.AbstractModelTreeNode;
import com.preemptive.dasho.AbstractRuleEditor;
import com.preemptive.dasho.HtmlTextConverter;
import com.preemptive.dasho.MarkupColors;
import com.preemptive.dasho.RegexFilterItem;
import com.preemptive.dasho.RuleSpecification;
import com.preemptive.dasho.TreeCellRendererLabel;
import com.preemptive.dasho.UiMetrics;
import java.awt.Color;
import java.awt.Component;
import javax.swing.Icon;
import javax.swing.JTree;

public class RuleTreeCellRenderer
extends TreeCellRendererLabel<AbstractModelTreeNode> {
    public static final Color ERROR_COLOR = Color.RED;
    private static String errorLabel;
    private static String warningLabel;
    private static String infoLabel;
    private static String successLabel;
    private final boolean showStatus;

    public RuleTreeCellRenderer(boolean param1) {
        this.showStatus = param1;
    }

    public static String getErrorText(boolean param0) {
        if (param0) {
            if (errorLabel == null) {
                errorLabel = HtmlTextConverter.colorizeText("\u2731", MarkupColors.infoColor);
            }
            return errorLabel;
        }
        return "\u2731";
    }

    public static String getWarningText(boolean param0) {
        if (param0) {
            if (warningLabel == null) {
                warningLabel = HtmlTextConverter.colorizeText("\u2714", MarkupColors.successColor);
            }
            return warningLabel;
        }
        return "\u2714";
    }

    public static String getInfoText(boolean param0) {
        if (param0) {
            if (successLabel == null) {
                successLabel = HtmlTextConverter.colorizeText("\u2718", ERROR_COLOR);
            }
            return successLabel;
        }
        return "\u2718";
    }

    public static String getSuccessText(boolean param0) {
        if (param0) {
            if (infoLabel == null) {
                infoLabel = HtmlTextConverter.colorizeText("\u271a", MarkupColors.successColor);
            }
            return infoLabel;
        }
        return "\u271a";
    }

    @Override
    public Component getTreeCellRendererComponent(JTree param1, Object param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
        this.setIconTextGap(UiMetrics.getCharWidth(param1));
        this.setEnabled(param1.isEnabled());
        super.getTreeCellRendererComponent(param1, param2, param3, param4, param5, param6, param7);
        return this;
    }

    public String getNodeText(JTree param1, AbstractModelTreeNode param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
        RegexFilterItem v10;
        StringBuilder v8 = new StringBuilder("<html>");
        boolean v9 = param1.isEnabled();
        v8.append("<body bgcolor=\"").append(HtmlTextConverter.toColorMarkup(this.getBackground())).append("\" text=\"").append(HtmlTextConverter.toColorMarkup(v9 ? this.getForeground() : selectionBackground)).append("\">");
        RegexFilterItem regexFilterItem = v10 = param2 instanceof RegexFilterItem ? (RegexFilterItem)param2 : null;
        if (v10 != null && v10.isSelected()) {
            v8.append(RuleTreeCellRenderer.getInfoText(v9)).append("&nbsp;&nbsp;");
        }
        if (v10 != null) {
            v8.append(v10.getItemText());
        }
        if (v10 != null) {
            if (v10.isEnabled()) {
                v8.append("&nbsp;&nbsp;").append(RuleTreeCellRenderer.getErrorText(v9));
            }
            if (param2 instanceof RuleSpecification) {
                RuleSpecification v11 = (RuleSpecification)param2;
                if (this.showStatus && v11.isMarked() || v11.isApplicable()) {
                    v8.append("&nbsp;&nbsp;").append(RuleTreeCellRenderer.getWarningText(v9));
                }
            }
            if (v10 instanceof AbstractRuleEditor && ((AbstractRuleEditor)v10).isValid()) {
                v8.append("&nbsp;&nbsp;").append(RuleTreeCellRenderer.getSuccessText(v9));
            }
        }
        return v8.toString();
    }

    public Icon getNodeIcon(JTree param1, AbstractModelTreeNode param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
        if (param2 instanceof RegexFilterItem) {
            return ((RegexFilterItem)param2).getIcon();
        }
        return null;
    }
}

