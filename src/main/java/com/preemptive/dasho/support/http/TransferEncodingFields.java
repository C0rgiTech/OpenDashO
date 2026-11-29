package com.preemptive.dasho.support.http;


import com.preemptive.dasho.bytecode.model.AbstractElement;
import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.logging.ParseException;
import com.preemptive.dasho.support.logging.ScanRuntimeException;

public class TransferEncodingFields
implements ContentLengthStrategy {
    public static final TransferEncodingFields INSTANCE = new TransferEncodingFields();
    private final int maxTrailerSize;

    public TransferEncodingFields(int param1) {
        this.maxTrailerSize = param1;
    }

    public TransferEncodingFields() {
        this(-1);
    }

    @Override
   public long parseTransferEncoding(ResourceArchive param1) throws ParseException {
      ArgumentAssertions.checkNotNull(param1, "HTTP message");
      var v2 = param1.getFirstHeader("Transfer-Encoding");
      if (v2 != null) {
         NamedItemRegistry[] var12;
         try {
            var12 = v2.getElements();
         } catch (ScanRuntimeException var10) {
            throw new AbstractElement("Invalid Transfer-Encoding header value: " + v2, var10);
         }

         int v4 = var12.length;
         if ("identity".equalsIgnoreCase(v2.getValue())) {
            return -1L;
         } else {
            return v4 > 0 && "chunked".equalsIgnoreCase(var12[v4 - 1].getName()) ? -2L : -1L;
         }
      } else {
         var v3 = param1.getFirstHeader("Content-Length");
         if (v3 == null) {
            return this.maxTrailerSize;
         } else {
            long v5 = -1L;
            var v7 = param1.getHeaders("Content-Length");

            for (int v8 = v7.length - 1; v8 >= 0; v8 += -1) {
               var v9 = v7[v8];

               try {
                  v5 = Long.parseLong(v9.getValue());
                  break;
               } catch (NumberFormatException var11) {
               }
            }

            return v5 >= 0L ? v5 : -1L;
         }
      }
   }
}
