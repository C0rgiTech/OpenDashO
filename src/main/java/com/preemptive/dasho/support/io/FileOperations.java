package com.preemptive.dasho.support.io;

import com.preemptive.dasho.project.rules.OverrideReadOnlyOption;
import com.preemptive.dasho.support.time.StopwatchFactory;
import com.preemptive.dasho.support.validation.TraitFlag;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileVisitOption;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.DosFileAttributeView;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;

public final class FileOperations {
    public static final TraitFlag[] visitOptions = new TraitFlag[0];
    public static final FileVisitOption[] fileVisitOptions = new FileVisitOption[0];
    public static final LinkOption[] linkOptions = new LinkOption[0];
    public static final OpenOption[] openOptions = new OpenOption[0];

    public static StopwatchFactory.StopwatchGroup newDirectoryStream(Path param0) throws IOException {
        return FileOperations.walkFileTree(param0, visitOptions);
    }

    public static StopwatchFactory.StopwatchGroup walkFileTree(Path param0, TraitFlag ... param1) throws IOException {
        StopwatchFactory.StopwatchGroup stopwatchGroup;
        if (Files.isDirectory(param0, LinkOption.NOFOLLOW_LINKS)) {
            stopwatchGroup = FileOperations.walk(param0, param1);
            return stopwatchGroup;
        }
        stopwatchGroup = FileOperations.find(param0, param1);
        return stopwatchGroup;
    }

    public static StopwatchFactory.StopwatchGroup walk(Path param0, TraitFlag ... param1) throws IOException {
        return FileOperations.wrapVisitor(new FileTreeVisitor(StopwatchFactory.createGroup(), param1, new String[0]), param0).getVisitResult();
    }

    public static StopwatchFactory.StopwatchGroup find(Path param0, TraitFlag ... param1) throws IOException {
        long v4;
        if (Files.isDirectory(param0, LinkOption.NOFOLLOW_LINKS)) {
            throw new NoSuchFileException(param0.toString());
        }
        StopwatchFactory.StopwatchGroup v2 = StopwatchFactory.createGroup();
        boolean v3 = Files.exists(param0, LinkOption.NOFOLLOW_LINKS);
        long l = v4 = v3 ? Files.size(param0) : 0L;
        if (FileOperations.isFollowLinks(param1) && v3) {
            FileOperations.toRealPath(param0, false, LinkOption.NOFOLLOW_LINKS);
        }
        if (!Files.deleteIfExists(param0)) return v2;
        v2.getTotal().reset();
        v2.getElapsed().setTime(v4);
        return v2;
    }

    private static boolean isFollowLinks(TraitFlag[] param0) {
        if (param0 == null) {
            return false;
        }
        int v1 = param0.length;
        int v2 = 0;
        while (v2 < v1) {
            TraitFlag v3 = param0[v2];
            if (v3 == OverrideReadOnlyOption.OVERRIDE_READ_ONLY) {
                return true;
            }
            ++v2;
        }
        return false;
    }

   public static boolean isDirectory(Path param0) throws IOException {
      var v1 = Files.newDirectoryStream(param0);
      Object v2 = null;
      boolean var9 = false /* VF: Semaphore variable */;

      label77: {
         try {
            var9 = true;
            if (v1.iterator().hasNext()) {
               var9 = false;
               break label77;
            }

            var9 = false;
         } catch (Throwable var11) {
            v2 = var11;
            throw var11;
         } finally {
            if (var9) {
               if (v1 != null) {
                  if (v2 != null) {
                     try {
                        v1.close();
                     } catch (Throwable var10) {
                        ((Throwable)v2).addSuppressed(var10);
                     }
                  } else {
                     v1.close();
                  }
               }
            }
         }

         if (v1 != null) {
            v1.close();
         }

         return true;
      }

      if (v1 != null) {
         v1.close();
      }

      return false;
   }

    public static Path toRealPath(Path param0, boolean param1, LinkOption ... param2) throws IOException {
        DosFileAttributeView v3 = Files.getFileAttributeView(param0, DosFileAttributeView.class, param2);
        if (v3 != null) {
            v3.setReadOnly(param1);
            return param0;
        }
        PosixFileAttributeView v4 = Files.getFileAttributeView(param0, PosixFileAttributeView.class, param2);
        if (v4 != null) {
            PosixFileAttributes v5 = v4.readAttributes();
            Set<PosixFilePermission> v6 = v5.permissions();
            v6.remove((Object)PosixFilePermission.OWNER_WRITE);
            v6.remove((Object)PosixFilePermission.GROUP_WRITE);
            v6.remove((Object)PosixFilePermission.OTHERS_WRITE);
            return Files.setPosixFilePermissions(param0, v6);
        }
        throw new IOException("No DosFileAttributeView or PosixFileAttributeView for " + param0);
    }

    public static <T extends FileVisitor<? super Path>> T wrapVisitor(T param0, Path param1) throws IOException {
        Files.walkFileTree(param1, param0);
        return param0;
    }
}
