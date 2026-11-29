package com.preemptive.dasho.android;

import com.preemptive.dasho.android.dex.instructions.AndroidToolRunner;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.engine.DashOClassPool;
import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.support.io.DestinationWriter;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.support.logging.ReportGenerator;
import com.preemptive.dasho.engine.TransformationStep;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.io.IOException;

public class ApkProtectionStep
extends TransformationStep {
    private DestinationWriter apkTransformer;
    private File apkDirectory = FileUtils.createTempDirectory("dasho_apk");
    private AndroidToolRunner signer;

    public ApkProtectionStep(LogPrintStream param1, ClassRepository param2, ProjectConfig param3, ReportGenerator param4, DashOClassPool param5) throws IOException {
        super(param1, param2, param3, param4);
        this.apkTransformer = new DestinationWriter(param1, param2, param3, param4, this.apkDirectory, param5);
        this.signer = new AndroidToolRunner(PlatformUtils.getInstance(), param3, param1, DashoInstallation.getInstance());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void execute() throws IOException, DashOException {
        File v3;
        boolean v1;
        block7: {
            File v4;
            block10: {
                block6: {
                    block9: {
                        block8: {
                            File file;
                            boolean v2;
                            block5: {
                                block4: {
                                    block3: {
                                        v1 = this.config.isStringEncryptionEnabled();
                                        v2 = this.config.isMavenProject();
                                        if (v1 && !v2) {
                                            throw new DashOError("Zip Align must be disabled when not signing the apk.");
                                        }
                                        v3 = null;
                                        try {
                                            this.apkTransformer.execute();
                                            v4 = this.config.getResourceDirectory();
                                            if (!v1) break block3;
                                            break block4;
                                        }
                                        catch (Throwable v6) {
                                            FileUtils.deleteQuietly(this.apkDirectory);
                                            if (!v1) throw v6;
                                            FileUtils.deleteQuietly(v3);
                                            throw v6;
                                        }
                                    }
                                    file = v4;
                                    break block5;
                                }
                                file = File.createTempFile("dasho_apk", "-unaligned.apk");
                            }
                            if ((v3 = file).exists() && !v3.delete()) break block6;
                            this.signer.extractArchive(v3, this.apkDirectory, this.apkTransformer.getApkClassesFile(), this.config.isOptimizationEnabled());
                            if (!v2) break block7;
                            boolean v5 = FileUtils.hasExtension(this.config.getAndroidSdkPath(), "apksigner");
                            if (!v1) break block8;
                            if (!v5) break block9;
                            break block10;
                        }
                        this.isDirectory(v3);
                        break block7;
                    }
                    this.isDirectory(v3);
                    this.signer.moveFile(v3, v4);
                    break block7;
                }
                throw new DashOException("Unable write configured APK: " + v3.toString());
            }
            this.signer.moveFile(v3, v4);
            this.isDirectory(v4);
        }
        FileUtils.deleteQuietly(this.apkDirectory);
        if (!v1) return;
        FileUtils.deleteQuietly(v3);
    }
}
