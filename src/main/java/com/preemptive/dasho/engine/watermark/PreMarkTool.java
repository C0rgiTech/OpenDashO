package com.preemptive.dasho.engine.watermark;

import com.preemptive.dasho.support.crypto.AesCipherHelper;
import com.preemptive.dasho.support.text.CombinationCodec;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.validation.LegacyFeatureChecker;
import com.preemptive.dasho.app.licensing.License;
import com.preemptive.dasho.app.licensing.LicenseBannerPrinter;
import com.preemptive.dasho.app.licensing.LicenseOption;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.app.licensing.ProductInfo;
import com.preemptive.dasho.support.text.TextCodec2;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

public class PreMarkTool
extends LicenseOption<PremarkCommandLine> {
    private CombinationCodec watermarkCodec;
    public boolean markRequested;
    public boolean readRequested;
    public boolean truncate;
    public String inputPath;
    public String outputPath;
    public String watermarkString;
    private String passphrase;
    public TextCodec2 charMap;

    public PreMarkTool(ProductInfo param1) {
        this(param1, new LogPrintStream((OutputStream)System.out, System.err));
    }

    public PreMarkTool(ProductInfo param1, LogPrintStream param2) {
        super(param1, param2);
        DashoCommandRuntime.setProductInfo(param1, param2);
    }

    @Override
    @NonNull
    public PremarkCommandLine parseArguments(String ... param1) {
        return this.createTask(param1);
    }

    @Override
    public int getArgumentCount(PremarkCommandLine param1) {
        return this.runTask(param1);
    }

    @Override
    public Integer readIntegerOption(PremarkCommandLine param1) {
        return this.precheck(param1);
    }

    public String getDescription() {
        return "the premark tool";
    }

    @NonNull
    public PremarkCommandLine createTask(String ... param1) {
        PremarkCommandLine v2 = new PremarkCommandLine(this.licenseString);
        v2.parseArguments(param1);
        return v2;
    }

    public Integer precheck(PremarkCommandLine param1) {
        if (param1.hasError()) {
            return 1;
        }
        if (param1.isHelpRequested()) {
            param1.printUsage();
            return 0;
        }
        return null;
    }

    @Override
    public boolean handleVersionRequest(PremarkCommandLine param1) {
        if (param1.isPrintStackTraces()) {
            LicenseBannerPrinter v2 = new LicenseBannerPrinter(License.getInstance());
            v2.printBanner(this.licenseString, this.getVersionString(), this.productInfo.getReleaseYear());
            return true;
        }
        return false;
    }

    public int runTask(PremarkCommandLine param1) {
        LicenseBannerPrinter v2 = new LicenseBannerPrinter(License.getInstance());
        if (!this.licenseString.isPrintStackTraces()) {
            v2.printBanner(this.licenseString, this.getVersionString(), this.productInfo.getReleaseYear());
        }
        param1.printSettings();
        this.markRequested = param1.markWatermark;
        this.readRequested = param1.readWatermark;
        this.truncate = param1.truncate;
        this.inputPath = param1.inputFile;
        this.outputPath = param1.outputFile;
        this.watermarkString = param1.watermarkString;
        this.setPassphrase(param1.passphrase);
        this.charMap = param1.charMap;
        try {
            return this.watermark();
        }
        catch (DashOException | IOException v3) {
            throw new DashOError("Error occurred during watermarking", v3);
        }
    }

    public int watermark() throws DashOException, IOException {
        LegacyFeatureChecker.reportLicenseState(this.licenseString);
        TextCodec2 v0 = this.charMap == null ? TextCodec2.defaultCodec() : this.charMap;
        AesCipherHelper v1 = this.hasPassphrase() ? new AesCipherHelper(this.passphrase) : null;
        this.watermarkCodec = new CombinationCodec(v0, v1);
        this.watermarkCodec.log = this.licenseString;
        File v2 = null;
        try {
            v2 = new File(this.inputPath);
            if (!v2.exists()) {
                throw new DashOError("Input file " + this.inputPath + " not found");
            }
            boolean v3 = v2.isDirectory() || this.inputPath.endsWith(".jar") || this.inputPath.endsWith(".war");
            if (!v3) {
                throw new DashOError("Input must be a Jar or War archive");
            }
        } catch (DashOError v6) {
            throw v6;
        } catch (Exception v6) {
            throw new DashOException("Error encountered opening input file " + this.inputPath, v6);
        }
        if (this.markRequested) {
            if (this.watermarkString == null) {
                throw new DashOException("Watermark string cannot be null");
            }
            int v4 = v0.getMaxEncodedLength(this.watermarkString);
            if (v4 >= 0) {
                throw new DashOException("Watermark contains character at " + v4 + " incompatible with encoding " + v0.getCodecName() + ". Characters restricted to [" + v0.getCharacterSetName() + "]");
            }
            File v5 = FileUtils.toCanonicalFileFromPath(this.outputPath);
            if (!this.licenseString.isPrintStackTraces()) {
                this.licenseString.print("Watermarking ");
                this.licenseString.println(v5.getPath());
                this.licenseString.println();
            }
            this.writeWatermarkedJar(v2, v5);
            if (!this.licenseString.isPrintStackTraces()) {
                this.licenseString.println("Watermarking finished.");
            }
        } else if (this.readRequested) {
            if (!this.licenseString.isPrintStackTraces()) {
                this.licenseString.println("Extracting watermark string...");
                this.licenseString.println();
            }
            this.readWatermark(v2);
        }
        return 0;
    }
    public void setPassphrase(String param1) {
        this.passphrase = param1 != null && param1.length() != 0 ? param1 : null;
    }

    private final String getVersionString() {
        return "PreMark(tm) v" + this.productInfo.getVersionWithBuild();
    }

    private final boolean hasPassphrase() {
        if (this.passphrase == null) return false;
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final int writeWatermarkedJar(File param1, File param2) throws IOException, DashOException {
        JarFile v3 = new JarFile(param1, false);
        FileOutputStream v11 = null;
        JarOutputStream v12 = null;
        try {
            Map v4 = new HashMap();
            List v5 = new ArrayList();
            ArrayList<String> v6 = new ArrayList<String>();
            Enumeration v7 = v3.entries();
            while (v7.hasMoreElements()) {
                JarEntry v8 = (JarEntry)v7.nextElement();
                String v9 = v8.getName();
                if (!v9.startsWith("META-INF/")) {
                    v4.put(v9, v8);
                    v6.add(v9);
                    continue;
                }
                if (v9.equals("META-INF/MANIFEST.MF")) continue;
                v5.add(v8);
            }
            int v14 = this.watermarkCodec.getByteLength(v6.size());
            int[] v15 = new int[1];
            byte[] v10 = this.watermarkCodec.decodeBytes(this.watermarkString, v14, this.truncate, v15);
            if (!this.truncate && v10 == null) {
                if (v14 <= 1) {
                    throw new DashOException("File " + this.inputPath + " cannot hold any size watermark string");
                }
                throw new DashOException("File " + this.inputPath + " cannot hold the watermark string.  Shorten the string by " + v15[0] + " bytes");
            }
            if (this.markRequested && v10 != null) {
                v6 = this.watermarkCodec.encodeItems(v10, v6);
            }
            v11 = new FileOutputStream(param2);
            if (v3.getManifest() == null) {
                v12 = new JarOutputStream(new BufferedOutputStream(v11));
            } else {
                v12 = new JarOutputStream(new BufferedOutputStream(v11), v3.getManifest());
            }
            for (Object v16 : v5) {
                this.copyEntry(v3, (JarEntry)v16, v12);
            }
            for (int v13 = 0; v13 < v6.size(); ++v13) {
                this.copyEntry(v3, (JarEntry)v4.get(v6.get(v13)), v12);
            }
        } finally {
            if (v12 != null) {
                try {
                    v12.close();
                } catch (Exception v17) {
                }
            }
            if (v11 != null) {
                try {
                    v11.close();
                } catch (IOException v18) {
                }
            }
            try {
                v3.close();
            } catch (IOException v19) {
            }
        }
        return 0;
    }
    private final void copyEntry(JarFile param1, JarEntry param2, JarOutputStream param3) throws IOException {
        InputStream v4 = null;
        int v6;
        byte[] v5;
        try {
            v4 = param1.getInputStream(param2);
            v5 = new byte[1024];
            param3.putNextEntry(param2);
            while ((v6 = v4.read(v5)) != -1) {
                param3.write(v5, 0, v6);
            }
            param3.closeEntry();
        }
        finally {
            if (v4 != null) {
                try {
                    v4.close();
                }
                catch (IOException iOException) {}
            }
        }
    }

    private final void readWatermark(File param1) throws DashOException {
        JarFile v2 = null;
        try {
            v2 = new JarFile(param1, false);
            ArrayList<String> v3 = new ArrayList<String>();
            Enumeration v4 = v2.entries();
            while (v4.hasMoreElements()) {
                JarEntry v5 = (JarEntry)v4.nextElement();
                String v6 = v5.getName();
                if (v6.startsWith("META-INF/")) continue;
                v3.add(v6);
            }
            String v7 = this.watermarkCodec.encode(v3);
            if (this.licenseString.isPrintStackTraces()) {
                this.licenseString.println(v7);
            } else {
                this.licenseString.println("      File      :   " + param1);
                if (v7.length() == 0) {
                    this.licenseString.println("      The input does not appear to have a watermark.");
                } else {
                    this.licenseString.println("      Watermark :   " + v7);
                }
            }
        } catch (Exception v13) {
            throw new DashOException("Could not extract watermark from " + param1, v13);
        } finally {
            if (v2 != null) {
                try {
                    v2.close();
                } catch (IOException v12) {
                }
            }
        }
    }
}
