package com.preemptive.dasho.engine;

import com.preemptive.dasho.android.AndroidSdkVersionsMessage;
import com.preemptive.dasho.support.io.ArchiveType;
import com.preemptive.dasho.bytecode.attributes.AttributeSelection2;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.attributes.DebugInfoConfig;
import com.preemptive.dasho.support.logging.MaxClassVersionMessage;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.bytecode.attributes.RemoveAttributeInfoMessage;
import com.preemptive.dasho.bytecode.attributes.RemoveDebuggingInfoMessage;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.util.Collections;
import java.util.List;

public class PostProcessTask
implements Runnable {
    private final ProjectConfig config;
    private final DashOClassPool log;

    public PostProcessTask(ProjectConfig param1, DashOClassPool param2) {
        this.log = param2;
        this.config = param1;
    }

   public void run() {
      boolean v1 = false;
      boolean v2 = false;
      boolean v3 = false;
      boolean v4 = false;
      boolean v5 = this.config.isKotlinProject();
      boolean v6 = this.config.isMultiReleaseJar();
      boolean v7 = this.config.isSealedJar();
      boolean v8 = this.config.isSignedJar();

      for (File v10 : this.config.getPathEntries()) {
         if (v10.exists()) {
            switch (ArchiveType.create(v10)) {
               case DIRECTORY:
                  v1 = true;
                  break;
               case JAR:
                  v2 = true;
                  break;
               case ZIP:
                  v3 = true;
                  break;
               case APK:
                  v4 = true;
            }
         }
      }

      if (v1) {
         TaskProgressReporter.reportError(Messages.INPUT_TYPE_DIRECTORY);
      }

      if (v2) {
         TaskProgressReporter.reportError(Messages.INPUT_TYPE_JAR);
      }

      if (v3) {
         TaskProgressReporter.reportError(Messages.INPUT_TYPE_ZIP);
      }

      var var16 = false;
      if (v4) {
         TaskProgressReporter.reportError(Messages.INPUT_TYPE_APK);
         var16 = true;
      } else {
         List<File> var17;
         try {
            var17 = this.config.getModifiedEntries();
         } catch (com.preemptive.exception.DashOException var15) {
            var17 = Collections.emptyList();
         }

         for (File v12 : var17) {
            if (v12.getName().equalsIgnoreCase("android.jar")) {
               var16 = true;
               break;
            }
         }
      }

      if (var16) {
         TaskProgressReporter.reportError(Messages.INPUT_TYPE_ANDROID_PROJECT);
         if (!v4) {
            TaskProgressReporter.reportError(
               new AndroidSdkVersionsMessage(this.config.getProperty("${min.sdk.api:-}"), this.config.getProperty("${target.sdk.api:-}"))
            );
         }
      } else {
         TaskProgressReporter.reportError(new MaxClassVersionMessage(this.log.size()));
      }

      if (v8) {
         TaskProgressReporter.reportError(Messages.SPRING_BOOT_HANDLER_USED);
      }

      if (v5) {
         TaskProgressReporter.reportError(Messages.INPUT_TYPE_WAR);
      }

      if (v6) {
         TaskProgressReporter.reportError(Messages.AN_INPUT_IS_CONFIGURED_TO_USE_THE_LIBRARY_HANDLER_TYPE);
      }

      if (v7) {
         TaskProgressReporter.reportError(Messages.AN_INPUT_IS_CONFIGURED_TO_USE_THE_EXTENSIBLE_LIBRARY_HANDLER_TYPE);
      }

      switch (this.config.getPlatformConfig()) {
         case UNUSED:
            TaskProgressReporter.reportError(Messages.REMOVE_UNUSED_MEMBERS_ON);
            break;
         case NONE:
            TaskProgressReporter.reportError(Messages.REMOVE_UNUSED_MEMBERS_OFF);
            break;
         case UNUSED_NON_PUBLIC:
            TaskProgressReporter.reportError(Messages.REMOVE_UNUSED_MEMBERS_NON_PUBLICS_ONLY);
      }

      var var18 = this.config.getMappingConfig();
      if (!var18.isNoneSelected()) {
         TaskProgressReporter.reportError(new RemoveDebuggingInfoMessage(var18));
      }

      var var19 = this.config.getNamingConfig();
      if (!var19.isNoneSelected()) {
         TaskProgressReporter.reportError(new RemoveAttributeInfoMessage(var19));
      }

      var var20 = new ClassName("x.x");
      var v13 = this.config.getRenamedFieldName(var20, var20);
      if (v13 != null && v13.length() > 0) {
         TaskProgressReporter.reportError(Messages.CONST_POOL_TAG);
      }

      var v14 = this.config.getRenamedMethodName(var20, var20);
      if (v14 != null && v14.length() > 0) {
         TaskProgressReporter.reportError(Messages.SOURCE_FILE_VALUE);
      }
   }
}
