package org.eclipse.jetty.io;

import com.preemptive.dasho.support.http.NetworkConnection;
import java.io.Closeable;

public class DestroyEndPoint implements Runnable, Closeable {
    private final ManagedSelector this$0;
   private final NetworkConnection connection;

   public DestroyEndPoint(ManagedSelector param1, NetworkConnection param2) {
      this.this$0 = param1;
      this.connection = param2;
   }

   public void run() {
      if (ManagedSelector.getLogger().isDebugEnabled()) {
         ManagedSelector.getLogger().debug("Destroyed {}", this.connection);
      }

      var v1 = this.connection.getEndPoint();
      if (v1 != null) {
         ManagedSelector.getSelectorManager(this.this$0).removeConnection(v1);
      }

      this.this$0.connectionClosed(this.connection);
   }

   @Override
   public void close() {
      this.run();
   }
}
