package com.preemptive.dasho;

import com.preemptive.dasho.MemberDescriptor;
import com.preemptive.dasho.RuleKind;
import java.io.File;

public class LibraryFileLocation
extends MemberDescriptor {
    private final File jarFile;
    private final String displayName;

    public LibraryFileLocation(File param1, RuleKind param2) {
        super("", "", "", true, false, param2);
        this.jarFile = param1;
        this.displayName = param1.getName();
    }

    public File getFile() {
        return this.jarFile;
    }

    public int compareTo(Object param1) {
        int v2 = -1;
        if (param1 instanceof LibraryFileLocation) {
            LibraryFileLocation v3 = (LibraryFileLocation)param1;
            v2 = this.jarFile.compareTo(v3.jarFile);
        } else if (param1 instanceof MemberDescriptor) {
            v2 = this.compareToDetail((MemberDescriptor)param1);
        }
        return v2;
    }

    @Override
    public String toString() {
        return this.displayName + " - Library";
    }

    @Override
    public boolean isDirectory() {
        return false;
    }

    @Override
    public boolean isExpandEntityReferences() {
        return true;
    }

    @Override
    public final int getKind() {
        return 0;
    }
}

