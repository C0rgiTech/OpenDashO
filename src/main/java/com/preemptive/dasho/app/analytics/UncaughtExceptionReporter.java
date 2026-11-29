package com.preemptive.dasho.app.analytics;
import com.preemptive.dasho.bytecode.attributes.SignatureInfo;


import java.lang.Thread.UncaughtExceptionHandler;

public abstract class UncaughtExceptionReporter implements UncaughtExceptionHandler {
   public final SignatureInfo context;
   private final UncaughtExceptionHandler delegate;
   public boolean reporting;

   public UncaughtExceptionReporter(boolean param1, SignatureInfo param2) {
      this.context = param2;
      if (param1) {
         this.delegate = Thread.getDefaultUncaughtExceptionHandler();
         Thread.setDefaultUncaughtExceptionHandler(this);
      } else {
         var v3 = Thread.currentThread();
         this.delegate = v3.getUncaughtExceptionHandler();
         v3.setUncaughtExceptionHandler(this);
      }
   }

   @Override
   public void uncaughtException(Thread param1, Throwable param2) {
      try {
         if (this.delegate != null) {
            var v3 = this.delegate;
            if (v3 instanceof ThreadGroup) {
               v3 = Thread.getDefaultUncaughtExceptionHandler();
            }

            if (v3 instanceof UncaughtExceptionReporter) {
               ((UncaughtExceptionReporter)v3).uncaughtException(param1, param2);
            } else if (v3 != null) {
               v3.uncaughtException(param1, param2);
            } else {
               param2.printStackTrace(System.err);
            }
         } else {
            param2.printStackTrace(System.err);
         }
      } catch (ThreadDeath var4) {
         throw var4;
      } catch (Throwable var5) {
      }
   }
}
