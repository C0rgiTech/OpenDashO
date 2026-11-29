package com.preemptive.dasho;

import com.preemptive.dasho.BlankListCellRenderer;
import com.preemptive.dasho.FileIconRegistry;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.HtmlTextConverter;
import com.preemptive.dasho.LibraryPathElement;
import com.preemptive.dasho.StringUtils;
import java.awt.Color;
import java.awt.Component;
import java.io.File;
import javax.swing.JList;

public abstract class PathListCellRenderer
extends BlankListCellRenderer {
    private static final String ERROR_PREFIX = HtmlTextConverter.colorizeText("\u2718", Color.RED) + "&nbsp;&nbsp;";
    private static final String HTML_OPEN = "<html>";
    private static final String HTML_CLOSE = "</html>";
    private static final String SLASH_ENTITY = "&#x2F;";

    public abstract String getDisplayValue(Object var1);

    public abstract String getTooltipValue(Object var1);

    public abstract PathStatus resolveProperty(String var1);

    public abstract boolean isEditable();

    public abstract File getBaseDirectory();

    @Override
    public Component getListCellRendererComponent(JList<?> param1, Object param2, int param3, boolean param4, boolean param5) {
        return this.renderEntry(param1, param2, param3, param4, param5, false);
    }

    public Component renderEntry(JList<?> param1, Object param2, int param3, boolean param4, boolean param5, boolean param6) {
        super.getListCellRendererComponent(param1, param2, param3, param4, param5);
        var v7 = param1.getModel().getElementAt(param3);
        var v8 = param6 ? ((LibraryPathElement)((Object)v7)).getLocation() : v7;
        String v9 = this.getDisplayValue(v8);
        String v10 = this.getTooltipValue(v8);
        PathStatus v11 = this.resolveProperty(v10);
        boolean v12 = v11.isError();
        StringBuilder v13 = new StringBuilder("<html>");
        if (v12) {
            v13.append(v11.getMessage());
        }
        String v14 = v11.getPath();
        boolean v15 = false;
        File v16 = null;
        if (v14 != null && !v12) {
            String[] v18;
            File v17 = this.getBaseDirectory();
            if (this.isEditable()) {
                v18 = v14.split(File.pathSeparator);
                v15 = v18.length > 1;
            } else {
                v18 = new String[]{v14};
            }
            for (String v21 : v18) {
                if (StringUtils.isBlank(v21)) continue;
                v16 = FileUtils.getFileOrNull(v17, v21);
                if (v16 != null) {
                    v16 = v16.getAbsoluteFile();
                }
                if (v16 == null) continue;
                if (!v16.exists()) {
                    v12 = true;
                    v13.append(this.formatStatus(v16, "cannot be located"));
                    continue;
                }
                if (!v16.canRead()) {
                    v12 = true;
                    v13.append(this.formatStatus(v16, "cannot be read"));
                    continue;
                }
                v13.append(this.formatStatus(v16, v15 ? "found" : null));
            }
        }
        if (v9 != null) {
            v9 = v9.replace("/", "&#x2F;");
        }
        if (v12) {
            v9 = ERROR_PREFIX + v9;
        }
        this.setText("<html>" + v9 + "</html>");
        this.setToolTipText(v13.toString().replaceAll("/", "&#x2F;") + "</html>");
        this.setIcon(FileIconRegistry.forFile(v16));
        return this;
    }

    private final String formatStatus(File param1, String param2) {
        String v3 = " " + param1.getPath();
        if (param2 != null) {
            v3 = v3 + "(" + param2 + ")";
        }
        return v3;
    }

    protected static class PathStatus {
        private final String message;
        private final String path;

        private PathStatus(String param1, String param2) {
            this.message = param2;
            this.path = param1;
        }

        public boolean isError() {
            return this.message != null;
        }

        public String getMessage() {
            return this.message;
        }

        public String getPath() {
            return this.path;
        }

        public static PathStatus withPath(String param0) {
            return new PathStatus(param0, null);
        }

        public static PathStatus withMessage(String param0) {
            return new PathStatus(null, param0);
        }
    }
}

