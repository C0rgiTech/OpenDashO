package org.eclipse.jetty.io;

import com.preemptive.dasho.support.http.NetworkConnection;
import com.preemptive.dasho.support.io.StreamRedirector;
import java.io.Closeable;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

public class DestroySelectorUpdate implements SelectorUpdate {
    private final ManagedSelector this$0;
   private final Set<Closeable> closeables;
   private final CountDownLatch latch;

   DestroySelectorUpdate(ManagedSelector param1) {
      this(param1, null);
   }

   DestroySelectorUpdate(ManagedSelector param1, Set<Closeable> param2) {
      this.this$0 = param1;
      this.latch = new CountDownLatch(1);
      this.closeables = param2;
   }

   @Override
   public void update(Selector param1) {
      if (ManagedSelector.getLogger().isDebugEnabled()) {
         ManagedSelector.getLogger().debug("Closing {} connections on {}", param1.keys().size(), this.this$0);
      }

      for (SelectionKey v3 : param1.keys()) {
         if (v3 != null && v3.isValid()) {
            Closeable v4 = null;
            var v5 = v3.attachment();
            if (v5 instanceof NetworkConnection) {
               var v6 = (NetworkConnection)v5;
               var v7 = v6.getEndPoint();
               if (v7 != null) {
                  v4 = v7;
               } else {
                  v4 = v6;
               }
            }

            if (v4 != null) {
               if (this.closeables == null) {
                  StreamRedirector.closeQuietly(v4);
               } else if (!this.closeables.contains(v4)) {
                  this.closeables.add(v4);
                  StreamRedirector.closeQuietly(v4);
               }
            }
         }
      }

      this.latch.countDown();
   }

    public static CountDownLatch access$000(DestroySelectorUpdate inst) {
        return inst.latch;
    }
}
