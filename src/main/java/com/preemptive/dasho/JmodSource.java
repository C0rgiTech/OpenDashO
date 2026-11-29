package com.preemptive.dasho;

import com.preemptive.dasho.ArchiveReader;
import com.preemptive.dasho.ClassFileSource;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.ZipArchiveEntry;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class JmodSource
extends ArchiveReader {
    public JmodSource(LogPrintStream param1, ProjectConfig param2, File param3) throws DashOException {
        super(param1, param2, param3);
    }

    @Override
    public String getEntryPath(String param1) {
        return "classes/" + super.getEntryPath(param1);
    }

    @Override
    public boolean isClassEntryName(String param1) {
        if (!param1.startsWith("classes/")) return false;
        if (!super.isClassEntryName(param1)) return false;
        return true;
    }

    @Override
    public ClassFileSource createSource(ZipFile param1, ZipEntry param2, String param3) {
        return new JmodEntrySource(param3, param1, param2);
    }

    public static class JmodEntrySource
    extends ZipArchiveEntry {
        private static String normalizeEntryName(String param0) {
            if (!param0.startsWith("classes/")) {
                throw new DashOError("Unexpected JMOD format");
            }
            return param0.substring(8);
        }

        public JmodEntrySource(String param1, ZipFile param2, ZipEntry param3) {
            super(JmodEntrySource.normalizeEntryName(param1), param2, param3);
        }
    }
}

