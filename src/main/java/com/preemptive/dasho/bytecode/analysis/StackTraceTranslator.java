package com.preemptive.dasho.bytecode.analysis;

import com.preemptive.dasho.bytecode.model.FieldReference;
import com.preemptive.dasho.support.io.LookaheadBufferedReader;
import com.preemptive.dasho.bytecode.model.MethodNameMapping;
import com.preemptive.dasho.project.rules.RuleCatalog;
import com.preemptive.dasho.engine.strings.StringDecryptor;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class StackTraceTranslator {
    private static final String FRAME_PATTERN = ".*?(?:\\bat|:)\\s+(?:.*/)?%c\\.%m\\s*\\(.+?(?::(?:0|[1-9][0-9]*))?\\)\\s*";
    private static final String CAUSED_BY_PATTERN = ".*?(?i:Caused by:\\s+|Suppressed:\\s+)?%c(?::\\s+%c(?::\\s+%c(?::\\s+%c(?::\\s+%c)?)?)?)?(?::\\s.*)?";
    private static final String STACK_TRACE_PATTERN = "(?:(?:" + FRAME_PATTERN + ")|(?:" + CAUSED_BY_PATTERN + "))(?:\r\n|\r|\n|)";
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("[^%]*(%.)");
    private static final String LINE_SEPARATOR = System.getProperty("line.separator");
    private final RuleCatalog translationContext;
    private Pattern cachedPattern;
    private List<FrameKind> frames;

    public StackTraceTranslator(RuleCatalog param1) {
        if (param1 == null) {
            throw new IllegalArgumentException("map file cannot be null");
        }
        this.translationContext = param1;
        this.showDialog();
    }

    public StackTraceTranslator(String param1) throws IOException {
        this(RuleCatalog.loadFromFile(param1));
    }

    public String translateLine(String param1) throws IOException {
        ByteArrayInputStream v2 = new ByteArrayInputStream(param1.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream v3 = new ByteArrayOutputStream();
        PrintStream v4 = new PrintStream((OutputStream)v3, false, StandardCharsets.UTF_8.name());
        StackTraceTranslator v5 = new StackTraceTranslator(this.translationContext);
        v5.translateStream(v2, v4);
        v4.flush();
        return v3.toString(StandardCharsets.UTF_8.name());
    }

    public String translateCause(String param1, String param2) {
        MethodNameMapping v3 = this.translationContext.findByName(param1);
        if (v3 == null) {
            return "Could not locate class" + LINE_SEPARATOR;
        }
        String v4 = this.translateHeader(v3, param2);
        if (v4 != null) {
            return v3.getName() + "." + v4 + LINE_SEPARATOR;
        }
        return v3.getName() + LINE_SEPARATOR + "Could not resolve method name" + LINE_SEPARATOR;
    }

    public void translateStream(InputStream param1, PrintStream param2) throws IOException {
        boolean v3 = false;
        InputStreamReader v4 = new InputStreamReader(param1, StandardCharsets.UTF_8);
        LookaheadBufferedReader v6 = new LookaheadBufferedReader(v4);
        String v8;
        while ((v8 = v6.readLine()) != null) {
            String v9 = this.translateFrame(v8);
            if (v9 == null) {
                param2.append(v8);
                continue;
            }
            v3 = true;
            param2.append(v9);
        }
        if (v6 != null) {
            v6.close();
        }
        if (v4 != null) {
            v4.close();
        }
        if (!v3) {
            int v0 = StringDecryptor.concat();
            String v1 = v0 * 3 % v0 == 0 ? "W247%qu?8e1q(>$xc#b{=!19)oke8'*\"3 /{`z2l6(1#6rii0n79|)+ym" : StringDecryptor.concat("Oeb7%\u001c,niHwp", 25);
            System.err.println("Warning: no lines translated, possible incorrect map file");
        }
    }

   private final String translateFrame(String param1) {
      var v2 = this.cachedPattern.matcher(param1);
      if (!v2.matches()) {
         return null;
      } else {
         var v3 = new String[this.frames.size()];
         int v4 = 0;
         String v5 = null;
         MethodNameMapping v6 = null;

         for (int v7 = 1; v7 < this.frames.size(); v7++) {
            var v8 = v2.group(v7);
            if (v8 != null && !v8.isEmpty()) {
               var v9 = this.frames.get(v7);
               if (v9 == StackTraceTranslator.FrameKind.METHOD) {
                  v4 = v7;
                  v5 = v8;
               } else if (v9 == StackTraceTranslator.FrameKind.CLASS) {
                  var v10 = this.translationContext.findByName(v8);
                  if (v10 != null) {
                     if (v6 == null) {
                        v6 = v10;
                     }

                     v3[v7] = v10.toString();
                  }
               }
            }
         }

         if (v6 == null) {
            return null;
         } else {
            String var11 = this.translateHeader(v6, v5);
            if (var11 != null) {
               v3[v4] = var11;
            }

            return this.replacePlaceholders(param1, v2, v3);
         }
      }
   }

   private final String replacePlaceholders(String param1, Matcher param2, String[] param3) {
      var v4 = new StringBuilder();
      int v5 = 0;

      for (int v6 = 1; v6 < param3.length; v6++) {
         if (param3[v6] != null) {
            v4.append(param1.substring(v5, param2.start(v6)));
            v4.append(param3[v6]);
            v5 = param2.end(v6);
         }
      }

      v4.append(param1.substring(v5));
      return v4.toString();
   }

    private final String translateHeader(MethodNameMapping param1, String param2) {
        if (param2 == null || param2.isEmpty()) {
            return null;
        }
        List<FieldReference> v3 = param1.getMethodsNamed(param2);
        if (v3.isEmpty()) {
            return null;
        }
        if (v3.size() == 1) {
            return v3.get(0).toString();
        }
        StringBuilder v4 = new StringBuilder();
        v4.append("[");
        Iterator<FieldReference> v5 = new TreeSet<FieldReference>(v3).iterator();
        FieldReference v6 = v5.next();
        v4.append(v6.toString());
        while (v5.hasNext()) {
            v6 = v5.next();
            v4.append(", ");
            v4.append(v6.toString());
        }
        v4.append("]");
        return v4.toString();
    }

   private final void showDialog() {
      this.frames = new ArrayList<>();
      this.frames.add(null);
      int v1 = 0;
      var v2 = new StringBuilder();

      for (Matcher v3 = PLACEHOLDER_PATTERN.matcher(STACK_TRACE_PATTERN); v3.find(v1); v1 = v3.end()) {
         v2.append(STACK_TRACE_PATTERN.substring(v1, v3.start(1)));
         var v4 = v3.group(1);
         switch (v4) {
            case "%c":
               this.frames.add(StackTraceTranslator.FrameKind.CLASS);
               v2.append("((?:(?:\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*)\\.)*?(?:\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*))");
               break;
            case "%m":
               this.frames.add(StackTraceTranslator.FrameKind.METHOD);
               v2.append("((?:\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*)|<init>|<clinit>)");
               break;
            default:
               v2.append(v4.substring(1));
         }
      }

      v2.append(STACK_TRACE_PATTERN.substring(v1));
      this.cachedPattern = Pattern.compile(v2.toString());
   }

    private static enum FrameKind {
        CLASS,
        METHOD;

    }
}
