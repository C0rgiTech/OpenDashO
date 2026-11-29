package org.eclipse.jetty.util.component;

public class Bean {
   private final Object bean;
   private volatile ManagedState state = ManagedState.POJO;

   Bean(Object param1) {
      if (param1 == null) {
         throw new NullPointerException();
      } else {
         this.bean = param1;
      }
   }

   public boolean isManaged() {
      return this.state == ManagedState.MANAGED;
   }

   @Override
   public String toString() {
      return String.format("{%s,%s}", this.bean, this.state);
   }

   static Object access$000(Bean param0) {
      return param0.bean;
   }

   static ManagedState access$100(Bean param0) {
      return param0.state;
   }

   static ManagedState access$200(Bean param0, ManagedState param1) {
      param0.state = param1;
      return param1;
   }
}
