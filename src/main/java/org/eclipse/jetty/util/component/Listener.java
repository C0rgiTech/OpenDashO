package org.eclipse.jetty.util.component;

public interface Listener {
   default void beanAdded(Container var1, Object var2) {
   }

   default void beanRemoved(Container var1, Object var2) {
   }
}
