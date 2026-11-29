package com.preemptive.dasho;

import com.preemptive.dasho.ByteArrayEntity;
import com.preemptive.dasho.ClientBuilderFactory;
import com.preemptive.dasho.CloseableHttpClient;
import com.preemptive.dasho.DexBuffer;
import com.preemptive.dasho.HttpClientBuilder;
import com.preemptive.dasho.HttpParserStub;
import com.preemptive.dasho.HttpPost;
import com.preemptive.dasho.HttpRequestConfig;
import com.preemptive.dasho.JsonTreeParser;
import com.preemptive.dasho.MimeType;
import com.preemptive.dasho.NoopHostnameVerifier;
import com.preemptive.dasho.ParsedHttpResponse;
import com.preemptive.dasho.ProductInfo;
import com.preemptive.dasho.SocketConnector3;
import com.preemptive.dasho.SslContexts;
import com.preemptive.dasho.StringUtils;
import java.io.IOException;
import java.util.Map;
import javax.annotation.Nullable;
import javax.net.ssl.SSLContext;

public class HttpRequestBuilder {
    private final String userAgent;

    public HttpRequestBuilder(ProductInfo param1) {
        StringBuilder v2 = new StringBuilder().append(param1.getShortName()).append("/").append(param1.getVersion()).append(" (");
        String[] v3 = new String[]{"java.version", "java.vendor", "os.name", "os.arch", "os.version"};
        for (int v4 = 0; v4 < 5; ++v4) {
            String v5 = v3[v4];
            String v6 = StringUtils.reverse(System.getProperty(v5));
            if (v6 == null) continue;
            v2.append(" ").append(v5).append(":").append(v6).append(";");
        }
        v2.append(")");
        this.userAgent = v2.toString();
    }

   public ParsedHttpResponse buildRequest(String param1, String param2, @Nullable Map<String, String> param3) throws IOException {
      try {
         JsonTreeParser.parseString(param2);
      } catch (HttpParserStub var21) {
         throw new IllegalArgumentException("Invalid JSON payload", var21);
      }
      var v4 = SslContexts.getDefaultContext();
      var v5 = new SocketConnector3(v4, NoopHostnameVerifier.INSTANCE);
      var v6 = HttpRequestConfig.newBuilder().setConnectTimeout(30000).setSocketTimeout(30000).build();
      var v7 = ClientBuilderFactory.createClientBuilder().setSslSocketFactory(v5).setDefaultConfig(v6).useSystemProperties();
      CloseableHttpClient v8 = v7.build();
      try {
         var v10 = new HttpPost(param1);
         v10.addAttribute("X-PREEMPTIVE-LICENSE-PROTOCOL-VERSION", "1");
         v10.addAttribute("Content-type", "application/json; charset=utf-8");
         v10.addAttribute("User-Agent", this.userAgent);
         if (param3 != null) {
            param3.forEach(v10::addAttribute);
         }
         v10.setEntity(new ByteArrayEntity(param2, MimeType.APPLICATION_JSON));
         var v11 = v8.execute(v10);
         return new ParsedHttpResponse(v11);
      } finally {
         if (v8 != null) {
            v8.close();
         }
      }
   }

    public int getTimeout() {
        return 30;
    }
}

