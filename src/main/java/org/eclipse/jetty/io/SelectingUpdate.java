package org.eclipse.jetty.io;

import java.nio.channels.Selector;
import java.util.concurrent.CountDownLatch;

public class SelectingUpdate implements SelectorUpdate {
    private final ManagedSelector this$0;
   private final CountDownLatch latch;

   SelectingUpdate(ManagedSelector param1) {
      this.this$0 = param1;
      this.latch = new CountDownLatch(1);
   }

   @Override
   public void update(Selector param1) {
      ManagedSelector.getStarted(this.this$0).set(true);
      this.latch.countDown();
   }

    public static CountDownLatch access$000(SelectingUpdate inst) {
        return inst.latch;
    }
}
