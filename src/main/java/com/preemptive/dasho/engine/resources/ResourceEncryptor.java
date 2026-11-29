package com.preemptive.dasho.engine.resources;

import com.preemptive.dasho.app.analytics.AnalyticsEventSender;
import com.preemptive.dasho.engine.resources.ResourceMapConfiguration;
import com.preemptive.dasho.app.CommandLineOptions;
import com.preemptive.dasho.support.time.CurrentDateProvider;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.support.io.EncryptingOutputStream;
import com.preemptive.dasho.support.io.FileAccessFactory;
import com.preemptive.dasho.support.logging.FileProcessingException;
import com.preemptive.dasho.support.io.FileUtilities;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.project.model.JarEntryFilter;
import com.preemptive.dasho.gui.controls.JavaCompatibilityChecker;
import com.preemptive.dasho.app.licensing.License;
import com.preemptive.dasho.app.licensing.LicenseManager;
import com.preemptive.dasho.app.licensing.LicenseVerifier;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.io.OutputStreamWrapper;
import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.bytecode.analysis.StacklessException;
import com.preemptive.dasho.app.UserPreferences;
import com.preemptive.dasho.cryptlib.EncryptionException;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.SchemaException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Properties;
import java.util.Set;
import java.util.regex.PatternSyntaxException;

public class ResourceEncryptor {
    private final ProductInfo productInfo;
    private final File outputDir;
    private final File inputDir;
    private final LogPrintStream logStream;
    private ResourceMapConfiguration resourceMap;
    private final Set<String> skippedNames = new HashSet<String>();
    private final OutputStreamWrapper cipher;
    private boolean copyAssets;
    private boolean verbose;
    private static final String ENCRYPT_ASSETS_PROPERTY = "EncryptAssets";
    private static final String ENCRYPT_RAW_RESOURCES_PROPERTY = "EncryptRawResources";
    private static final String RESOURCE_NUMBER_PROPERTY = "Number";

    private ResourceEncryptor(ProductInfo param12, File param2, File param3, String param4, LogPrintStream param5) {
        this.productInfo = param12;
        this.outputDir = param2;
        this.inputDir = param3;
        this.logStream = param5;
        this.cipher = param1 -> {
            try {
                return new EncryptingOutputStream(param1, "AES/CBC/PKCS5Padding", param4);
            }
            catch (EncryptionException | IOException v2) {
                DashOError dashOError = new DashOError("Unable to encrypt resource file", v2);
                throw dashOError;
            }
        };
    }

