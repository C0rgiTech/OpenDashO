package com.preemptive.dasho.support.io;

import com.preemptive.dasho.project.rules.ExtensionFileFilter;
import java.io.File;
import java.util.Locale;

public enum ArchiveType {
    NONE(null),
    DIRECTORY(null),
    OTHER(null),
    JAR(".jar"),
    ZIP(".zip"),
    APK(".apk"),
    AAR(".aar"),
    JMOD(".jmod"),
    WAR(".war"),
    AAB(".aab"),
    UNRECOGNIZED(null);

    private final String extension;

    private ArchiveType(String param3) {
        this.extension = param3;
    }

   public static ArchiveType create(File param0) {
      if (param0 == null) {
         return NONE;
      } else if (!param0.isDirectory()) {
         var var6 = param0.getName().toLowerCase(Locale.ROOT);

         for (ArchiveType v5 : values()) {
            if (v5.extension != null && var6.endsWith(v5.extension)) {
               return v5;
            }
         }

         return UNRECOGNIZED;
      } else {
         var v1 = param0.listFiles(ExtensionFileFilter.JMOD_FILTER);
         return v1 != null && v1.length != 0 ? OTHER : DIRECTORY;
      }
   }
}
