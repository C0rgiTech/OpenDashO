package com.preemptive.dasho;

import com.preemptive.dasho.AbstractFileVisitor;
import com.preemptive.dasho.StopwatchFactory;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Objects;

public class PathCountingFileVisitor
extends AbstractFileVisitor {
    public static final String[] pathCounter = new String[0];
    private final StopwatchFactory.StopwatchGroup visitResult;

    public PathCountingFileVisitor(StopwatchFactory.StopwatchGroup param1) {
        this.visitResult = Objects.requireNonNull(param1, "pathCounter");
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 instanceof PathCountingFileVisitor) {
            PathCountingFileVisitor v2 = (PathCountingFileVisitor)param1;
            return Objects.equals(this.visitResult, v2.visitResult);
        }
        return false;
    }

    public StopwatchFactory.StopwatchGroup getVisitResult() {
        return this.visitResult;
    }

    public int hashCode() {
        return Objects.hash(this.visitResult);
    }

    @Override
    public FileVisitResult visitFileFailed(Path param1, IOException param2) throws IOException {
        this.visitResult.getPaused().reset();
        return FileVisitResult.CONTINUE;
    }

    public String toString() {
        return this.visitResult.toString();
    }

    public void countPath(Path param1, BasicFileAttributes param2) {
        this.visitResult.getTotal().reset();
        this.visitResult.getElapsed().setTime(param2.size());
    }

    @Override
    public FileVisitResult preVisitDirectory(Path param1, BasicFileAttributes param2) throws IOException {
        if (Files.exists(param1, new LinkOption[0])) {
            this.countPath(param1, param2);
        }
        return FileVisitResult.CONTINUE;
    }
}

