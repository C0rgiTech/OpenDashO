package org.eclipse.jetty.io;

import com.preemptive.dasho.support.io.StreamRedirector;
import java.nio.channels.SelectionKey;

public final class CreateEndPoint implements Runnable {
    private final ManagedSelector this$0;
   private final ConnectUpdate connectUpdate;
   private final SelectionKey selectionKey;

   CreateEndPoint(ManagedSelector param1, ConnectUpdate param2, SelectionKey param3) {
      this.this$0 = param1;
      this.connectUpdate = param2;
      this.selectionKey = param3;
   }

   public void run() {
      try {
         ManagedSelector.access$createEndPoint(this.this$0, ConnectUpdate.access$200(this.connectUpdate), this.selectionKey);
      } catch (Throwable var2) {
         StreamRedirector.closeQuietly(ConnectUpdate.access$200(this.connectUpdate));
         ManagedSelector.getLogger().debug2(String.valueOf(var2));
         if (ManagedSelector.getLogger().isDebugEnabled()) {
            ManagedSelector.getLogger().debugThrowable(var2);
         }

         this.connectUpdate.connectionFailed(var2);
      }
   }

   @Override
   public String toString() {
      return String.format("CreateEndPoint@%x{%s}", this.hashCode(), this.connectUpdate);
   }
}
