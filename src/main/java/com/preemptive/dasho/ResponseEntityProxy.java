package com.preemptive.dasho;

import com.preemptive.dasho.EntityWrapper;
import com.preemptive.dasho.EofSensorWatcher;
import com.preemptive.dasho.HttpExchangeWrapper;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.MarkableStreamAdapter;
import com.preemptive.dasho.ResourceHandleStub;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.SocketException;

public class ResponseEntityProxy
extends EntityWrapper
implements EofSensorWatcher {
    private final HttpExchangeWrapper entity;

    public static void wrap(HttpResponse param0, HttpExchangeWrapper param1) {
        ResourceHandleStub v2 = param0.getEntity();
        if (v2 != null && v2.isStreaming() && param1 != null) {
            param0.setEntity(new ResponseEntityProxy(v2, param1));
        }
    }

    public ResponseEntityProxy(ResourceHandleStub param1, HttpExchangeWrapper param2) {
        super(param1);
        this.entity = param2;
    }

    private final void closeEntity() throws IOException {
        if (this.entity != null) {
            this.entity.close();
        }
    }

    private final void abortEntity() {
        if (this.entity != null) {
            this.entity.abort();
        }
    }

    public void releaseEntity() {
        if (this.entity != null) {
            this.entity.start();
        }
    }

    @Override
    public boolean isRepeatable() {
        return false;
    }

    @Override
    public InputStream getContent() throws IOException {
        return new MarkableStreamAdapter(this.delegate.getContent(), this);
    }

    @Override
   public void writeTo(OutputStream param1) throws IOException {
      try {
         if (param1 != null) {
            this.delegate.writeTo(param1);
         }
         this.releaseEntity();
      } catch (IOException v2) {
         this.abortEntity();
         throw v2;
      } catch (RuntimeException v2) {
         this.abortEntity();
         throw v2;
      } finally {
         this.closeEntity();
      }
   }

    @Override
   public boolean releaseAfterRead(InputStream param1) throws IOException {
      try {
         if (param1 != null) {
            param1.close();
         }
         this.releaseEntity();
      } catch (IOException v2) {
         this.abortEntity();
         throw v2;
      } catch (RuntimeException v2) {
         this.abortEntity();
         throw v2;
      } finally {
         this.closeEntity();
      }
      return false;
   }

    @Override
   public boolean releaseToleratingSocketError(InputStream param1) throws IOException {
      boolean v1 = this.entity != null && !this.entity.isClosed();
      try {
         try {
            if (param1 != null) {
               param1.close();
            }
            this.releaseEntity();
         } catch (SocketException v3) {
            if (v1) {
               throw v3;
            }
         }
      } catch (IOException v21) {
         this.abortEntity();
         throw v21;
      } catch (RuntimeException v22) {
         this.abortEntity();
         throw v22;
      } finally {
         this.closeEntity();
      }
      return false;
   }

    @Override
    public boolean streamAbort(InputStream param1) throws IOException {
        this.closeEntity();
        return false;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder("ResponseEntityProxy{");
        v1.append(this.delegate);
        v1.append('}');
        return v1.toString();
    }
}

