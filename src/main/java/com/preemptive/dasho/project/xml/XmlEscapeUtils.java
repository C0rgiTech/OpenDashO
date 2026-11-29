package com.preemptive.dasho.project.xml;

import com.preemptive.dasho.support.logging.LogAdapter;
import com.preemptive.dasho.app.analytics.RuntimeContext;
import com.preemptive.dasho.app.SupportKitLoader;

public abstract class XmlEscapeUtils {
    private static final String ENTITY_LESS_THAN;
    private static final String ENTITY_GREATER_THAN;
    private static final String ENTITY_AMPERSAND;
    private static final String ENTITY_QUOTE;
    private static final String ENTITY_APOSTROPHE;
    private static final String ENTITY_SOLIDUS;
    private static final String ENTITY_TAB;
    private static final String ENTITY_NEWLINE;
    private static final String ENTITY_RETURN;
    private static final char[] HEX_DIGITS;
    public static final RuntimeContext stringEncoder;
    public static final LogAdapter logHandler;

    public final String toString() {
        StringBuffer v1 = new StringBuffer();
        this.writeSectionHeader(v1);
        return v1.toString();
    }

    public abstract void writeSectionHeader(StringBuffer var1);

    public final void appendElementStart(StringBuffer param1, String param2) {
        this.writeSectionBody(param1.append('<').append(param2));
        if (this.hasChildren()) {
            this.writeChildren(param1.append(">\n"));
            param1.append("</").append(param2).append(">\n");
        } else {
            param1.append("/>\n");
        }
    }

    public void writeSectionBody(StringBuffer param1) {
    }

    public boolean hasChildren() {
        return false;
    }

    public void writeChildren(StringBuffer param1) {
    }

    public static void appendElement(StringBuffer param0, String param1, String param2) {
        if (param2 == null || param2.length() <= 0) {
            return;
        }
        XmlEscapeUtils.appendStringAttribute(param0, param1, param2);
    }

    public static void appendIntAttribute(StringBuffer param0, String param1, int param2) {
        if (param2 <= 0) {
            return;
        }
        XmlEscapeUtils.appendIntegerAttribute(param0, param1, param2);
    }

    public static void appendLongAttribute(StringBuffer param0, String param1, long param2) {
        if (param2 > 0L) {
            XmlEscapeUtils.appendWideAttribute(param0, param1, param2);
        }
    }

    public static void appendStringAttribute(StringBuffer param0, String param1, String param2) {
        param0.append(' ').append(param1).append("=\"");
        XmlEscapeUtils.escape(param0, param2).append('\"');
    }

    public static void appendIntegerAttribute(StringBuffer param0, String param1, int param2) {
        param0.append(' ').append(param1).append("=\"").append(Integer.toString(param2)).append('\"');
    }

    public static void appendWideAttribute(StringBuffer param0, String param1, long param2) {
        param0.append(' ').append(param1).append("=\"").append(Long.toString(param2)).append('\"');
    }

    public static void appendBooleanAttribute(StringBuffer param0, String param1, boolean param2) {
        param0.append(' ').append(param1).append("=\"").append(param2 ? "true" : "false").append('\"');
    }

    public static String trimOrEmpty(String param0) {
        String string;
        if (param0 == null || param0.length() == 0) {
            string = param0;
            return string;
        }
        string = param0.trim();
        return string;
    }

    public static String truncate(String param0, int param1) {
        String string;
        block1: {
            if (param0 != null && param0.length() > param1) break block1;
            string = param0;
            return string;
        }
        string = param0.substring(0, param1);
        return string;
    }

   public static StringBuffer escape(StringBuffer param0, String param1) {
      int v2 = param1.length();

      for (int v3 = 0; v3 < v2; v3++) {
         int v4 = param1.charAt(v3);
         switch (v4) {
            case '"':
               param0.append("&quot;");
               break;
            case '&':
               param0.append("&amp;");
               break;
            case '<':
               param0.append("&lt;");
               break;
            case '>':
               param0.append("&gt;");
               break;
            default:
               if (v4 >= ' ' && v4 < 127) {
                  param0.append(v4);
               } else if (isValidXmlChar((char)v4)) {
                  param0.append("&#x").append(Integer.toHexString(v4).toUpperCase()).append(';');
               }
         }
      }

      return param0;
   }

   private static boolean isValidXmlChar(char param0) {
      return param0 == '\t'
         || param0 == '\n'
         || param0 == '\r'
         || param0 >= ' ' && param0 <= '\ud7ff'
         || param0 >= '\ue000' && param0 <= '\ufffd'
         || param0 >= 65536 && param0 <= 1114111;
   }

    public static String toHex(String param0) {
        byte[] v1 = stringEncoder.readResourceBytes(param0);
        StringBuffer v2 = new StringBuffer();
        for (int v3 = 0; v3 < v1.length; ++v3) {
            v2.append(HEX_DIGITS[v1[v3] >> 4 & 0xF]).append(HEX_DIGITS[v1[v3] & 0xF]);
        }
        return v2.toString();
    }

    public static long toMegabytes(long param0) {
        if (param0 <= 0L) return 0L;
        long l = param0 >> 20;
        return l;
    }

    static {
        HEX_DIGITS = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
        ENTITY_LESS_THAN = "</";
        ENTITY_GREATER_THAN = ">\n";
        ENTITY_AMPERSAND = "/>\n";
        ENTITY_QUOTE = "=\"";
        ENTITY_APOSTROPHE = "&amp;";
        ENTITY_SOLIDUS = "&lt;";
        ENTITY_TAB = "&gt;";
        ENTITY_NEWLINE = "&quot;";
        ENTITY_RETURN = "&#x";
        stringEncoder = SupportKitLoader.getSupportKit();
        logHandler = stringEncoder.getService();
    }
}
