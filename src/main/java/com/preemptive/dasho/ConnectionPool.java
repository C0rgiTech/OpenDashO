package com.preemptive.dasho;

import com.preemptive.dasho.AbstractElement;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpEntityEnclosingRequest;
import com.preemptive.dasho.HttpMessageExchange;
import com.preemptive.dasho.HttpProtocolVersion;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.InstructionEmitter;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProtocolVersion;
import java.io.IOException;

public class ConnectionPool {
    private final int maxTotal;

    public ConnectionPool(int param1) {
        this.maxTotal = ArgumentAssertions.checkPositiveInt(param1, "Wait for continue time");
    }

    public ConnectionPool() {
        this(3000);
    }

    public boolean keepAlive(HttpResponse3 param1, HttpResponse param2) {
        if ("HEAD".equalsIgnoreCase(param1.getRequestLine().getStatusLine())) {
            return false;
        }
        int v3 = param2.getStatusLine().getStatusCode();
        return v3 >= 200 && v3 != 204 && v3 != 304 && v3 != 205;
    }

   public HttpResponse createConnection(HttpResponse3 param1, HttpMessageExchange param2, HttpContext param3) throws IOException, ParseException {
      ArgumentAssertions.checkNotNull(param1, "HTTP request");
      ArgumentAssertions.checkNotNull(param2, "Client connection");
      ArgumentAssertions.checkNotNull(param3, "HTTP context");
      try {
         HttpResponse v4 = this.leaseConnection(param1, param2, param3);
         if (v4 == null) {
            v4 = this.obtainConnection(param1, param2, param3);
         }
         return v4;
      } catch (IOException v4) {
         ConnectionPool.releaseConnection(param2);
         throw v4;
      } catch (ParseException v5) {
         ConnectionPool.releaseConnection(param2);
         throw v5;
      } catch (RuntimeException v6) {
         ConnectionPool.releaseConnection(param2);
         throw v6;
      }
   }

    private static void releaseConnection(HttpMessageExchange param0) {
        try {
            param0.close();
        }
        catch (IOException iOException) {}
    }

    public void shutdownConnection(HttpResponse3 param1, InstructionEmitter param2, HttpContext param3) throws ParseException, IOException {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        ArgumentAssertions.checkNotNull(param2, "HTTP processor");
        ArgumentAssertions.checkNotNull(param3, "HTTP context");
        param3.setAttribute("http.request", param1);
        param2.process(param1, param3);
    }

    public HttpResponse leaseConnection(HttpResponse3 param1, HttpMessageExchange param2, HttpContext param3) throws IOException, ParseException {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        ArgumentAssertions.checkNotNull(param2, "Client connection");
        ArgumentAssertions.checkNotNull(param3, "HTTP context");
        HttpResponse v4 = null;
        param3.setAttribute("http.connection", param2);
        param3.setAttribute("http.request_sent", Boolean.FALSE);
        param2.receiveResponseEntity(param1);
        if (param1 instanceof HttpEntityEnclosingRequest) {
            boolean v5 = true;
            ProtocolVersion v6 = param1.getRequestLine().getProtocolVersion();
            if (((HttpEntityEnclosingRequest)param1).expectContinue() && !v6.isCompatibleWith(HttpProtocolVersion.HTTP_1_0)) {
                param2.flush();
                if (param2.isResponseAvailable(this.maxTotal)) {
                    int v7;
                    v4 = param2.receiveResponseHeader();
                    if (this.keepAlive(param1, v4)) {
                        param2.receiveResponseEntity(v4);
                    }
                    if ((v7 = v4.getStatusLine().getStatusCode()) < 200) {
                        if (v7 != 100) {
                            throw new AbstractElement("Unexpected response: " + v4.getStatusLine());
                        }
                        v4 = null;
                    } else {
                        v5 = false;
                    }
                }
            }
            if (v5) {
                param2.sendRequestEntity((HttpEntityEnclosingRequest)param1);
            }
        }
        param2.flush();
        param3.setAttribute("http.request_sent", Boolean.TRUE);
        return v4;
    }

    public HttpResponse obtainConnection(HttpResponse3 param1, HttpMessageExchange param2, HttpContext param3) throws ParseException, IOException {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        ArgumentAssertions.checkNotNull(param2, "Client connection");
        ArgumentAssertions.checkNotNull(param3, "HTTP context");
        HttpResponse v4 = null;
        int v5 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                if (this.keepAlive(param1, v4)) {
                    param2.receiveResponseEntity(v4);
                }
            }
            if (v4 == null || v5 < 200) continue;
            return v4;
        } while ((v5 = (v4 = param2.receiveResponseHeader()).getStatusLine().getStatusCode()) >= 100);
        throw new AbstractElement("Invalid response: " + v4.getStatusLine());
    }

    public void closeConnection(HttpResponse param1, InstructionEmitter param2, HttpContext param3) throws ParseException, IOException {
        ArgumentAssertions.checkNotNull(param1, "HTTP response");
        ArgumentAssertions.checkNotNull(param2, "HTTP processor");
        ArgumentAssertions.checkNotNull(param3, "HTTP context");
        param3.setAttribute("http.response", param1);
        param2.writeSecondaryAttributes(param1, param3);
    }
}

