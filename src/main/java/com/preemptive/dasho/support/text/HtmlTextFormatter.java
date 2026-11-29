package com.preemptive.dasho.support.text;

import com.preemptive.exception.DashOError;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.regex.Pattern;

public class HtmlTextFormatter {
    private static final Pattern INDENT_PATTERN = Pattern.compile("( +)(.*)");

   public static String toHtml(String param0) {
      if (param0 == null) {
         return null;
      } else if (param0.startsWith("<html>")) {
         return param0;
      } else {
         var v1 = new StringBuilder();
         v1.append("<html>");
         boolean v2 = false;
         var v3 = new StringReader(param0);

         try {
            var v4 = new BufferedReader(v3);
            Throwable v5 = null;

            while (true) {
               boolean var14 = false /* VF: Semaphore variable */;

               try {
                  var14 = true;
                  String v6;
                  if ((v6 = v4.readLine()) == null) {
                     var14 = false;
                     break;
                  }

                  if (v2) {
                     v1.append("<br>");
                  }

                  v2 = true;
                  var v7 = INDENT_PATTERN.matcher(v6);
                  if (v7.matches()) {
                     v1.append(v7.group(1).replace(" ", "&nbsp;"));
                     v1.append(formatLines(v7.group(2)));
                  } else {
                     v1.append(formatLines(v6));
                  }
               } catch (Throwable var16) {
                  v5 = var16;
                  throw var16;
               } finally {
                  if (var14) {
                     if (v4 != null) {
                        if (v5 != null) {
                           try {
                              v4.close();
                           } catch (Throwable var15) {
                              v5.addSuppressed(var15);
                           }
                        } else {
                           v4.close();
                        }
                     }
                  }
               }
            }

            if (v4 != null) {
               v4.close();
            }
         } catch (IOException var18) {
            throw new DashOError("Unable to format multiple line tool tip", var18);
         }

         v1.append("</html>");
         return v1.toString();
      }
   }

    private static String formatLines(String param0) {
        return param0.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
