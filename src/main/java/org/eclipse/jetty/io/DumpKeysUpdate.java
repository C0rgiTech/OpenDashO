package org.eclipse.jetty.io;

import java.nio.channels.Selector;
import java.util.ArrayList;
import java.util.List;
import java.nio.channels.SelectionKey;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class DumpKeysUpdate implements SelectorUpdate {
   private final CountDownLatch latch = new CountDownLatch(1);
   private List<String> keys;

   DumpKeysUpdate() {
   }

   @Override
   public void update(Selector param1) {
      var v2 = param1.keys();
      var v3 = new ArrayList(v2.size());

      for (SelectionKey v5 : v2) {
         if (v5 != null) {
            v3.add(String.format("SelectionKey@%x{i=%d}->%s", v5.hashCode(), ManagedSelector.getInterestOps(v5), v5.attachment()));
         }
      }

      this.keys = v3;
      this.latch.countDown();
   }

   public List<String> awaitKeys(long param1, TimeUnit param3) {
      try {
         this.latch.await(param1, param3);
      } catch (InterruptedException var5) {
         ManagedSelector.getLogger().fatal(var5);
      }

      return this.keys;
   }
}
