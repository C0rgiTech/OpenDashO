package org.eclipse.jetty.io;

import java.nio.channels.SelectionKey;

public interface Selectable {
   Runnable onSelected();

   void checkKeyState();

   void setSelectionKey(SelectionKey var1);
}
