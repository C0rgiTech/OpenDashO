package org.eclipse.jetty.io;

import com.preemptive.dasho.support.io.StreamRedirector;
import java.io.Closeable;
import java.io.IOException;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;

public class AcceptingSelector implements SelectorUpdate, Selectable, Closeable {
    private final ManagedSelector this$0;
   private final SelectableChannel channel;
   private SelectionKey selectionKey;

   public AcceptingSelector(ManagedSelector param1, SelectableChannel param2) {
      this.this$0 = param1;
      this.channel = param2;
   }

   @Override
   public void update(Selector param1) {
      try {
         this.selectionKey = this.channel.register(param1, 16, this);
         if (ManagedSelector.getLogger().isDebugEnabled()) {
            ManagedSelector.getLogger().debug("{} acceptor={}", this, this.channel);
         }
      } catch (Throwable var3) {
         StreamRedirector.closeQuietly(this.channel);
         ManagedSelector.getLogger().debug(var3);
      }
   }

   @Override
   public Runnable onSelected() {
      Object v1 = null;

      try {
         while (true) {
            v1 = ManagedSelector.getSelectorManager(this.this$0).doRegister(this.channel);
            if (v1 == null) {
               break;
            }

            ManagedSelector.getSelectorManager(this.this$0).unregister((java.nio.channels.SelectableChannel)v1);
         }
      } catch (Throwable var3) {
         ManagedSelector.getLogger().debug2("Accept failed for channel {}", v1, var3);
         StreamRedirector.closeQuietly((java.io.Closeable)v1);
      }

      return null;
   }

   @Override
   public void checkKeyState() {
   }

   @Override
   public void setSelectionKey(SelectionKey param1) {
      this.selectionKey = param1;
   }

   @Override
   public void close() throws IOException {
      this.this$0.submit(param1 -> this.selectionKey.cancel());
   }
}
