package com.preemptive.dasho.support.logging;

public class InjectionTimesMessage extends TimingMessage {
   public InjectionTimesMessage() {
      super("Instrumentation Injection Times");
   }

   public InjectionTimesMessage(long param1, int param3, long param4) {
      super("Instrumentation Injection Times", param1, param3, param4);
   }
}
