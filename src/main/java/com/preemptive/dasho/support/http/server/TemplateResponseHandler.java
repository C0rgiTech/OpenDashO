package com.preemptive.dasho.support.http.server;
import com.preemptive.dasho.support.json.JsonReader;
import com.preemptive.dasho.support.json.JsonToken;


import com.preemptive.dasho.support.logging.StringMessageListener;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.util.regex.Pattern;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class TemplateResponseHandler
extends ResourceServlet {
    private static final Pattern templatePattern = Pattern.compile("\\s*text/plain\\s*(;\\s*charset\\s*=\\s*utf-8\\s*)?;?\\s*", 2);
    public final StringMessageListener<String> activationResponse;

    public TemplateResponseHandler(StringMessageListener<String> param1) {
        this.activationResponse = param1;
    }

    @Override
    public void doPost(HttpServletRequest param1, HttpServletResponse param2) throws IOException {
        if (templatePattern.matcher(param1.getHeader("Content-Type")).matches() && param1.getServletPath().equals("/activate-response") && this.matchesTemplate(param1.getInputStream())) {
            this.renderWithStatus(param2, 200);
            return;
        }
        this.renderWithStatus(param2, 400);
    }

    /*
     * Exception decompiling
     */
   private final boolean matchesTemplate(InputStream param1) {
      try {
         var v2 = new InputStreamReader(param1);
         Object v3 = null;
         boolean var20 = false /* VF: Semaphore variable */;

         label233: {
            try {
               label216: {
                  label225: {
                     var20 = true;
                     boolean var28 = false /* VF: Semaphore variable */;

                     try (JsonReader v4 = new JsonReader(v2)) {
                        var28 = true;
                        v4.setLenient(true);
                        v4.beginObject();

                        while (v4.hasNext()) {
                           var v6 = v4.peek();
                           if (JsonToken.NAME.equals(v6)) {
                              var v7 = v4.nextName();
                              if (v7.equals("token")) {
                                 var v8 = v4.nextString();
                                 this.activationResponse.postAsync(v8);
                                 var28 = false;
                                 break label225;
                              }
                           } else {
                              v4.skipValue();
                           }
                        }

                        var28 = false;
                     }

                     var20 = false;
                     break label216;
                  }

                     var20 = false;
                  break label233;
               }
            } catch (Throwable var33) {
               v3 = var33;
               throw var33;
            } finally {
               if (var20) {
                  if (v2 != null) {
                     if (v3 != null) {
                        try {
                           v2.close();
                        } catch (Throwable var29) {
                           ((Throwable)v3).addSuppressed(var29);
                        }
                     } else {
                        v2.close();
                     }
                  }
               }
            }

            if (v2 != null) {
               v2.close();
            }

            return false;
         }

         if (v2 != null) {
            v2.close();
         }

         return true;
      } catch (IllegalStateException | IOException var35) {
         return false;
      }
   }

    private final void render(HttpServletResponse param1) {
        this.renderWithStatus(param1, 405);
    }

    private final void renderWithStatus(HttpServletResponse param1, int param2) {
        param1.setHeader("Server", "DashO");
        param1.setStatus(param2);
    }

    @Override
    public void doGet(HttpServletRequest param1, HttpServletResponse param2) {
        this.render(param2);
    }

    @Override
    public void doTrace(HttpServletRequest param1, HttpServletResponse param2) {
        this.render(param2);
    }

    @Override
    public void doOptions(HttpServletRequest param1, HttpServletResponse param2) {
        this.render(param2);
    }

    @Override
    public void doHead(HttpServletRequest param1, HttpServletResponse param2) {
        this.render(param2);
    }

    @Override
    public void doPut(HttpServletRequest param1, HttpServletResponse param2) {
        this.render(param2);
    }

    @Override
    public void doDelete(HttpServletRequest param1, HttpServletResponse param2) {
        this.render(param2);
    }
}
