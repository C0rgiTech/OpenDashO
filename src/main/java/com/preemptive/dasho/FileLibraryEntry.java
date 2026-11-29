package com.preemptive.dasho;

import com.preemptive.dasho.ClassPathEntry;
import com.preemptive.dasho.ProjectFileProvider;
import java.io.File;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;

public class FileLibraryEntry
implements Iterable<ClassPathEntry>,
ProjectFileProvider {
    private final File libraryFile;
    private Set<ClassPathEntry> libraryType;

    public FileLibraryEntry(File param1, ClassPathEntry param2) {
        this.libraryFile = param1;
        this.libraryType = new HashSet<ClassPathEntry>();
        this.libraryType.add(param2);
    }

    @Override
    public File getLibraryFile() {
        return this.libraryFile;
    }

    @Override
    public String getDisplayName() {
        ClassPathEntry v1 = this.getResolver();
        if (v1 == null) {
            return null;
        }
        return v1.getPackageName();
    }

    @Override
    public Set<String> getLibraryTypes() {
        ClassPathEntry v1 = this.getResolver();
        if (v1 == null) {
            return null;
        }
        return v1.getExcludedNames();
    }

    private final ClassPathEntry getResolver() {
        if (this.libraryType.size() != 1) {
            return null;
        }
        ClassPathEntry v1 = this.libraryType.iterator().next();
        if (v1.getKind() != ClassPathEntry.EntryKind.PATH_MAP) {
            return null;
        }
        return v1;
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 == null) return false;
        if (this.getClass() != param1.getClass()) {
            return false;
        }
        FileLibraryEntry v2 = (FileLibraryEntry)param1;
        if (!Objects.equals(this.libraryFile, v2.libraryFile)) return false;
        if (!Objects.equals(this.libraryType, v2.libraryType)) return false;
        return true;
    }

    public int hashCode() {
        return Objects.hash(this.libraryFile, this.libraryType);
    }

    @Override
    public Iterator<ClassPathEntry> iterator() {
        return this.libraryType.iterator();
    }

    public void setResolver(ClassPathEntry param1) {
        this.libraryType.add(param1);
    }

    public boolean matchesName(String param1) {
        ClassPathEntry v3;
        Iterator<ClassPathEntry> v2 = this.libraryType.iterator();
        do {
            if (v2.hasNext()) continue;
            return false;
        } while (!(v3 = v2.next()).getPath().equals(param1));
        return true;
    }

    public boolean isValid() {
        for (ClassPathEntry v2 : this.libraryType) {
            if (v2.getKind() != ClassPathEntry.EntryKind.LIBRARY) continue;
            return true;
        }
        return false;
    }

    public String toString() {
        return this.getDisplayName();
    }
}

