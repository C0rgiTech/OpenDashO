package com.preemptive.dasho.app.licensing;

import com.preemptive.dasho.support.http.HttpResponseInfo;
import com.preemptive.dasho.project.rules.RemoteArtifactFetcher;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.ProtocolException;
import java.net.URL;
import java.util.Hashtable;
import java.util.Map;

public final class LicenseServiceRequest
implements RemoteArtifactFetcher {
    private static final String CONTENT_TYPE_HEADER = "Content-Type";
    private static final String CONTENT_TYPE_XML = "text/xml;charset=utf-8";
    private static final String ACCEPT_HEADER = "Accept";
    private static final String ACCEPT_CHARSET_HEADER = "Accept-Charset";
    private static final String POST_METHOD = "POST";
    private static final String UTF8 = "UTF-8";
    private static final String utf8Lower = UTF8.toLowerCase();
    private static final String CONTENT_TYPE_TEXT = "text/plain";
    private static final String CID_HEADER = "X-RI-CID";
    private static final String AID_HEADER = "X-RI-AID";
    private static final String GID_HEADER = "X-RI-GID";
    private static final String API_HEADER = "X-RI-API";
    private static final String CAPABILITIES_HEADER = "X-RI-Capabilities";
    private static final String TTL_HEADER = "ttl";
    private final URL serverUrl;

    public LicenseServiceRequest(URL param1) {
        this.serverUrl = param1;
    }

    public HttpResponseInfo fetchArtifact(String param1, String param2, String param3, String param4, String param5) throws IOException {
        HttpURLConnection v6 = (HttpURLConnection)this.serverUrl.openConnection();
        v6.setDoInput(true);
        v6.setDoOutput(true);
        v6.setInstanceFollowRedirects(true);
        v6.setUseCaches(false);
        v6.setConnectTimeout(2000);
        v6.setReadTimeout(2000);
        v6.setRequestProperty("Content-Type", "text/xml;charset=utf-8");
        v6.setRequestProperty("Accept", "text/plain");
        v6.setRequestProperty("Accept-Charset", utf8Lower);
        LicenseServiceRequest.addHeaders(v6, "X-RI-API", param2);
        LicenseServiceRequest.addHeaders(v6, "X-RI-CID", param3);
        LicenseServiceRequest.addHeaders(v6, "X-RI-AID", param4);
        LicenseServiceRequest.addHeaders(v6, "X-RI-GID", param5);
        LicenseServiceRequest.addHeaders(v6, "X-RI-Capabilities", "ttl");
        try {
            v6.setRequestMethod("POST");
        }
        catch (ProtocolException v722) {
            throw new IllegalStateException(v722);
        }
        try (OutputStream v7 = v6.getOutputStream()) {
            v7.write(param1.getBytes("UTF-8"));
            v7.flush();
        }
        catch (UnsupportedEncodingException v8x) {
            throw new IllegalStateException(v8x);
        }
        StringBuilder v8 = new StringBuilder();
        if (v6.getContentLength() <= 0) {
            return new HttpResponseInfo(v6.getResponseCode(), LicenseServiceRequest.toHashtable(v6.getHeaderFields()), v8.toString());
        }
        String v9e = v6.getContentEncoding();
        try (InputStreamReader v9 = new InputStreamReader(v6.getInputStream(), v9e != null ? v9e : "UTF-8")) {
            char[] v10 = new char[4098];
            int v11 = v9.read(v10);
            while (v11 >= 0) {
                v8.append(v10, 0, v11);
                v11 = v9.read(v10);
            }
        }
        return new HttpResponseInfo(v6.getResponseCode(), LicenseServiceRequest.toHashtable(v6.getHeaderFields()), v8.toString());
    }

    private static void addHeaders(HttpURLConnection param0, String param1, String param2) {
        if (param2 == null) {
            return;
        }
        param0.addRequestProperty(param1, param2);
    }

    private static Hashtable toHashtable(Map param0) {
        Hashtable v1 = new Hashtable();
        if (param0 != null) {
            for (Object v2 : param0.entrySet()) {
                Map.Entry v3 = (Map.Entry)v2;
                var v4 = v3.getKey();
                if (v4 == null) continue;
                v1.put(v4, v3.getValue());
            }
        }
        return v1;
    }
}
