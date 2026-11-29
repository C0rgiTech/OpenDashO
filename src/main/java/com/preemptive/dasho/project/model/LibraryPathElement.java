package com.preemptive.dasho.project.model;

import com.preemptive.dasho.dox.model.LibraryType;
import com.preemptive.dasho.dox.model.PathElementType;

public class LibraryPathElement
extends PathElementType {
    private LibraryType libraryType;

    public LibraryPathElement() {
    }

    public LibraryPathElement(String param1, String param2) {
        this(param1, param2, null);
    }

    public LibraryPathElement(String param1, String param2, LibraryType param3) {
        this.setLocation(param1);
        this.setHandler(param2);
        this.libraryType = param3;
    }

    public LibraryType getLibraryType() {
        return this.libraryType;
    }

    public void setLibraryType(LibraryType param1) {
        this.libraryType = param1;
    }
}