    public static void runTask(ProductInfo param0, String[] param1) {
        JavaCompatibilityChecker.reportUnsupported(false);
        int v2 = ResourceEncryptor.encryptProject(param0, param1);
        if (v2 != 0) {
            System.exit(v2);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   private static int encryptProject(ProductInfo param0, String[] param1) {
      long v2 = System.currentTimeMillis();
      var v4 = new LogPrintStream(System.out, System.err);
      System.setOut(v4);

      byte v7;
      try {
         var v5 = new CommandLineOptions(v4);
         v5.parseArguments(param1);
         if (v5.hasError()) {
            v5.printOptionList(System.err);
            return 1;
         }

         if (v5.isHelpRequested()) {
            v5.printOptionList(System.out);
            return 0;
         }

         if (v5.isPrintStackTraces()) {
            setupLogging(param0, v4, true);
            return 0;
         }

         if (v5.getProjectFile() == null || v5.getUsageText() == null) {
            v5.printOptionList(System.err);
            return 1;
         }

         try {
            var v6 = v5.getOptionName();
            DashoCommandRuntime.initializeAndroidSupport(v6, v4);
            ResourceEncryptor var14 = new ResourceEncryptor(param0, new File(v6), v5.getProjectFile(), v5.getUsageText(), v4);
            return var14.encryptResources();
         } catch (DashOError | IOException var12) {
            v4.println("Error encrypting resources: " + var12.getMessage());
            v4.printErrorException(var12);
            v7 = -11;
         }
      } finally {
         v4.verbose(String.format("Encryption took %dms.", System.currentTimeMillis() - v2));
      }

      return v7;
   }

    private static void setupLogging(ProductInfo param0, LogPrintStream param1, boolean param2) {
        if (param2 || param1.isVerboseEnabled() || ResourceEncryptor.isShowMeTheHeader()) {
            param1.printf("PreEmptive Protection Resource Encrypter v%s%n", param0.getVersionWithBuild());
            param1.printf("Copyright 2020-%d PreEmptive Solutions, LLC. All Rights Reserved%n", param0.getReleaseYear());
            param1.print("Use of this software constitutes acceptance of the accompanying license agreement.");
        }
    }

   private final int encryptResources() throws IOException {
      setupLogging(this.productInfo, this.logStream, false);
      var v1 = new Project(this.outputDir);
      v1.setInstrumented(true);

      try {
         v1.read();
      } catch (SchemaException var11) {
         throw new IOException("Could not read project: " + this.outputDir, var11);
      }

      this.parseResourceMap();
      FileUtilities.deleteRecursively(this.resourceMap.getOutputDirectory());
      this.copyAssets = v1.isOptionForDefault7();
      this.verbose = v1.isOptionForDefault2();
      if (v1.isOptionForDefault() && (this.copyAssets || this.verbose)) {
         AnalyticsEventSender.setCompanyId(this.productInfo.getProductKey());
         AnalyticsEventSender.setChannelId(this.productInfo.getApplicationIdForLicense());
         AnalyticsEventSender.setApplicationId(this.productInfo.getMainClassNameForLicense());
         AnalyticsEventSender.setEndpoint(this.productInfo.getVersionWithBuild());

         try {
            var v2 = PlatformUtils.getInstance();
            var v3 = v2.getLibraryName("DASHO_LICENSE");
            AnalyticsEventSender.setEnabled(UserPreferences.applyTelemetryOptOut(this.logStream));
            if (v3 != null) {
               AnalyticsEventSender.setOfflineEndpoint(License.parsePair(v3).getLeft());
            } else {
               DashoInstallation.copyFrom(new DashoInstallation(v2, System.getProperties(), this.productInfo, new FileAccessFactory()));
               License v4 = new LicenseManager(
                     this.productInfo, this.logStream, null, PlatformUtils.getInstance(), new LicenseVerifier(), new CurrentDateProvider()
                  )
                  .getLicense();
               if (v4 == null) {
                  AnalyticsEventSender.setEnabled(false);
               } else {
                  AnalyticsEventSender.setOfflineEndpoint(v4.getLicenseId());
                  if (v4.isEvaluation()) {
                     AnalyticsEventSender.setEnabled(true);
                  }
               }
            }
         } catch (StacklessException var10) {
            AnalyticsEventSender.setEnabled(false);
         }

         AnalyticsEventSender.shutdown();

         try {
            AnalyticsEventSender.flushQueue();
            var var14 = new JarEntryFilter(v1.getRenamingIncludeList(), v1.getRenamingExcludeList(), true);
            var var15 = new JarEntryFilter(v1.getStringEncryptIncludeList(), v1.getStringEncryptExcludeList(), false);
            this.copyAssetsToOutput(var14, var15);
            if (this.copyAssets) {
               var var16 = this.encryptAssetsDir(var14);
               if (var16 > 0) {
                  AnalyticsEventSender.trackPageView("EncryptAssets", this.loadProperties(var16));
               }
            }

            if (this.verbose) {
               this.collectRawResources();
               var var17 = this.encryptResDir(var15);
               if (var17 > 0) {
                  AnalyticsEventSender.trackPageView("EncryptRawResources", this.loadProperties(var17));
               }
            }
         } catch (PatternSyntaxException var12) {
            throw new DashOError("Invalid regular expression.", var12);
         } finally {
            AnalyticsEventSender.refreshOptIn();
         }

         return 0;
      } else {
         return 0;
      }
   }

   private final void parseResourceMap() {
      this.logStream.warn("Parsing resource map...");
      var v1 = new ResourceMapSettingsFile();

      try {
         try (FileInputStream v2 = new FileInputStream(this.inputDir);
              InputStreamReader v4 = new InputStreamReader(v2)) {
            this.resourceMap = v1.parse(v4);
         }
      } catch (FileProcessingException var37) {
         throw new DashOError("Resource map file is not properly formatted JSON.");
      } catch (IOException var38) {
         throw new DashOError("Error reading resource map: " + var38.getMessage(), var38);
      } catch (IllegalStateException var39) {
         throw new DashOError("Resource map is not valid: " + var39.getMessage(), var39);
      }
   }

   private final void copyAssetsToOutput(JarEntryFilter param1, JarEntryFilter param2) throws IOException {
      var v3 = this.resourceMap.getOutputDirectory();
      FileUtils.validateDirectory(v3);
      boolean v4 = false;

      for (File v6 : this.resourceMap.getLibraries()) {
         if (v6.exists()) {
            if (!v4) {
               v4 = true;
               this.logStream.warn("Copying resources...");
            }

            if (this.verbose) {
               this.recordNumberMapping(v6, param2);
            }
         }
      }

      v4 = false;

      for (File var9 : this.resourceMap.getSources()) {
         if (var9.exists()) {
            if (!v4) {
               v4 = true;
               this.logStream.warn("Copying assets...");
            }

            if (this.copyAssets) {
               this.encryptResourceFile(var9, new File(this.resourceMap.getOutputDirectory(), "assets"), param1, "");
            }
         }
      }
   }

   private final void recordNumberMapping(File param1, JarEntryFilter param2) throws IOException {
      for (File v6 : FileUtils.nullSafe(param1.listFiles())) {
         if (v6.isDirectory()) {
            var v7 = v6.getName();
            if (v7.startsWith("raw")) {
               this.encryptResourceFile(v6, new File(this.resourceMap.getOutputDirectory(), "res/" + v7), param2, "");
            } else {
               FileUtilities.copyFile(v6, new File(this.resourceMap.getOutputDirectory(), "res/" + v7));
            }
         }
      }
   }

   private final void encryptResourceFile(File param1, File param2, JarEntryFilter param3, String param4) throws IOException {
      if (param1.exists()) {
         FileUtils.validateDirectory(param2);

         for (File v8 : FileUtils.nullSafe(param1.listFiles())) {
            var v9 = new File(param2, v8.getName());
            if (v8.isDirectory()) {
               if (param3.isCaseSensitive()) {
                  this.encryptResourceFile(v8, v9, param3, param3.expandEntryName(param4, v9));
               }
            } else if (!param3.matchesEntry(v8.getName(), param4)) {
               FileUtilities.copyEntry(v8, v9);
            }
         }
      }
   }

    private final void collectRawResources() {
        Iterator<File> v1 = this.resourceMap.getResources().iterator();
        while (true) {
            String[] v3;
            if (v1.hasNext()) {
                File v2 = v1.next();
                if (!v2.exists() || !v2.isDirectory() || (v3 = v2.list((param0, param1) -> param1.startsWith("raw"))) == null) {
                    continue;
                }
            } else {
                return;
            }
            this.skippedNames.addAll(Arrays.asList(v3));
        }
    }

    private final int encryptAssetsDir(JarEntryFilter param1) throws IOException {
        int v2 = 0;
        Iterator<File> v3 = this.resourceMap.getClasses().iterator();
        while (v3.hasNext()) {
            File v4 = v3.next();
            v2 += this.encryptFile(v4, new File(this.resourceMap.getOutputDirectory(), "assets"), param1, "");
        }
        return v2;
    }

    private final int encryptResDir(JarEntryFilter param1) throws IOException {
        int v2 = 0;
        Iterator<String> v3 = this.skippedNames.iterator();
        while (v3.hasNext()) {
            String v4 = v3.next();
            Iterator<File> v5 = this.resourceMap.getResources().iterator();
            while (v5.hasNext()) {
                File v6 = v5.next();
                File v7 = new File(v6, v4);
                v2 += this.encryptFile(v7, new File(this.resourceMap.getOutputDirectory(), "res/" + v4), param1, "");
            }
        }
        return v2;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   private final int encryptFile(File param1, File param2, JarEntryFilter param3, String param4) throws IOException {
      if (!param1.exists()) {
         return 0;
      } else {
         int v5 = 0;
         FileUtils.validateDirectory(param2);

         for (File v9 : FileUtils.nullSafe(param1.listFiles())) {
            var v10 = new File(param2, v9.getName());
            if (v9.isDirectory()) {
               if (param3.isCaseSensitive()) {
                  v5 += this.encryptFile(v9, v10, param3, param3.expandEntryName(param4, v10));
               }
            } else if (param3.matchesEntry(v9.getName(), param4) && !v10.exists()) {
               try (FileOutputStream v11 = new FileOutputStream(v10);
                    OutputStream v13 = this.cipher.wrap(v11)) {
                  v5++;
                  this.logStream.verbose("Encrypting " + v9.getName() + "...");
                  FileUtilities.writeToStream(v9, v13);
               }
            }
         }

         return v5;
      }
   }

    private final Properties loadProperties(int param1) {
        Properties v2 = new Properties();
        v2.put("Number", (Object)param1);
        return v2;
    }

    private static boolean isShowMeTheHeader() {
        return System.getProperty("SHOW_ME_THE_HEADER") != null;
    }
}
