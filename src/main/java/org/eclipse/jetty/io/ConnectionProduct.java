package org.eclipse.jetty.io;

import com.preemptive.dasho.support.io.StreamRedirector;
import java.io.Closeable;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;

public class ConnectionProduct implements SelectorUpdate, Runnable, Closeable {
    private final ManagedSelector this$0;
   private final SelectableChannel channel;
   private final Object attachment;
   private SelectionKey selectionKey;

   public ConnectionProduct(ManagedSelector param1, SelectableChannel param2, Object param3) {
      this.this$0 = param1;
      this.channel = param2;
      this.attachment = param3;
      ManagedSelector.getSelectorManager(param1).onConnectionClosed(param2);
   }

   @Override
   public void close() {
      if (ManagedSelector.getLogger().isDebugEnabled()) {
         ManagedSelector.getLogger().debug("closed accept of {}", this.channel);
      }

      StreamRedirector.closeQuietly(this.channel);
   }

   @Override
   public void run() {
      try {
         ManagedSelector.access$createEndPoint(this.this$0, this.channel, this.selectionKey);
         ManagedSelector.getSelectorManager(this.this$0).onConnectionOpened(this.channel);
      } catch (Throwable v1) {
         if (ManagedSelector.getLogger().isDebugEnabled()) {
            ManagedSelector.getLogger().debugThrowable(v1);
         }
         this.connectionFailed(v1);
      }
   }

   @Override
   public void update(Selector param1) {
      try {
         this.selectionKey = this.channel.register(param1, 0, this.attachment);
         ManagedSelector.access$execute(this.this$0, this);
      } catch (Throwable var3) {
         StreamRedirector.closeQuietly(this.channel);
         ManagedSelector.getSelectorManager(this.this$0).onConnectionFailed(this.channel, var3);
         if (ManagedSelector.getLogger().isDebugEnabled()) {
            ManagedSelector.getLogger().debugThrowable(var3);
         }
      }
   }

   public void connectionFailed(Throwable param1) {
      StreamRedirector.closeQuietly(this.channel);
      ManagedSelector.getLogger().debug2(String.valueOf(param1));
      if (ManagedSelector.getLogger().isDebugEnabled()) {
         ManagedSelector.getLogger().debugThrowable(param1);
      }

      ManagedSelector.getSelectorManager(this.this$0).onConnectionFailed(this.channel, param1);
   }

   @Override
   public String toString() {
      return String.format("%s@%x[%s]", this.getClass().getSimpleName(), this.hashCode(), this.channel);
   }
}
