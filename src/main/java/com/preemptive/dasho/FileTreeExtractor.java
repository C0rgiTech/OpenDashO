package com.preemptive.dasho;

import com.preemptive.dasho.ArchiveEntryStreamFilter;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.ZipEntryFilter;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.zip.ZipFile;

public class FileTreeExtractor {
    public static void copyTree(File param0, final File param1, final FileFilter param2, final ArchiveEntryStreamFilter param3) throws IOException {
        try {
            param0.listFiles(new FileFilter(){

                @Override
                public boolean accept(File param12) {
                    if (param2 != null) {
                        if (!param2.accept(param12)) return false;
                    }
                    try {
                        String v2 = param12.getName();
                        if (!param12.isDirectory()) {
                            FileTreeExtractor.copyFile(param12, new File(param1, v2), param3);
                            return false;
                        }
                        FileTreeExtractor.copyTree(param12, new File(param1, v2), param2, param3);
                        return false;
                    }
                    catch (IOException v2) {
                        throw new UndeclaredThrowableException(v2);
                    }
                }
            });
            return;
        }
        catch (UndeclaredThrowableException v4) {
            throw (IOException)v4.getCause();
        }
    }

    public static void copyDirectory(File param0, final File param1, final FileFilter param2, final ArchiveEntryStreamFilter param3) throws IOException {
        String v4 = param0.getName();
        int v5 = v4.indexOf(42);
        if (v5 < 0) {
            throw new IOException("Error parsing wildcard expression - wildcards in directory not supported: " + param0.getPath());
        }
        final String v6 = v4.substring(0, v5);
        final String v7 = v4.substring(v5 + 1);
        try {
            param0.getParentFile().listFiles(new FileFilter(){

                @Override
                public boolean accept(File param12) {
                    try {
                        if (param12.isDirectory()) return false;
                        String v2 = param12.getName();
                        if (!v2.startsWith(v6)) return false;
                        if (!v2.endsWith(v7)) return false;
                        if (param2 != null) {
                            if (!param2.accept(param12)) return false;
                        }
                        FileTreeExtractor.copyFile(param12, new File(param1, v2), param3);
                        return false;
                    }
                    catch (IOException v2) {
                        throw new UndeclaredThrowableException(v2);
                    }
                }
            });
            return;
        }
        catch (UndeclaredThrowableException v8) {
            throw (IOException)v8.getCause();
        }
    }

    /*
     * Exception decompiling
     */
    public static void extractZip(ZipFile param0, File param1, ZipEntryFilter param2, ArchiveEntryStreamFilter param3) throws IOException {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * java.lang.IllegalStateException: Backjump on non jumping statement @DISABLED, blocks:[] lbl18 : AssignmentSimple: v9 = new java.io.BufferedInputStream((java.io.InputStream)param0.getInputStream((java.util.zip.ZipEntry)v5), (int)512);
         * 
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op3rewriters.Cleaner$1.call(Cleaner.java:44)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op3rewriters.Cleaner$1.call(Cleaner.java:22)
         *     at org.benf.cfr.reader.util.graph.GraphVisitorDFS.process(GraphVisitorDFS.java:68)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op3rewriters.Cleaner.removeUnreachableCode(Cleaner.java:54)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:648)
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
        java.util.Enumeration<? extends java.util.zip.ZipEntry> v4 = param0.entries();
        while (v4.hasMoreElements()) {
            java.util.zip.ZipEntry v5 = (java.util.zip.ZipEntry)v4.nextElement();
            if (param2 != null && !param2.accept(v5)) continue;
            String v6 = v5.getName().replace('/', File.separatorChar);
            int v7 = v6.lastIndexOf(File.separator);
            File v8;
            if (v7 >= 0) {
                v8 = new File(FileUtils.validateDirectory(new File(param1, v6.substring(0, v7))), v6.substring(v7 + 1));
            } else {
                v8 = new File(FileUtils.validateDirectory(param1), v6);
            }
            if (v5.isDirectory()) {
                v8.mkdirs();
                continue;
            }
            InputStream v9 = new BufferedInputStream(param0.getInputStream(v5), 512);
            if (param3 != null) {
                v9 = param3.filterEntryStream(v5.getName(), v9);
            }
            FileTreeExtractor.writeToFile(v9, v8);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void copyStream(InputStream param0, OutputStream param1) throws IOException {
        Throwable v42 = null;
        block3: {
            try {
                int v2 = 0;
                byte[] v3 = new byte[512];
                while ((v2 = param0.read(v3)) != -1) {
                    param1.write(v3, 0, v2);
                }
            }
            catch (Throwable v42x) {
                v42 = v42x;
                break block3;
            }
            FileUtils.closeQuietly(param0);
            return;
        }
        FileUtils.closeQuietly(param0);
        throw new IOException(v42);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void copyFile(File param0, File param1, ArchiveEntryStreamFilter param2) throws IOException {
        Throwable v52 = null;
        FileOutputStream v4;
        InputStream v3;
        block2: {
            param1 = param1.getCanonicalFile();
            FileUtils.createParentDirectories(param1);
            v3 = null;
            v4 = null;
            try {
                v3 = new BufferedInputStream(new FileInputStream(param0), 512);
                v3 = param2 == null ? v3 : param2.filterEntryStream(param0.getPath(), v3);
                v4 = new FileOutputStream(param1);
                FileTreeExtractor.copyStream(v3, v4);
                FileUtils.closeQuietly(v3);
                FileUtils.closeQuietly(v4);
                param1.setLastModified(param0.lastModified());
            }
            catch (Throwable v52x) {
                v52 = v52x;
                break block2;
            }
            FileUtils.closeQuietly(v3);
            FileUtils.closeQuietly(v4);
            return;
        }
        FileUtils.closeQuietly(v3);
        FileUtils.closeQuietly(v4);
        throw new IOException(v52);
    }

    public static void writeToFile(InputStream param0, File param1) throws IOException {
        FileOutputStream v2 = null;
        try {
            v2 = new FileOutputStream(param1);
            FileTreeExtractor.copyStream(param0, v2);
            return;
        }
        finally {
            FileUtils.closeQuietly(param0);
            FileUtils.closeQuietly(v2);
        }
    }
}

