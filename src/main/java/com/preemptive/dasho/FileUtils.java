package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PathUtilities;
import com.preemptive.dasho.PlatformUtils;
import com.preemptive.dasho.StringComparison;
import com.preemptive.exception.DashOException;
import java.io.Closeable;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.invoke.LambdaMetafactory;
import java.nio.channels.FileChannel;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.spi.AbstractInterruptibleChannel;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Stack;
import java.util.StringTokenizer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public final class FileUtils {
    public static final Pattern RESOURCES_PATTERN = Pattern.compile("^resources.*\\.ap_", 2);
    public static final Pattern KOTLIN_PATTERN = Pattern.compile("^kotlin.*", 2);
    private static final File[] EMPTY_FILE_ARRAY = new File[0];
    private static final int DEFAULT_BUFFER_SIZE = 0;

    public static File getFileOrNull(File param0, String param1) {
        File v2 = FileUtils.getFile(param0, param1);
        if (v2 == null) {
            return null;
        }
        return FileUtils.getCanonicalFile(v2);
    }

    public static File getFile(File param0, String param1) {
        File file;
        if (param1 == null) return null;
        if (param1.length() == 0) {
            return null;
        }
        File v2 = new File(param1);
        if (!v2.isAbsolute() && param0 != null) {
            file = new File(param0, param1);
            return file;
        }
        file = v2;
        return file;
    }

    public static String getRelativePathOrAbsolute(File param0, File param1) {
        if (param1 == null) {
            throw new IllegalArgumentException();
        }
        return param0 == null ? FileUtils.getCanonicalFile(param1).getPath() : FileUtils.getRelativePath(param0, param1);
    }

    public static String getRelativePath(File param0, File param1) {
        param0 = FileUtils.getCanonicalFile(param0);
        param1 = FileUtils.getCanonicalFile(param1);
        File v2 = param1.getParentFile();
        String v3 = v2.getPath();
        String v4 = param0.getPath();
        if (v4.equals(v3)) {
            return param1.getName();
        }
        if (v3.startsWith(v4)) {
            return v3.substring(v4.length() + 1) + File.separator + param1.getName();
        }
        if (!v3.endsWith(File.separator)) {
            if (v4.startsWith(v3)) {
                return FileUtils.buildParentPrefix(v4.substring(v3.length() + 1)).append(param1.getName()).toString();
            }
            int v5 = 0;
            int v6 = -1;
            while (true) {
                if (v5 >= v3.length() || v5 >= v4.length() || v3.charAt(v5) != v4.charAt(v5)) {
                    if (v6 <= 0) break;
                    return FileUtils.buildParentPrefix(v4.substring(++v6)).append(v3.substring(v6)).append(File.separatorChar).append(param1.getName()).toString();
                }
                if (v3.charAt(v5) == File.separatorChar) {
                    v6 = v5;
                }
                ++v5;
            }
        }
        return param1.getPath();
    }

    private static StringBuilder buildParentPrefix(String param0) {
        StringBuilder v1 = new StringBuilder("..").append(File.separatorChar);
        for (int v2 = 0; v2 < param0.length(); ++v2) {
            if (param0.charAt(v2) != File.separatorChar) continue;
            v1.append("..").append(File.separatorChar);
        }
        return v1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static boolean isClassFile(File param0) {
        FileInputStream v1 = null;
        try {
            v1 = new FileInputStream(param0);
            byte[] v2 = new byte[4];
            int v3 = v1.read(v2);
            if (v3 == 4) {
                // empty if block
            }
        }
        catch (Exception exception) {
            FileUtils.closeQuietly(v1);
            return false;
        }
        catch (Throwable v4) {
            FileUtils.closeQuietly(v1);
            throw v4;
        }
        FileUtils.closeQuietly(v1);
        return false;
    }

    public static File toCanonicalFileFromPath(String param0) {
        return FileUtils.getCanonicalFile(new File(param0));
    }

    public static File getCanonicalFile(File param0) {
        File file;
        try {
            file = param0.getCanonicalFile();
        }
        catch (IOException iOException) {
            return param0.getAbsoluteFile();
        }
        return file;
    }

    public static String getRelativePathForAny(File param0, Set<String> param1) throws IOException {
        String v4;
        String v2 = param0.getCanonicalPath();
        Iterator<String> v3 = param1.iterator();
        do {
            if (v3.hasNext()) continue;
            return param0.getName();
        } while (!v2.startsWith(v4 = v3.next()));
        return v2.substring(v4.length());
    }

    public static boolean isParentPrefix(File param0, File param1) {
        File v2 = param1.getParentFile();
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                v2 = v2.getParentFile();
            }
            if (v2 != null) continue;
            return false;
        } while (!v2.equals(param0));
        return true;
    }

    public static void closeQuietly(Closeable param0) {
        if (param0 == null) return;
        try {
            param0.close();
            return;
        }
        catch (IOException iOException) {
            return;
        }
    }

    public static File stripExtension(File param0) {
        String string;
        File v1 = param0.getParentFile();
        String v2 = param0.getName();
        int v3 = v2.lastIndexOf(46);
        if (v3 > 0) {
            string = v2.substring(0, v3);
            return new File(v1, string);
        }
        string = v2;
        return new File(v1, string);
    }

    public static String stripExtensionPath(String param0) {
        return FileUtils.stripExtension(new File(param0)).getPath();
    }

    public static File createTempDirectory(String param0) throws IOException {
        return FileUtils.createTempFile(null, param0);
    }

    public static File createTempFile(File param0, String param1) throws IOException {
        IOException iOException;
        File v2;
        try {
            v2 = File.createTempFile(param1, null, param0);
        }
        catch (IOException iOException2) {
            v2 = File.createTempFile(param1, null, param0);
        }
        if (v2.delete()) {
            return FileUtils.validateDirectory(v2);
        }
        throw new IOException("Could not delete " + v2.getPath());
    }

    public static File validateDirectory(File param0) throws IOException {
        if (param0.exists()) {
            if (!(param0 = FileUtils.getCanonicalFile(param0)).isDirectory()) {
                throw new IOException(param0.getPath() + " is not a directory");
            }
            return param0;
        }
        if (!param0.mkdirs()) {
            throw new IOException("Couldn't create directory " + param0.getPath());
        }
        return FileUtils.getCanonicalFile(param0);
    }

    public static void createParentDirectories(File param0) throws IOException {
        if (param0 == null) {
            throw new IllegalArgumentException();
        }
        File v1 = param0.getParentFile();
        if (v1 != null) {
            FileUtils.validateDirectory(v1);
        }
    }

   public static int deleteDirectoryContents(File param0, File param1, boolean param2) throws IOException {
      int v3 = 0;
      if (param0.exists()) {
         if (param0.isDirectory()) {
            if (param1.exists()) {
               if (!param1.isDirectory()) {
                  throw new IOException(String.format("Cannot copy a directory to %s, because it is a file.", param1.getName()));
               }
            } else if (!param1.mkdir()) {
               throw new IOException(String.format("Could not create directory %s.", param1.getName()));
            }

            File[] v4 = param0.listFiles();
            if (v4 != null) {
               for (File v7 : v4) {
                  if (v7 != null) {
                     var v8 = new File(param1, v7.getName());
                     v3 += deleteDirectoryContents(v7, v8, param2);
                  }
               }
            }
         } else {
            copyFilePreservingDate(param0, param1, param2);
            v3 = 1;
         }
      }

      return v3;
   }

    public static void copyFile(File param0, File param1) throws IOException {
        FileUtils.copyFilePreservingDate(param0, param1, false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static void copyFilePreservingDate(File param0, File param1, boolean param2) throws IOException {
        if (!param1.exists()) {
            FileUtils.createParentDirectories(param1);
            if (!param1.createNewFile()) {
                throw new IOException(String.format("Could not create file %s.", param1.getName()));
            }
        }
        try (FileChannel v3 = new FileInputStream(param0).getChannel();
             FileChannel v4 = new FileOutputStream(param1).getChannel()) {
            v4.transferFrom(v3, 0L, v3.size());
            if (param2) {
                param1.setExecutable(param0.canExecute());
            }
        }
    }

    public static File createBackup(File param0) throws IOException {
        File v1 = param0.getParentFile();
        String v2 = param0.getName();
        File v3 = new File(v1, v2 + ".bak");
        FileUtils.copyFile(param0, v3);
        return v3;
    }

    public static boolean isSameOrChild(File param0, File param1) {
        if (!param0.isDirectory()) return false;
        if (param0.equals(param1)) return true;
        if (!FileUtils.isParentPrefix(param0, param1)) return false;
        return true;
    }

    public static List<File> normalizeFileList(List<File> param0) {
        ArrayList<File> v1 = new ArrayList<File>();
        Iterator<File> v2 = param0.iterator();
        while (v2.hasNext()) {
            File v3 = v2.next();
            if (!FileUtils.isClassFile(v3)) continue;
            v1.add(v3);
        }
        return v1;
    }

    public static List<File> listFiles(File param0) {
        if (param0 != null && param0.exists()) {
            if (param0.canRead()) {
                File[] v1 = param0.listFiles(new FileFilter(){

                    @Override
                    public boolean accept(File param1) {
                        return param1.isDirectory();
                    }
                });
                return Arrays.asList(FileUtils.nullSafe(v1));
            }
        }
        return new ArrayList<File>();
    }

   public static boolean isRelativeParentPath(String param0) {
      if (param0.startsWith("..")) {
         return true;
      } else {
         param0 = param0.replace('\\', '/');
         if (param0.startsWith("/..")) {
            return true;
         } else {
            var v1 = new Stack();
            var v2 = new StringTokenizer(param0, "/");

            while (v2.hasMoreTokens()) {
               var v3 = v2.nextToken();
               if (!v3.equals(".")) {
                  if (v3.equals("..")) {
                     if (v1.isEmpty()) {
                        return true;
                     }

                     v1.pop();
                  } else {
                     v1.push(v3);
                  }
               }
            }

            return false;
         }
      }
   }

    public static void copyToFile(InputStream param0, File param1) throws IOException {
        if (!param1.exists()) {
            FileUtils.createParentDirectories(param1);
            if (!param1.createNewFile()) {
                throw new IOException(String.format("Could not create file %s.", param1.getName()));
            }
        }
        try (FileOutputStream v2 = new FileOutputStream(param1)) {
            byte[] v4 = new byte[512];
            int v5 = param0.read(v4);
            while (v5 > 0) {
                v2.write(v4, 0, v5);
                v5 = param0.read(v4);
            }
        }
    }

    public static void deleteRecursively(File param0) {
        if (param0 != null) {
            if (param0.isDirectory()) {
                for (File v4 : FileUtils.nullSafe(param0.listFiles())) {
                    FileUtils.deleteRecursively(v4);
                }
            }
            param0.deleteOnExit();
        }
    }

    public static boolean deleteQuietly(File param0) {
        boolean v1 = true;
        if (param0 != null) {
            if (param0.isDirectory()) {
                for (File v5 : FileUtils.nullSafe(param0.listFiles())) {
                    v1 &= FileUtils.deleteQuietly(v5);
                }
            }
            return v1 &= param0.delete();
        }
        return false;
    }

    public static File extractFromZip(File param0, File param1, String param2) throws DashOException {
        try (ZipFile v3 = new ZipFile(param0)) {
            ZipEntry v5 = v3.getEntry(param2);
            if (v5 == null) {
                throw new DashOException("Did not find " + param2 + ".");
            }
            File v8 = new File(param1, param2);
            try (InputStream v6 = v3.getInputStream(v5)) {
                FileUtils.copyToFile(v6, v8);
            }
            return v8;
        }
        catch (ZipException v3) {
            throw new DashOException(param0.getPath() + " is not a valid archive (" + v3.getMessage() + ")", v3);
        }
        catch (IOException v3) {
            throw new DashOException(param0.getPath() + " could not be read (" + v3.getMessage() + ")", v3);
        }
    }

    public static boolean hasExtension(String param0, String param1) {
        if (param0 == null) return false;
        if (param1 == null) {
            return false;
        }
        String v2 = new File(param0).getName().trim();
        if (param1.startsWith(".")) {
            return param1.equalsIgnoreCase(v2);
        }
        int v3 = v2.lastIndexOf(46);
        if (v3 <= -1) return param1.equalsIgnoreCase(v2);
        v2 = v2.substring(0, v3);
        return param1.equalsIgnoreCase(v2);
    }

    public static boolean matchesFileName(File param0, Pattern param1) {
        if (param0 == null) return false;
        if (!FileUtils.matchesPattern(param0.getName(), param1)) return false;
        return true;
    }

    public static boolean matchesPattern(String param0, Pattern param1) {
        if (param0 == null) return false;
        if (param1 == null) return false;
        if (!param1.matcher(param0).matches()) return false;
        return true;
    }

    public static File[] nullSafe(File[] param0) {
        File[] fileArray;
        if (param0 == null) {
            fileArray = EMPTY_FILE_ARRAY;
            return fileArray;
        }
        fileArray = param0;
        return fileArray;
    }

    public static boolean hasFileNameExtension(File param0, String param1) {
        if (param0 == null) return false;
        if (!FileUtils.hasExtensionName(param0.getName(), param1)) return false;
        return true;
    }

    public static boolean hasExtensionName(String param0, String param1) {
        if (param0 == null) {
            return false;
        }
        int v2 = (param0 = param0.toLowerCase(Locale.ROOT)).lastIndexOf(46);
        if (v2 < 1) {
            if (param1 == null) return true;
            return false;
        }
        if (param1 == null) return false;
        if (!param0.endsWith(param1.toLowerCase(Locale.ROOT))) return false;
        return true;
    }

    public static String toDisplayPath(String param0) {
        if (param0 == null) {
            return null;
        }
        if (PlatformUtils.getInstance().isWindows()) {
            return param0.replaceAll("\\\\", "/");
        }
        return param0;
    }

    public static boolean equalsFile(File param0, File param1) {
        if (param0 == null) {
            if (param1 == null) return false;
            return true;
        }
        if (param1 == null) {
            return true;
        }
        if (PathUtilities.comparePaths(param0.getPath(), param1.getPath(), true, StringComparison.Insensitive)) return false;
        return true;
    }

    public static File appendSuffix(@NonNull File param0, String param1) {
        File file;
        if (FileUtils.hasFileNameExtension(param0, null)) {
            file = new File(param0.getPath() + "." + param1);
            return file;
        }
        file = param0;
        return file;
    }

    public static void zipDirectory(File param0, File param1) throws IOException {
        try (ZipOutputStream v2 = new ZipOutputStream(new FileOutputStream(param1))) {
            Path v4 = param0.toPath();
            Files.walk(v4).filter(FileUtils::acceptsPath).forEach((Path v6) -> FileUtils.addToZip(v4, v2, v6));
        }
    }

    public static void unzip(File param0, File param1) throws IOException {
        if (!param1.exists() && !param1.mkdirs()) {
            throw new IOException("Unable to create directory: " + param1);
        }
        try (ZipFile v2 = new ZipFile(param0)) {
            Enumeration<? extends ZipEntry> v4 = v2.entries();
            while (v4.hasMoreElements()) {
                ZipEntry v5 = v4.nextElement();
                File v6 = new File(param1, v5.getName());
                if (v5.isDirectory()) {
                    v6.mkdirs();
                    continue;
                }
                v6.getParentFile().mkdirs();
                try (InputStream v7 = v2.getInputStream(v5); FileOutputStream v9 = new FileOutputStream(v6)) {
                    byte[] v11 = new byte[8192];
                    int v12;
                    while ((v12 = v7.read(v11)) != -1) {
                        v9.write(v11, 0, v12);
                    }
                }
            }
        }
    }

    private static /* synthetic */ void addToZip(Path param0, ZipOutputStream param1, Path param2) {
        ZipEntry v3 = new ZipEntry(param0.relativize(param2).toString().replace("\\", "/"));
        try {
            param1.putNextEntry(v3);
            Files.copy(param2, param1);
            param1.closeEntry();
            return;
        }
        catch (IOException v4) {
            throw new UncheckedIOException(v4);
        }
    }

    private static /* synthetic */ boolean acceptsPath(Path param0) {
        return !Files.isDirectory(param0, new LinkOption[0]);
    }
}

