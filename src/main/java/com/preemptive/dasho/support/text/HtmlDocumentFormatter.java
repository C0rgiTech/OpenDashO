package com.preemptive.dasho.support.text;

import com.preemptive.dasho.project.model.ClassModel;
import com.preemptive.dasho.support.collections.IndexComparator;
import com.preemptive.dasho.project.model.JavaTypeProperty;
import com.preemptive.dasho.support.collections.NamedEntryComparator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HtmlDocumentFormatter {
    public String formatClass(ClassModel param1) {
        if (param1 == null) {
            return "";
        }
        List<JavaTypeProperty<?>> v2 = param1.getAnnotations();
        if (param1.isInterface()) {
            JavaTypeProperty<?> v4;
            StringBuilder v3 = new StringBuilder(this.formatMemberRow(param1, false));
            if (v2.size() > 0 && (v4 = v2.get(0)) != null) {
                v3.append(": ");
                v3.append(this.formatEntry(v4, true, false));
            }
            return v3.toString().trim();
        }
        String v3 = this.formatMemberRow(param1, true);
        if (v2.size() > 0) {
            Collections.sort(v2, new NamedEntryComparator());
            StringBuilder v4 = new StringBuilder(v3).append(": ");
            if (v2.size() == 1) {
                JavaTypeProperty<?> v5 = v2.get(0);
                v4.append(this.formatEntry(v5, false, false));
            } else {
                v4.append("(multiple methods)");
            }
            return v4.toString().trim();
        }
        return v3;
    }

    public String formatMember(ClassModel param1) {
        return this.formatMemberDetailed(param1, true);
    }

    private final String formatMemberDetailed(ClassModel param1, boolean param2) {
        if (param1 == null) {
            return "";
        }
        String v3 = param2 ? "<html>" : "";
        String v4 = param2 ? "</html>" : "";
        List<JavaTypeProperty<?>> v5 = param1.getAnnotations();
        if (param1.isInterface()) {
            StringBuilder v6 = new StringBuilder(v3).append(this.formatMemberRow(param1, false));
            if (v5.size() > 0) {
                v6.append(": ");
                JavaTypeProperty<?> v7 = v5.get(0);
                v6.append(this.formatEntry(v7, true, true));
            }
            v6.append(v4);
            return v6.toString().trim();
        }
        StringBuilder v6 = new StringBuilder(v3).append(this.formatMemberRow(param1, false));
        if (v5.size() > 0) {
            if (v5.size() == 1) {
                JavaTypeProperty<?> v7 = v5.get(0);
                v6.append(": ").append(this.formatEntry(v7, false, true));
            } else {
                Collections.sort(v5, new NamedEntryComparator());
                for (JavaTypeProperty<?> v8 : v5) {
                    v6.append("<br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;");
                    v6.append(this.formatEntry(v8, false, true));
                }
            }
        }
        v6.append(v4);
        return v6.toString().trim();
    }

    public String formatList(List<? extends ClassModel> param1) {
        if (param1 == null || param1.size() == 0) {
            return "";
        }
        Collections.sort(param1, new IndexComparator());
        StringBuilder v2 = new StringBuilder("<html>");
        boolean v3 = true;
        for (ClassModel classModel : param1) {
            if (!v3) {
                v2.append("<br>");
            } else {
                v3 = false;
            }
            v2.append(this.formatMemberDetailed(classModel, false));
        }
        v2.append("</html>");
        return v2.toString();
    }

    public final String formatBulletList(List<String> param1) {
        if (param1 == null || param1.size() <= 1) {
            return null;
        }
        ArrayList<String> v2 = null;
        for (String v4 : param1) {
            int v5 = v4.lastIndexOf(46);
            if (v5 > 0) {
                String[] stringArray = v4.substring(0, v5).split("\\.");
                if (v2 == null) {
                    v2 = new ArrayList<String>();
                    for (String v10 : stringArray) {
                        v2.add(v10);
                    }
                    continue;
                }
                ArrayList<String> v7 = new ArrayList<String>();
                int v8 = Math.min(v2.size(), stringArray.length);
                for (int v9 = 0; v9 < v8 && ((String)v2.get(v9)).equals(stringArray[v9]); ++v9) {
                    v7.add(stringArray[v9]);
                }
                v2 = v7;
                continue;
            }
            return null;
        }
        if (v2 == null || v2.size() == 0) {
            return null;
        }
        StringBuilder v3 = new StringBuilder();
        boolean v4 = true;
        for (String string : v2) {
            if (!v4) {
                v3.append('.');
            } else {
                v4 = false;
            }
            v3.append(string);
        }
        return v3.toString();
    }

    public String escapeHtml(String param1) {
        return this.indentBlock(param1, 2);
    }

    public String wrapHtml(String param1) {
        return this.indentBlock(param1, 1);
    }

    private final String indentBlock(String param1, int param2) {
        StringBuilder v3 = new StringBuilder();
        if (param1 != null) {
            int v7;
            String[] v4 = param1.split("\\.");
            int v5 = v4.length;
            if (v5 < param2) {
                return param1.trim();
            }
            int v6 = Math.max(0, v5 - param2);
            for (v7 = 0; v7 < v6; ++v7) {
                v3.append(v4[v7].charAt(0)).append('.');
            }
            for (v7 = v6; v7 < v5 - 1; ++v7) {
                v3.append(v4[v7]).append('.');
            }
            v3.append(v4[v5 - 1]);
        }
        return v3.toString().trim();
    }

    public String formatParagraph(String param1) {
        StringBuilder v2 = new StringBuilder();
        if (param1 != null) {
            String[] v3 = param1.split(",");
            boolean v4 = true;
            for (String v7 : v3) {
                if (!v4) {
                    v2.append(", ");
                } else {
                    v4 = false;
                }
                v2.append(this.formatSignature(v7));
            }
        }
        return v2.toString().trim();
    }

    public String formatSignature(String param1) {
        StringBuilder v2 = new StringBuilder();
        if (param1 != null) {
            int v3 = param1.lastIndexOf(46);
            if (v3 != -1) {
                v2.append(param1.substring(v3 + 1));
            } else {
                return param1.trim();
            }
        }
        return v2.toString().trim();
    }

    private final String formatCode(String param1) {
        if (param1 == null) {
            return null;
        }
        return param1.replaceAll("\\<", "&lt;").replaceAll("\\>", "&gt;");
    }

    private final String formatEntry(JavaTypeProperty param1, boolean param2, boolean param3) {
        if (param1 == null) {
            return "";
        }
        String v4 = param1.getModifierText();
        String v5 = param1.getName();
        String v6 = param1.getSignature();
        StringBuilder v7 = new StringBuilder(StringUtils.reverse(v4) == null ? "" : v4 + " ");
        if (param2) {
            v7.append('/').append(v5).append('/');
            if (v6 != null) {
                v7.append('(');
                if (!v6.isEmpty()) {
                    v7.append('/').append(v6).append('/');
                }
                v7.append(')');
            }
        } else if (param3) {
            v7.append(this.formatCode(v5)).append('(').append(v6).append(')');
        } else {
            v7.append(v5).append('(').append(param1.isEnabled() ? v6 : this.formatParagraph(v6)).append(')');
        }
        return v7.toString();
    }

    private final String formatMemberRow(ClassModel param1, boolean param2) {
        if (param1 == null) {
            return "";
        }
        String v3 = param1.getModifierText();
        StringBuilder v4 = new StringBuilder(StringUtils.reverse(v3) == null ? "" : v3 + " ");
        String v5 = param1.getName();
        if (param1.isInterface()) {
            v4.append('/').append(v5).append('/');
        } else if (param1.hasPattern()) {
            v4.append(v5);
        } else if (param2) {
            v4.append(this.escapeHtml(v5));
        } else {
            v4.append(v5);
        }
        return v4.toString();
    }
}
