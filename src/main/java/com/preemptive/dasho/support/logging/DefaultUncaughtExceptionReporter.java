package com.preemptive.dasho.support.logging;
import com.preemptive.dasho.app.analytics.AnalyticsEventSender;
import com.preemptive.dasho.app.analytics.ExceptionReporter;
import com.preemptive.dasho.app.analytics.UncaughtExceptionReporter;
import com.preemptive.dasho.bytecode.attributes.SignatureInfo;


public class DefaultUncaughtExceptionReporter extends UncaughtExceptionReporter {
   public DefaultUncaughtExceptionReporter(boolean param1, SignatureInfo param2) {
      super(param1, param2);
   }

   @Override
   public void uncaughtException(Thread param1, Throwable param2) {
      if (!(param2 instanceof ThreadDeath) && !(param2 instanceof InterruptedException)) {
         synchronized (this) {
            if (this.reporting && AnalyticsEventSender.isQueueEmpty()) {
               AnalyticsEventSender.trackFailureDetailed(param2, 2, null, null, this.context, null, true);
               AnalyticsEventSender.reset();
               super.uncaughtException(param1, param2);
               return;
            }

            this.reporting = true;
         }

         try {
            if (AnalyticsEventSender.isOptedIn() && AnalyticsEventSender.isQueueEmpty()) {
               AnalyticsEventSender.trackFailureDetailed(param2, 2, null, null, this.context, null, true);
               AnalyticsEventSender.reset();
               ExceptionReporter.report(param2, 2, null);
            }

            super.uncaughtException(param1, param2);
         } catch (ThreadDeath var18) {
            throw var18;
         } catch (Throwable var19) {
         } finally {
            synchronized (this) {
               this.reporting = false;
            }
         }
      } else {
         super.uncaughtException(param1, param2);
      }
   }
}
