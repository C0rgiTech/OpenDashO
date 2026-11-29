/*
 * Reconstructed from DashO 12.9.0 (build 12583).
 *
 * Upstream keeps this launcher in the unnamed package; it lives here so that the
 * whole source tree is package-qualified and can be referenced like any other
 * class. The licence identity strings ("DashOPro", "DashOProEval", ...) are
 * produced by ProductInfo.getMainClassName(...) and are unrelated to this move.
 */
package com.preemptive.dasho.launcher;

import com.preemptive.dasho.gui.controls.JavaCompatibilityChecker;
import com.preemptive.dasho.app.licensing.LicenseFile;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.engine.protection.ShelfLifeKeyReader;
import com.preemptive.dasho.engine.protection.ShelfLifeToken;
import com.preemptive.dasho.project.rules.TokenGeneratorOptions;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.security.GeneralSecurityException;
import java.util.Date;
import java.util.Map;
import java.util.Properties;

public class TokenGenerator {
    private final LogPrintStream log = new LogPrintStream((OutputStream)System.out, System.err);
    private final TokenGeneratorOptions commandLine = new TokenGeneratorOptions(this.log);

    public static void main(String[] param0) {
        new TokenGenerator().run(param0);
    }

    private TokenGenerator() {
    }

    private final void run(String[] param1) {
        JavaCompatibilityChecker.reportUnsupported(false);
        JavaCompatibilityChecker.checkVersion(this.log);
        this.commandLine.parseArguments(param1);
        if (this.commandLine.isHelpRequested()) {
            this.commandLine.printUsage();
            System.exit(0);
        }
        if (this.commandLine.hasError()) {
            System.exit(1);
        }
        if (this.commandLine.generateOnly) {
            this.printHelp();
            return;
        }
        this.printUsage();
    }

    private final void printUsage() {
        String v3;
        LicenseFile v4;
        ShelfLifeKeyReader v1 = null;
        try {
            v1 = new ShelfLifeKeyReader(this.commandLine.keyFile);
        }
        catch (GeneralSecurityException v2) {
            this.log.println("Invalid key file");
            this.log.printErrorException(v2);
            System.exit(1);
        }
        catch (IOException v2) {
            this.log.println("Cannot read key file " + this.commandLine.keyFile.getPath());
            this.log.printErrorException(v2);
            System.exit(1);
        }
        ShelfLifeToken v2 = new ShelfLifeToken(v1);
        if (this.commandLine.expirationDate == null) {
            v2.setExpirationPeriod(this.commandLine.expirationPeriod);
        } else {
            v2.setExpirationDate(this.commandLine.expirationDate);
        }
        if (this.commandLine.warningDate != null) {
            v2.setWarningDate(this.commandLine.warningDate);
        } else if (this.commandLine.warningPeriod > 0) {
            v2.setWarningPeriod(this.commandLine.warningPeriod);
        }
        v2.setProperties(this.commandLine.tokenProperties);
        if (!v2.isExpired()) {
            this.log.println("Conflicting dates/periods");
            System.exit(1);
        }
        if ((v4 = LicenseFile.readFromString(new Date(), v3 = v2.getShelfLifeId())) == null) {
            this.log.println("Unable to create valid token");
            System.exit(1);
        }
        if (this.log.isVerboseEnabled()) {
            TokenGenerator.execute(this.log, v4);
        }
        if (this.commandLine.tokenFile != null) {
            if (this.isValidOption(v3)) return;
            System.exit(1);
            return;
        }
        if (this.log.isVerboseEnabled()) {
            this.log.print("Token: ");
        }
        this.log.println(v3);
    }

    private final void printHelp() {
        LicenseFile v1 = this.commandLine.tokenFile == null ? LicenseFile.readFromReader(new Date(), new InputStreamReader(System.in)) : LicenseFile.readFromFile(new Date(), this.commandLine.tokenFile);
        if (v1 == null) {
            this.log.println("Unable to read " + (this.commandLine.tokenFile == null ? " token" : this.commandLine.tokenFile.getPath()));
            System.exit(1);
        }
        TokenGenerator.execute(this.log, v1);
    }

    /*
     * Exception decompiling
     */
    private final boolean isValidOption(String param1) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Back jump on a try block [egrp 1[TRYBLOCK] [3 : 74->81)] java.io.IOException
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op02WithProcessedDataAndRefs.insertExceptionBlocks(Op02WithProcessedDataAndRefs.java:2283)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:415)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        FileOutputStream v2 = null;
        try {
            v2 = new FileOutputStream(this.commandLine.tokenFile);
            v2.write(param1.getBytes());
            v2.close();
            return true;
        }
        catch (FileNotFoundException v3) {
            this.log.println("Cannot create output file " + this.commandLine.tokenFile.getPath());
            this.log.printErrorException(v3);
            return false;
        }
        catch (IOException v4) {
            this.log.print("Error writing to output file " + this.commandLine.tokenFile.getPath());
            this.log.printErrorException(v4);
            return false;
        }
        finally {
            if (v2 != null) {
                try {
                    v2.close();
                }
                catch (IOException iOException) {
                }
            }
        }
    }

    private static void execute(LogPrintStream param0, LicenseFile param1) {
        Properties v62;
        Date v5;
        if (param0.isEnabled()) {
            param0.println("ID: " + param1.getLicenseId());
        }
        Date v2 = param1.getIssueDate();
        int v3 = param1.getLicenseVersion();
        boolean v4 = param1.isEvaluation();
        param0.println("Expires on: " + v2);
        param0.println("Expires in: " + v3 + " days");
        if (param0.isEnabled()) {
            param0.println("Expired: " + v4);
        }
        if ((v5 = param1.getExpirationDate()) != null) {
            param0.println("Warning starts on: " + v5);
            if (param0.isEnabled()) {
                param0.println("In warning period: " + v5);
            }
        }
        if (!(v62 = param1.getProperties()).isEmpty()) {
            for (Map.Entry<Object, Object> v8 : v62.entrySet()) {
                param0.println(v8.getKey() + "=" + v8.getValue());
            }
        }
    }
}

