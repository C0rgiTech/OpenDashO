package com.preemptive.dasho;

import com.preemptive.dasho.AbstractHandler;
import com.preemptive.dasho.ByteBufferOutputStream;
import com.preemptive.dasho.ByteBufferUtil;
import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.Dispatcher2;
import com.preemptive.dasho.EscapedStringTokenizer;
import com.preemptive.dasho.HttpStatus;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MediaTypePreferences;
import com.preemptive.dasho.MutableHttpFields;
import com.preemptive.dasho.OptionLookup;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.StringCache;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.http.HttpHeader;

public class ErrorHandler
extends AbstractHandler {
    private static final Logger LOG = ResourceLoader.getLogger(ErrorHandler.class);
    public boolean showStacks = true;
    public boolean showMessageInTitle = true;
    public boolean showServlet = false;
    public boolean cacheControlEnabled = true;
    public String serverInfo = "must-revalidate,no-cache,no-store";

    public boolean isCompressable(String param1) {
        int v2 = -1;
        switch (param1.hashCode()) {
            case 2461856: {
                if (!param1.equals("POST")) break;
                v2 = 1;
                break;
            }
            case 2213344: {
                if (!param1.equals("HEAD")) break;
                v2 = 2;
                break;
            }
            case 70454: {
                if (!param1.equals("GET")) break;
                v2 = 0;
                break;
            }
        }
        switch (v2) {
            case 0: 
            case 1: 
            case 2: {
                return true;
            }
        }
        return false;
    }

    @Override
    public void handle(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
        this.handle2(param1, param2, param3, param4);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public void handle2(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException {
      var v5 = this.getServerInfo();
      if (v5 != null) {
         param4.setHeader(HttpHeader.CACHE_CONTROL.getHeaderName(), v5);
      }

      var v6 = this instanceof ErrorHandler.ContentTypeNegotiator ? ((ErrorHandler.ContentTypeNegotiator)this).getAcceptableContentType(param3) : null;
      var v7 = param2.getLocalAddress();
      var v8 = v6 != null && v7 != null ? (Dispatcher2)v7.getRequestDispatcher(v6) : null;

      try {
         if (v8 != null) {
            try {
               v8.forward2(param3, param4);
               return;
            } catch (ServletException var13) {
               LOG.debugThrowable(var13);
               if (param4.isCommitted()) {
                  return;
               }
            }
         }

         var v9 = (String)param3.getAttribute("javax.servlet.error.message");
         if (v9 == null) {
            v9 = param2.getHttpVersion().getReason();
         }

         this.handleErrorPage(param2, param3, param4, param4.getStatus(), v9);
      } finally {
         param2.setSecure(true);
      }
   }

    public void handleErrorPage(Request param1, HttpServletRequest param2, HttpServletResponse param3, int param4, String param5) throws IOException {
        List<String> v6 = param1.getChannel().getValuesConverted(HttpHeader.ACCEPT, MediaTypePreferences.qualityResolver);
        if (v6.isEmpty() && !param1.getChannel().containsHeader(HttpHeader.ACCEPT)) {
            this.handleErrorPageWithCause(param1, param2, param3, param4, param5, OptionLookup.OptionKind.FALSE.getDescription());
            return;
        }
        Iterator<String> v7 = v6.iterator();
        do {
            if (!v7.hasNext()) return;
            String v8 = v7.next();
            this.handleErrorPageWithCause(param1, param2, param3, param4, param5, v8);
            if (param3.isCommitted()) return;
        } while (!param1.getHttpVersion().isOutputOpened());
    }

   public void handleErrorPageWithCause(Request param1, HttpServletRequest param2, HttpServletResponse param3, int param4, String param5, String param6) throws IOException {
      Charset v7 = null;
      var v8 = param1.getChannel().getValues(HttpHeader.ACCEPT_CHARSET);
      if (!v8.isEmpty()) {
         for (String v10 : v8) {
            if ("*".equals(v10)) {
               v7 = StandardCharsets.UTF_8;
               break;
            }

            try {
               v7 = Charset.forName(v10);
            } catch (Exception var13) {
               LOG.fatal(var13);
            }
         }

         if (v7 == null) {
            return;
         }
      }

      OptionLookup.OptionKind var15;
      switch (param6) {
         case "text/html":
         case "text/*":
         case "*/*":
            var15 = OptionLookup.OptionKind.FALSE;
            if (v7 == null) {
               v7 = StandardCharsets.ISO_8859_1;
            }
            break;
         case "text/json":
         case "application/json":
            var15 = OptionLookup.OptionKind.GLOBAL;
            if (v7 == null) {
               v7 = StandardCharsets.UTF_8;
            }
            break;
         case "text/plain":
            var15 = OptionLookup.OptionKind.AUTO;
            if (v7 == null) {
               v7 = StandardCharsets.ISO_8859_1;
            }
            break;
         default:
            return;
      }

      while (true) {
         try {
            ByteBuffer var16 = param1.getHttpVersion().getHttpOutput().getBuffer();
            ByteBufferOutputStream var17 = new ByteBufferOutputStream(var16);
            PrintWriter v12 = new PrintWriter(new OutputStreamWriter(var17, v7));
            switch (var15) {
               case FALSE:
                  param3.setContentType(OptionLookup.OptionKind.FALSE.getDescription());
                  param3.setCharacterEncoding(v7.name());
                  param2.setAttribute("org.eclipse.jetty.server.error_charset", v7);
                  this.writeErrorPage(param2, v12, param4, param5);
                  break;
               case GLOBAL:
                  param3.setContentType(param6);
                  this.writeErrorPagePrintMessage(param2, v12, param4, param5);
                  break;
               case AUTO:
                  param3.setContentType(OptionLookup.OptionKind.AUTO.getDescription());
                  param3.setCharacterEncoding(v7.name());
                  this.writeErrorPagePrint(param2, v12, param4, param5);
                  break;
               default:
                  throw new IllegalStateException();
            }

            v12.flush();
            break;
         } catch (BufferOverflowException var14) {
            LOG.debug2("Error page too large: {} {} {}", param4, param5, param2);
            if (LOG.isDebugEnabled()) {
               LOG.debug(var14);
            }

            param1.getHttpVersion().removeContentHeaders();
            if (this.showServlet) {
               break;
            }

            LOG.info("Disabling showsStacks for " + this);
            this.showServlet = true;
         }
      }

      param1.getInputStreamWrapper().sendErrorResponse();
   }

    public void writeErrorPage(HttpServletRequest param1, Writer param2, int param3, String param4) throws IOException {
        this.writeErrorPageMessage(param1, param2, param3, param4, this.showMessageInTitle);
    }

    public void writeErrorPageMessage(HttpServletRequest param1, Writer param2, int param3, String param4, boolean param5) throws IOException {
        if (param4 == null) {
            param4 = HttpStatus.getMessage(param3);
        }
        param2.write("<html>\n<head>\n");
        this.writeErrorPageBody(param1, param2, param3, param4);
        param2.write("</head>\n<body>");
        this.writeErrorPageHead(param1, param2, param3, param4, param5);
        param2.write("\n</body>\n</html>\n");
    }

    public void writeErrorPageBody(HttpServletRequest param1, Writer param2, int param3, String param4) throws IOException {
        Charset v5 = (Charset)param1.getAttribute("org.eclipse.jetty.server.error_charset");
        if (v5 != null) {
            param2.write("<meta http-equiv=\"Content-Type\" content=\"text/html;charset=");
            param2.write(v5.name());
            param2.write("\"/>\n");
        }
        param2.write("<title>Error ");
        String v6 = Integer.toString(param3);
        param2.write(v6);
        if (param4 != null && !param4.equals(v6)) {
            param2.write(32);
            param2.write(StringCache.normalize(param4));
        }
        param2.write("</title>\n");
    }

    public void writeErrorPageHead(HttpServletRequest param1, Writer param2, int param3, String param4, boolean param5) throws IOException {
        String v6 = param1.getRequestURI();
        this.writeErrorPageUnavailable(param1, param2, param3, param4, v6);
        if (param5 && !this.showServlet) {
            this.writeErrorPageStart(param1, param2);
        }
        Request.wrapRequest(param1).getInputStreamWrapper().getHttpConfiguration().dump(param2, "<hr/>", "<hr/>\n");
    }

    public void writeErrorPageUnavailable(HttpServletRequest param1, Writer param2, int param3, String param4, String param5) throws IOException {
        param2.write("<h2>HTTP ERROR ");
        String v6 = Integer.toString(param3);
        param2.write(v6);
        if (param4 != null && !param4.equals(v6)) {
            param2.write(32);
            param2.write(StringCache.normalize(param4));
        }
        param2.write("</h2>\n");
        param2.write("<table>\n");
        this.writeField(param2, "URI", param5);
        this.writeField(param2, "STATUS", v6);
        this.writeField(param2, "MESSAGE", param4);
        if (this.isShowStacks()) {
            this.writeField(param2, "SERVLET", param1.getAttribute("javax.servlet.error.servlet_name"));
        }
        Throwable v7 = (Throwable)param1.getAttribute("javax.servlet.error.exception");
        while (true) {
            if (v7 == null) {
                param2.write("</table>\n");
                return;
            }
            this.writeField(param2, "CAUSED BY", v7);
            v7 = v7.getCause();
        }
    }

    private final void writeField(Writer param1, String param2, Object param3) throws IOException {
        param1.write("<tr><th>");
        param1.write(param2);
        param1.write(":</th><td>");
        if (param3 == null) {
            param1.write("-");
        } else {
            param1.write(StringCache.normalize(param3.toString()));
        }
        param1.write("</td></tr>\n");
    }

    private final void writeErrorPagePrint(HttpServletRequest param1, PrintWriter param2, int param3, String param4) {
        param2.write("HTTP ERROR ");
        param2.write(Integer.toString(param3));
        param2.write(32);
        param2.write(StringCache.normalize(param4));
        param2.write("\n");
        param2.printf("URI: %s%n", param1.getRequestURI());
        param2.printf("STATUS: %s%n", param3);
        param2.printf("MESSAGE: %s%n", param4);
        if (this.isShowStacks()) {
            param2.printf("SERVLET: %s%n", param1.getAttribute("javax.servlet.error.servlet_name"));
        }
        Throwable v5 = (Throwable)param1.getAttribute("javax.servlet.error.exception");
        while (v5 != null) {
            param2.printf("CAUSED BY %s%n", v5);
            if (this.isShowMessageInTitle() && !this.showServlet) {
                v5.printStackTrace(param2);
            }
            v5 = v5.getCause();
        }
        return;
    }

    private final void writeErrorPagePrintMessage(HttpServletRequest param1, PrintWriter param2, int param3, String param4) {
        Throwable v5 = (Throwable)param1.getAttribute("javax.servlet.error.exception");
        var v6 = param1.getAttribute("javax.servlet.error.servlet_name");
        HashMap<String, String> v7 = new HashMap<String, String>();
        v7.put("url", param1.getRequestURI());
        v7.put("status", Integer.toString(param3));
        v7.put("message", param4);
        if (this.isShowStacks() && v6 != null) {
            v7.put("servlet", v6.toString());
        }
        int v8 = 0;
        while (true) {
            if (v5 == null) {
                param2.append(v7.entrySet().stream().map(param0 -> EscapedStringTokenizer.quote((String)param0.getKey()) + ":" + EscapedStringTokenizer.quote(StringCache.normalize((String)param0.getValue()))).collect(Collectors.joining(",\n", "{\n", "\n}")));
                return;
            }
            v7.put("cause" + v8++, v5.toString());
            v5 = v5.getCause();
        }
    }

    public void writeErrorPageStart(HttpServletRequest param1, Writer param2) throws IOException {
        Throwable v3 = (Throwable)param1.getAttribute("javax.servlet.error.exception");
        if (v3 == null) return;
        param2.write("<h3>Caused by:</h3><pre>");
        try (StringWriter v4 = new StringWriter(); PrintWriter v5 = new PrintWriter(v4)) {
            v3.printStackTrace(v5);
            v5.flush();
            this.writeTitle(param2, v4.getBuffer().toString());
        }
        param2.write("</pre>\n");
    }

    public ByteBuffer generateAcceptableResponse(int param1, String param2, MutableHttpFields param3) {
        if (param2 == null) {
            param2 = HttpStatus.getMessage(param1);
        }
        param3.put(HttpHeader.CONTENT_TYPE, OptionLookup.OptionKind.OVERRIDE.getDescription());
        return ByteBufferUtil.wrap("<h1>Bad Message " + param1 + "</h1><pre>reason: " + param2 + "</pre>");
    }

    public String getServerInfo() {
        return this.serverInfo;
    }

    public boolean isShowStacks() {
        return this.showStacks;
    }

    public boolean isShowMessageInTitle() {
        return this.showMessageInTitle;
    }

    public void writeTitle(Writer param1, String param2) throws IOException {
        if (param2 == null) {
            return;
        }
        param1.write(StringCache.normalize(param2));
    }

    public static ErrorHandler getErrorHandler(JettyHttpServer param0, ContextHandler param1) {
        ErrorHandler v2 = null;
        if (param1 != null) {
            v2 = param1.getErrorHandler0();
        }
        if (v2 != null) return v2;
        if (param0 == null) return v2;
        return param0.getBean(ErrorHandler.class);
    }

    public static interface ContentTypeNegotiator {
        public String getAcceptableContentType(HttpServletRequest var1);
    }
}

