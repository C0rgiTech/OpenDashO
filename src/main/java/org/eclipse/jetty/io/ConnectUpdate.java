package org.eclipse.jetty.io;

import com.preemptive.dasho.support.http.server.ScheduledTaskExecutor;
import com.preemptive.dasho.support.io.StreamRedirector;
import java.net.SocketTimeoutException;
import java.nio.channels.SelectableChannel;
import java.nio.channels.Selector;
import java.util.concurrent.atomic.AtomicBoolean;

public class ConnectUpdate implements SelectorUpdate, Runnable {
   private final ManagedSelector this$0;
   private final AtomicBoolean closed;
   private final SelectableChannel channel;
   private final Object attachment;
   private final ScheduledTaskExecutor.ScheduledTask timeoutTask;

   public ConnectUpdate(ManagedSelector param1, AtomicBoolean param2, SelectableChannel param3, Object param4, ScheduledTaskExecutor.ScheduledTask param5) {
      this.this$0 = param1;
      this.closed = param2;
      this.channel = param3;
      this.attachment = param4;
      this.timeoutTask = param5;
   }

   @Override
   public void update(Selector param1) {
      try {
         this.channel.register(param1, 8, this);
      } catch (Throwable var3) {
         this.connectionFailed(var3);
      }
   }

   public void run() {
      if (ManagedSelector.getSelectorManager(this.this$0).contains(this.channel)) {
         if (ManagedSelector.getLogger().isDebugEnabled()) {
            ManagedSelector.getLogger().debug("Channel {} timed out while connecting, closing it", this.channel);
         }

         this.connectionFailed(new SocketTimeoutException("Connect Timeout"));
      }
   }

   public void connectionFailed(Throwable param1) {
      if (this.closed.compareAndSet(false, true)) {
         if (this.timeoutTask != null) {
            this.timeoutTask.cancel();
         }

         StreamRedirector.closeQuietly(this.channel);
         ManagedSelector.getSelectorManager(this.this$0).connectionFailed(this.channel, param1, this.attachment);
      }
   }

   @Override
   public String toString() {
      return String.format("Connect@%x{%s,%s}", this.hashCode(), this.channel, this.attachment);
   }

    public static Object access$000(ConnectUpdate inst) {
        return inst.attachment;
    }

    public static SelectableChannel access$200(ConnectUpdate inst) {
        return inst.channel;
    }
   static ScheduledTaskExecutor.ScheduledTask lambda$update$0(ConnectUpdate inst) {
      return inst.timeoutTask;
   }
}
