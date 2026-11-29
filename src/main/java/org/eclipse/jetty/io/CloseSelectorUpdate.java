package org.eclipse.jetty.io;

import com.preemptive.dasho.support.io.StreamRedirector;
import java.io.Closeable;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.util.concurrent.CountDownLatch;

public class CloseSelectorUpdate implements SelectorUpdate {
    private final ManagedSelector this$0;
   private final CountDownLatch latch;

   CloseSelectorUpdate(ManagedSelector param1) {
      this.this$0 = param1;
      this.latch = new CountDownLatch(1);
   }

   @Override
   public void update(Selector param1) {
      for (SelectionKey v3 : param1.selectedKeys()) {
         if (v3 != null) {
            var v4 = v3.attachment();
            if (v4 instanceof Closeable) {
               StreamRedirector.closeQuietly((Closeable)v4);
            }
         }
      }

      ManagedSelector.setSelector(this.this$0, null);
      StreamRedirector.closeQuietly(param1);
      this.latch.countDown();
   }

    public static CountDownLatch access$000(CloseSelectorUpdate inst) {
        return inst.latch;
    }
}
