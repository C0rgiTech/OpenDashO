package com.preemptive.dasho;

import com.preemptive.dasho.FileOperations;
import com.preemptive.dasho.OverrideReadOnlyOption;
import com.preemptive.dasho.PathCountingFileVisitor;
import com.preemptive.dasho.StopwatchFactory;
import com.preemptive.dasho.TraitFlag;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Arrays;
import java.util.Objects;

public class FileTreeVisitor
extends PathCountingFileVisitor {
    private final String[] includePatterns;
    private final boolean recursive;

    public FileTreeVisitor(StopwatchFactory.StopwatchGroup param1, TraitFlag[] param2, String ... param3) {
        super(param1);
        String[] v4 = param3 != null ? (String[])param3.clone() : PathCountingFileVisitor.pathCounter;
        Arrays.sort(v4);
        this.includePatterns = v4;
        this.recursive = OverrideReadOnlyOption.contains(param2);
    }

    private final boolean accept(Path param1) {
        return Arrays.binarySearch(this.includePatterns, Objects.toString(param1.getFileName(), null)) < 0;
    }

    @Override
    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (!super.equals(param1)) {
            return false;
        }
        if (this.getClass() != param1.getClass()) {
            return false;
        }
        FileTreeVisitor v2 = (FileTreeVisitor)param1;
        if (this.recursive != v2.recursive) return false;
        if (!Arrays.equals(this.includePatterns, v2.includePatterns)) return false;
        return true;
    }

    @Override
    public int hashCode() {
        int v1 = super.hashCode();
        v1 = 31 * v1 + Arrays.hashCode(this.includePatterns);
        v1 = 31 * v1 + Objects.hash(this.recursive);
        return v1;
    }

    @Override
    public FileVisitResult visitFileFailed(Path param1, IOException param2) throws IOException {
        if (FileOperations.isDirectory(param1)) {
            Files.deleteIfExists(param1);
        }
        return super.visitFileFailed(param1, param2);
    }

    @Override
    public FileVisitResult visitFile(Path param1, BasicFileAttributes param2) throws IOException {
        FileVisitResult fileVisitResult;
        super.preVisitDirectory(param1, param2);
        if (this.accept(param1)) {
            fileVisitResult = FileVisitResult.CONTINUE;
            return fileVisitResult;
        }
        fileVisitResult = FileVisitResult.SKIP_SUBTREE;
        return fileVisitResult;
    }

    @Override
    public FileVisitResult preVisitDirectory(Path param1, BasicFileAttributes param2) throws IOException {
        if (this.accept(param1) && Files.exists(param1, LinkOption.NOFOLLOW_LINKS)) {
            if (this.recursive) {
                FileOperations.toRealPath(param1, false, LinkOption.NOFOLLOW_LINKS);
            }
            Files.deleteIfExists(param1);
        }
        this.countPath(param1, param2);
        return FileVisitResult.CONTINUE;
    }
}

