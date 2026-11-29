package org.eclipse.jetty.server;

import java.nio.channels.SelectableChannel;
import java.util.EventListener;

public interface Session$LifeCycleListener extends EventListener {
   default void onSessionCreated(SelectableChannel param1) {
   }

   default void onSessionIdChanged(SelectableChannel param1, Throwable param2) {
   }

   default void onSessionDestroyed(SelectableChannel param1) {
   }
}
