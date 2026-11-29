package com.preemptive.dasho.support.text;

public abstract class TextEscaper {
    public final boolean initialized;

    public TextEscaper(boolean param1) {
        this.initialized = param1;
    }

   public static String escapeString(String param0) {
      int v1 = param0.length();
      if (param0 != null && v1 != 0) {
         int v2;
         for (v2 = 0; v2 < v1; v2++) {
            int v3 = param0.charAt(v2);
            if (v3 == '"') {
               break;
            }
         }

         if (v2 == v1) {
            return param0;
         } else {
            boolean var8 = true;
            boolean v4 = false;
            var v5 = new StringBuffer();
            v5.append(param0, 0, v2);
            v2++;

            for (; v2 < v1; v2++) {
               int v6 = param0.charAt(v2);
               if (var8) {
                  if (v4) {
                     v5.append(v6);
                     v4 = false;
                  } else if (v6 == '"') {
                     var8 = false;
                  } else if (v6 == '\\') {
                     v4 = true;
                  } else {
                     v5.append(v6);
                  }
               } else if (v6 == '"') {
                  var8 = true;
               } else {
                  v5.append(v6);
               }
            }

            return v5.toString();
         }
      } else {
         return param0;
      }
   }

    public void appendEscaped(String param1) {
        if (param1 == null) {
            return;
        }
        StringBuffer v2 = new StringBuffer();
        EscapeMode v4 = EscapeMode.VALUE;
        boolean v5 = false;
        boolean v6 = false;
        boolean v7 = false;
        int v8 = -1;
        int v9 = -1;
        int v10 = -1;
        int v11 = param1.length();
        for (int v12 = 0; v12 < v11; ++v12) {
            char v13 = param1.charAt(v12);
            if (v6) {
                v2.append(v13);
                v6 = false;
                continue;
            }
            if (v13 == '\\') {
                v6 = true;
                v2.append(v13);
                continue;
            }
            if (v13 == '"') {
                v5 = !v5;
                v2.append(v13);
                continue;
            }
            if (v5) {
                v2.append(v13);
                continue;
            }
            switch (v13) {
                case ',':
                    this.appendDocumentStart(v2);
                    v2.setLength(0);
                    v4 = EscapeMode.VALUE;
                    v7 = false;
                    v8 = -1;
                    v9 = -1;
                    v10 = -1;
                    continue;
                case ';':
                    v4 = EscapeMode.PARAM_NAME;
                    v7 = false;
                    v8 = v2.length();
                    v9 = -1;
                    v10 = -1;
                    v2.append(v13);
                    continue;
                case '=':
                    if (v4 == EscapeMode.PARAM_NAME) {
                        v4 = EscapeMode.PARAM_VALUE;
                        v7 = v2.length() == v8 + 2 && v2.charAt(v8 + 1) == 'q';
                        v9 = v8 + 1;
                        v10 = v2.length() + 1;
                    }
                    v2.append(v13);
                    continue;
                case ' ':
                case '\t':
                    if (v4 == EscapeMode.VALUE && v2.length() == 0) {
                        continue;
                    }
                    v2.append(v13);
                    continue;
                default:
                    v2.append(v13);
            }
        }
        if (v7 && v9 >= 0 && v10 >= 0) {
            this.appendWeights(v2, v8, v9, v10);
        }
        this.appendDocumentStart(v2);
        this.appendDocumentEnd(v2);
    }

    public void appendDocumentStart(StringBuffer param1) {
    }

    public void appendDocumentEnd(StringBuffer param1) {
    }

    public void appendWeights(StringBuffer param1, int param2, int param3, int param4) {
    }

    private static enum EscapeMode {
        VALUE,
        PARAM_NAME,
        PARAM_VALUE;

    }
}
