package com.preemptive.dasho;

import com.preemptive.dasho.HtmlTextConverter;
import com.preemptive.dasho.IconTreeNode;
import com.preemptive.dasho.MarkupColors;
import com.preemptive.dasho.TreeCellRendererLabel;
import com.preemptive.dasho.UiMetrics;
import java.awt.Component;
import javax.swing.Icon;
import javax.swing.JTree;

public class HtmlTreeCellRenderer
extends TreeCellRendererLabel<IconTreeNode> {
    private static final String tableTag = "<font color=\"#" + HtmlTextConverter.toColorMarkup(MarkupColors.infoColor) + "\">";
    private final String fontTag;

    public HtmlTreeCellRenderer() {
        this.fontTag = "<font color=\"#" + HtmlTextConverter.toColorMarkup(this.textBackground) + "\">";
    }

    @Override
    public Component getTreeCellRendererComponent(JTree param1, Object param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
        this.setIconTextGap(UiMetrics.getLineHeightOf(param1));
        this.setEnabled(param1.isEnabled());
        super.getTreeCellRendererComponent(param1, param2, param3, param4, param5, param6, param7);
        return this;
    }

    public String getNodeText(JTree param1, IconTreeNode param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
        StringBuilder v8 = new StringBuilder();
        String v9 = param2.getAnnotationLabel();
        if (v9 == null) {
            param2.appendLabel(v8);
        } else {
            v8.append("<html>");
            param2.appendLabel(v8);
            v8.append("&nbsp;&nbsp;\u2794&nbsp;&nbsp;");
            if (param1.isEnabled()) {
                v8.append(param3 ? this.fontTag : tableTag).append(v9).append("</font>");
            } else {
                v8.append(v9);
            }
        }
        return v8.toString();
    }

    public Icon getNodeIcon(JTree param1, IconTreeNode param2, boolean param3, boolean param4, boolean param5, int param6, boolean param7) {
        return param2.getIcon();
    }
}

