package com.preemptive.dasho;

import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpFieldPreEncoder;
import com.preemptive.dasho.HttpFieldPreEncoder2;
import com.preemptive.dasho.HttpVersion;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ServiceLoader;
import org.eclipse.jetty.http.HttpHeader;

public class ZipExtraField
extends HttpFieldHeader {
    private static Logger log = ResourceLoader.getLogger(ZipExtraField.class);
    private static HttpFieldPreEncoder[] extraFields;
    private final byte[][] extraFieldData = new byte[extraFields.length][];

   private static int getHeaderSize(HttpVersion param0) {
      switch (param0) {
         case HTTP_1_0:
         case HTTP_1_1:
            return 0;
         case HTTP_2_0:
            return 1;
         default:
            return -1;
      }
   }

    public ZipExtraField(HttpHeader param1, String param2, String param3) {
        super(param1, param2, param3);
        int v4 = 0;
        while (v4 < extraFields.length) {
            this.extraFieldData[v4] = extraFields[v4].getEncodedField(param1, param2, param3);
            ++v4;
        }
        return;
    }

    public ZipExtraField(HttpHeader param1, String param2) {
        this(param1, param1.getHeaderName(), param2);
    }

    public ZipExtraField(String param1, String param2) {
        this(null, param1, param2);
    }

   public void writeHeader(ByteBuffer param1, HttpVersion param2) {
      param1.put(this.extraFieldData[getHeaderSize(param2)]);
   }

    static {
        ArrayList<HttpFieldPreEncoder> v0 = new ArrayList<HttpFieldPreEncoder>();
        Iterator<HttpFieldPreEncoder> v1 = ServiceLoader.load(HttpFieldPreEncoder.class).iterator();
        while (v1.hasNext()) {
            try {
                HttpFieldPreEncoder v2 = (HttpFieldPreEncoder)v1.next();
                if (ZipExtraField.getHeaderSize(v2.getHttpVersion()) >= 0) {
                    v0.add(v2);
                }
            } catch (Error | RuntimeException v2) {
                ZipExtraField.log.debugThrowable(v2);
            }
        }
        ZipExtraField.log.debug("HttpField encoders loaded: {}", new Object[]{v0});
        int v2 = v0.size();
        ZipExtraField.extraFields = new HttpFieldPreEncoder[v2 != 0 ? v2 : 1];
        Iterator v3 = v0.iterator();
        while (v3.hasNext()) {
            HttpFieldPreEncoder v4 = (HttpFieldPreEncoder)v3.next();
            int v5 = ZipExtraField.getHeaderSize(v4.getHttpVersion());
            if (ZipExtraField.extraFields[v5] == null) {
                ZipExtraField.extraFields[v5] = v4;
            } else {
                ZipExtraField.log.debug2("multiple PreEncoders for " + (Object)v4.getHttpVersion(), new Object[0]);
            }
        }
        if (ZipExtraField.extraFields[0] == null) {
            ZipExtraField.extraFields[0] = new HttpFieldPreEncoder2();
        }
    }
}

