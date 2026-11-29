package com.preemptive.dasho.support.logging;

import java.io.PrintStream;

public class LoggingThreadGroup extends ThreadGroup {
   private final PrintStream logStream;

   public LoggingThreadGroup(PrintStream param1) {
      super("DashO");
      this.logStream = param1;
   }

   @Override
   public void uncaughtException(Thread param1, Throwable param2) {
      param2.printStackTrace(this.logStream);
   }
}
