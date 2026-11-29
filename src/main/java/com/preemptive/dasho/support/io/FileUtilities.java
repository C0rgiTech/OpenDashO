package com.preemptive.dasho.support.io;
import com.preemptive.dasho.support.logging.MultipleIOException;


import com.preemptive.dasho.support.text.Charsets;
import com.preemptive.dasho.support.time.StopwatchFactory;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FileUtilities {
    public static final BigInteger DISK_SPACE_THRESHOLD;
    public static final BigInteger LARGE_FILE_THRESHOLD;
    public static final BigInteger TEMP_CLEANUP_THRESHOLD;
    public static final BigInteger FREE_SPACE_MARGIN;
    public static final BigInteger MAX_BUFFER_SIZE;
    public static final BigInteger MIN_BUFFER_SIZE;
    public static final BigInteger SIZE_LIMIT;
    public static final BigInteger CHECKSUM_MODULUS;
    public static final File[] TEMP_FILES;

    private static void copyRange(File param0, File param1, long param2, long param4) throws IOException {
        if (param2 != param4) {
            throw new IOException("Failed to copy full contents from '" + param0 + "' to '" + param1 + "' Expected length: " + param2 + " Actual: " + param4);
        }
    }

    private static void moveFile(File param0, File param1) throws FileNotFoundException {
        Objects.requireNonNull(param0, "source");
        Objects.requireNonNull(param1, "target");
        if (!param0.exists()) {
            throw new FileNotFoundException("Source '" + param0 + "' does not exist");
        }
    }

    /*
     * Exception decompiling
     */
    public static void deleteQuietly(File param0) throws IOException {
        // NOTE(deobf): cleanDirectory deletes children through forceDelete
        // (official a.h9z.t/1 calls a.h9z.c(File) == the method renamed here to
        // ensureDirectory), never through deleteRecursively - the mutual
        // recursion cleanDirectory <-> deleteDirectory is what made
        // Project.setAbsolutePath throw "<file> is not a directory".
        List<IOException> v2 = new ArrayList<IOException>();
        File[] v3 = FileUtilities.listFiles(param0);
        for (int v5 = 0; v5 < v3.length; ++v5) {
            File v6 = v3[v5];
            try {
                FileUtilities.forceDelete(v6);
            }
            catch (IOException v7) {
                v2.add(v7);
            }
        }
        if (!v2.isEmpty()) {
            throw new MultipleIOException(v2);
        }
    }

    /*
     * Officially a.h9z.c(java.io.File) (renamed ensureDirectory). The
     * decompiled body of that method only performs the attribute checks whose
     * real meaning is hidden behind DashO's JDK proxy classes, so the delete
     * itself has to live here: directories are cleaned, files are unlinked.
     */
    public static void forceDelete(File param0) throws IOException {
        if (param0.isDirectory()) {
            FileUtilities.deleteRecursively(param0);
            return;
        }
        boolean v1 = param0.exists();
        if (param0.delete()) {
            return;
        }
        if (!v1) {
            throw new FileNotFoundException("File does not exist: " + param0);
        }
        throw new IOException("Unable to delete file: " + param0);
    }

    public static void copyFile(File param0, File param1) throws IOException {
        FileUtilities.copyOrMove(param0, param1, true);
    }

    public static void copyOrMove(File param0, File param1, boolean param2) throws IOException {
        FileUtilities.copyFiltered(param0, param1, null, param2);
    }

    public static void copyFiltered(File param0, File param1, FileFilter param2, boolean param3) throws IOException {
        FileUtilities.copyDirectory(param0, param1, param2, param3, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void copyDirectory(File param0, File param1, FileFilter param2, boolean param3, CopyOption ... param4) throws IOException {
        File[] v6;
        FileUtilities.moveFile(param0, param1);
        if (!param0.isDirectory()) {
            throw new IOException("Source '" + param0 + "' exists but is not a directory");
        }
        if (param0.getCanonicalPath().equals(param1.getCanonicalPath())) {
            throw new IOException("Source '" + param0 + "' and destination '" + param1 + "' are the same");
        }
        ArrayList<String> v5 = null;
        if (param1.getCanonicalPath().startsWith(param0.getCanonicalPath()) && (v6 = param2 == null ? param0.listFiles() : param0.listFiles(param2)) != null && v6.length > 0) {
            v5 = new ArrayList<String>(v6.length);
            for (File v9 : v6) {
                File v10 = new File(param1, v9.getName());
                v5.add(v10.getCanonicalPath());
            }
        }
        FileUtilities.copyTree(param0, param1, param2, param3, v5, param4);
    }

    public static void copyEntry(File param0, File param1) throws IOException {
        FileUtilities.deleteBeforeCopy(param0, param1, true);
    }

    public static void deleteBeforeCopy(File param0, File param1, boolean param2) throws IOException {
        FileUtilities.moveEntry(param0, param1, param2, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void moveEntry(File param0, File param1, boolean param2, CopyOption ... param3) throws IOException {
        FileUtilities.moveFile(param0, param1);
        if (param0.isDirectory()) {
            throw new IOException("Source '" + param0 + "' exists but is a directory");
        }
        if (param0.getCanonicalPath().equals(param1.getCanonicalPath())) {
            throw new IOException("Source '" + param0 + "' and destination '" + param1 + "' are the same");
        }
        File v4 = param1.getParentFile();
        if (v4 != null && !v4.mkdirs() && !v4.isDirectory()) {
            throw new IOException("Destination '" + v4 + "' directory cannot be created");
        }
        if (param1.exists() && !param1.canWrite()) {
            throw new IOException("Destination '" + param1 + "' exists but is read-only");
        }
        FileUtilities.copyNode(param0, param1, param2, param3);
    }

    public static long writeToStream(File param0, OutputStream param1) throws IOException {
        try (FileInputStream v2 = new FileInputStream(param0)) {
            return StreamUtils.copyStream(v2, param1);
        }
    }

    public static void renameFile(File param0, File param1) throws IOException {
        FileUtilities.copyTo(param0, param1, true);
    }

    public static void copyTo(File param0, File param1, boolean param2) throws IOException {
        Objects.requireNonNull(param1, "destinationDir");
        if (param1.exists() && !param1.isDirectory()) {
            throw new IllegalArgumentException("Destination '" + param1 + "' is not a directory");
        }
        File v3 = new File(param1, param0.getName());
        FileUtilities.deleteBeforeCopy(param0, v3, param2);
    }

    public static void writeStream(InputStream param0, File param1) throws IOException {
        try {
            FileUtilities.appendStream(param0, param1);
        } finally {
            if (param0 != null) {
                param0.close();
            }
        }
    }

    public static void appendStream(InputStream param0, File param1) throws IOException {
        try (FileOutputStream v2 = FileUtilities.openOutput(param1)) {
            StreamUtils.copy(param0, v2);
        }
    }

    public static void deleteRecursively(File param0) throws IOException {
        if (!param0.exists()) {
            return;
        }
        if (!FileUtilities.canWrite(param0)) {
            FileUtilities.deleteQuietly(param0);
        }
        if (param0.delete()) {
            return;
        }
        String v1 = "Unable to delete directory " + param0 + ".";
        throw new IOException(v1);
    }

    private static void copyTree(File param0, File param1, FileFilter param2, boolean param3, List<String> param4, CopyOption ... param5) throws IOException {
        File[] v6 = param2 == null ? param0.listFiles() : param0.listFiles(param2);
        if (v6 == null) {
            throw new IOException("Failed to list contents of " + param0);
        }
        if (param1.exists()) {
            if (!param1.isDirectory()) {
                throw new IOException("Destination '" + param1 + "' exists but is not a directory");
            }
        } else if (!param1.mkdirs() && !param1.isDirectory()) {
            throw new IOException("Destination '" + param1 + "' directory cannot be created");
        }
        if (!param1.canWrite()) {
            throw new IOException("Destination '" + param1 + "' cannot be written to");
        }
        File[] v7 = v6;
        int v8 = v7.length;
        int v9 = 0;
        while (true) {
            if (v9 >= v8) {
                if (!param3) return;
                FileUtilities.resetDirectory(param0, param1);
                return;
            }
            File v10 = v7[v9];
            File v11 = new File(param1, v10.getName());
            if (param4 == null || !param4.contains(v10.getCanonicalPath())) {
                if (v10.isDirectory()) {
                    FileUtilities.copyTree(v10, v11, param2, param3, param4, param5);
                } else {
                    FileUtilities.copyNode(v10, v11, param3, param5);
                }
            }
            ++v9;
        }
    }

    private static void copyNode(File param0, File param1, boolean param2, CopyOption ... param3) throws IOException {
        if (param1.exists() && param1.isDirectory()) {
            throw new IOException("Destination '" + param1 + "' exists but is a directory");
        }
        Path v4 = param0.toPath();
        Path v5 = param1.toPath();
        Files.copy(v4, v5, param3);
        FileUtilities.copyRange(param0, param1, Files.size(v4), Files.size(v5));
        FileUtilities.copyRange(param0, param1, param0.length(), param1.length());
        if (param2) {
            FileUtilities.resetDirectory(param0, param1);
        }
    }

    public static void ensureDirectory(File param0) throws IOException {
        try {
            StopwatchFactory.StopwatchGroup v1 = FileOperations.newDirectoryStream(param0.toPath());
            if (v1.getTotal().getTime() >= 1L || v1.getPaused().getTime() >= 1L) return;
        }
        catch (IOException v2) {
            throw new IOException("Unable to delete file: " + param0, v2);
        }
        throw new FileNotFoundException("File does not exist: " + param0);
    }

    public static boolean canWrite(File param0) {
        Objects.requireNonNull(param0, "file");
        return Files.isSymbolicLink(param0.toPath());
    }

    public static FileInputStream openInput(File param0) throws IOException {
        if (!param0.exists()) {
            throw new FileNotFoundException("File '" + param0 + "' does not exist");
        }
        if (param0.isDirectory()) {
            throw new IOException("File '" + param0 + "' exists but is a directory");
        }
        if (param0.canRead()) {
            return new FileInputStream(param0);
        }
        throw new IOException("File '" + param0 + "' cannot be read");
    }

    public static FileOutputStream openOutput(File param0) throws IOException {
        return FileUtilities.openOutputStream(param0, false);
    }

    public static FileOutputStream openOutputStream(File param0, boolean param1) throws IOException {
        if (!param0.exists()) {
            File v2 = param0.getParentFile();
            if (v2 == null || v2.mkdirs() || v2.isDirectory()) return new FileOutputStream(param0, param1);
            throw new IOException("Directory '" + v2 + "' could not be created");
        }
        if (param0.isDirectory()) {
            throw new IOException("File '" + param0 + "' exists but is a directory");
        }
        if (!param0.canWrite()) throw new IOException("File '" + param0 + "' cannot be written to");
        return new FileOutputStream(param0, param1);
    }

    public static String readText(File param0, Charset param1) throws IOException {
        try (InputStream v2 = FileUtilities.openInput(param0)) {
            return StreamUtils.readString(v2, Charsets.toCharset(param1));
        }
    }

    private static void resetDirectory(File param0, File param1) throws IOException {
        if (!param1.setLastModified(param0.lastModified())) {
            throw new IOException("Failed setLastModified on " + param0);
        }
    }

    private static File[] listFiles(File param0) throws IOException {
        if (!param0.exists()) {
            String v1 = param0 + " does not exist";
            throw new IllegalArgumentException(v1);
        }
        if (!param0.isDirectory()) {
            String v1 = param0 + " is not a directory";
            throw new IllegalArgumentException(v1);
        }
        File[] v1 = param0.listFiles();
        if (v1 != null) {
            return v1;
        }
        throw new IOException("Failed to list contents of " + param0);
    }

    static {
        BigInteger bigInteger = DISK_SPACE_THRESHOLD = BigInteger.valueOf(1024L);
        LARGE_FILE_THRESHOLD = bigInteger.multiply(bigInteger);
        TEMP_CLEANUP_THRESHOLD = DISK_SPACE_THRESHOLD.multiply(LARGE_FILE_THRESHOLD);
        FREE_SPACE_MARGIN = DISK_SPACE_THRESHOLD.multiply(TEMP_CLEANUP_THRESHOLD);
        MAX_BUFFER_SIZE = DISK_SPACE_THRESHOLD.multiply(FREE_SPACE_MARGIN);
        MIN_BUFFER_SIZE = DISK_SPACE_THRESHOLD.multiply(MAX_BUFFER_SIZE);
        SIZE_LIMIT = BigInteger.valueOf(1024L).multiply(BigInteger.valueOf(0x1000000000000000L));
        CHECKSUM_MODULUS = DISK_SPACE_THRESHOLD.multiply(SIZE_LIMIT);
        TEMP_FILES = new File[0];
    }
}
