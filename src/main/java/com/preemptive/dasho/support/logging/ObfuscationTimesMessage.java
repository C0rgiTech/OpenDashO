package com.preemptive.dasho.support.logging;

public class ObfuscationTimesMessage extends TimingMessage {
   public ObfuscationTimesMessage() {
      super("Obfuscation Times");
   }

   public ObfuscationTimesMessage(long param1, int param3, long param4) {
      super("Obfuscation Times", param1, param3, param4);
   }
}
