package com.preemptive.dasho;

import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.EntityContentUtils;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.NameValuePair2;
import com.preemptive.dasho.NamedItemRegistry;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.ResourceHandleStub;
import java.net.ProtocolException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ParsedHttpResponse {
    private final int status;
    private final Map<String, String> headers;
    private final String content;
    private ProtocolException error;

    public ParsedHttpResponse(HttpResponse param1) {
        this.status = param1.getStatusLine().getStatusCode();
        this.headers = ParsedHttpResponse.flattenHeaders(param1.getAllHeaders());
        this.content = this.readContent(param1);
    }

    public int getStatus() throws ProtocolException {
        if (this.error != null) {
            throw this.error;
        }
        return this.status;
    }

    public String getHeader(@NonNull String param1) {
        return this.headers.get(param1.toUpperCase(Locale.ROOT));
    }

    public String getContent() throws ProtocolException {
        if (this.error != null) {
            throw this.error;
        }
        return this.content;
    }

    private final String readContent(HttpResponse param1) {
        ResourceHandleStub v2 = param1.getEntity();
        try {
            return v2 != null ? EntityContentUtils.readContent(v2) : null;
        }
        catch (RuntimeException v3) {
            throw v3;
        }
        catch (Exception v3) {
            this.error = (ProtocolException)new ProtocolException().initCause(v3);
            return null;
        }
    }

    private static Map<String, String> flattenHeaders(AttributeValue[] param0) {
        HashMap<String, String> v1 = new HashMap<String, String>();
        int v2 = param0.length;
        int v3 = 0;
        block0: while (v3 < v2) {
            AttributeValue v4 = param0[v3];
            String v5 = v4.getName().toUpperCase(Locale.ROOT);
            String v6 = (String)v1.get(v5);
            if (v6 == null) {
                v6 = "";
            }
            StringBuilder v7 = new StringBuilder(v6);
            NamedItemRegistry[] v8 = v4.getElements();
            int v9 = v8.length;
            int v10 = 0;
            while (true) {
                NameValuePair2[] v13;
                NamedItemRegistry v11;
                if (v10 < v9) {
                    v11 = v8[v10];
                    if (v7.length() > 0) {
                        v7.append(", ");
                    }
                } else {
                    ++v3;
                    continue block0;
                }
                String v12 = v11.getName();
                if (v12 != null) {
                    v7.append(v12);
                }
                if ((v13 = v11.getItems()) != null) {
                    int v14 = v13.length;
                    for (int v15 = 0; v15 < v14; ++v15) {
                        NameValuePair2 v16 = v13[v15];
                        if (v7.length() > 0) {
                            v7.append(';');
                        }
                        v7.append(v16.getName());
                        String v17 = v16.getValue();
                        if (v17 == null) continue;
                        v7.append('=').append(v17);
                    }
                }
                v1.put(v5, v7.toString());
                ++v10;
            }
        }
        return v1;
    }
}

