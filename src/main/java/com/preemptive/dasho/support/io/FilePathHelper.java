package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.collections.DeprecatedBase;
import com.preemptive.dasho.support.validation.Preconditions;
import com.preemptive.dasho.support.collections.StateToken;
import java.io.File;

public final class FilePathHelper {
    private static final DeprecatedBase<File> FILE_NAME_PATTERN = new DeprecatedBase<File>(){

        public String toString() {
            return "Files.fileTreeTraverser()";
        }
    };
    private static final StateToken<File> FILE_TREE_TRAVERSER = new StateToken<File>(){};

    public static String getSimpleFileName(String param0) {
        String string;
        Preconditions.checkNotNull(param0);
        String v1 = new File(param0).getName();
        int v2 = v1.lastIndexOf(46);
        if (v2 == -1) {
            string = v1;
            return string;
        }
        string = v1.substring(0, v2);
        return string;
    }
}
