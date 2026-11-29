package com.preemptive.dasho.project.rules;

import java.util.HashMap;

public class EntryPointType {
    private static final HashMap<String, EntryPointType> TYPES_BY_DESCRIPTION = new HashMap();
    public static final EntryPointType APPLET_CLASS = new EntryPointType(0, true, false, "Applet Class");
    public static final EntryPointType SERVLET_CLASS = new EntryPointType(1, true, false, "Servlet Class");
    public static final EntryPointType MIDLET_CLASS = new EntryPointType(2, true, false, "Midlet Class");
    public static final EntryPointType PUBLIC_MEMBER_CLASS = new EntryPointType(3, true, true, "Class; public fields/methods");
    public static final EntryPointType ENTERPRISE_JAVA_BEAN = new EntryPointType(4, true, true, "Enterprise Java Bean");
    public static final EntryPointType IAPPLI_CLASS = new EntryPointType(5, true, false, "i-appli Class");
    public static final EntryPointType ALL_MEMBER_CLASS = new EntryPointType(6, true, true, "Class; all fields/methods");
    public static final EntryPointType ANDROID_CLASS = new EntryPointType(7, true, true, "Android Class");
    public static final EntryPointType SPRING_BEAN = new EntryPointType(8, true, true, "Spring Bean");
    private final int typeId;
    private final String description;
    private final boolean entryPoint;
    private final boolean hasMembers;

    private EntryPointType(int param1, boolean param2, boolean param3, String param4) {
        this.typeId = param1;
        this.description = param4;
        this.entryPoint = param2;
        this.hasMembers = param3;
        TYPES_BY_DESCRIPTION.put(param4, this);
    }

    public String getDescription() {
        return this.description;
    }

    public String toString() {
        return this.description;
    }

    public int getTypeId() {
        return this.typeId;
    }

    public boolean isEntryPoint() {
        return this.entryPoint;
    }

    public boolean hasMembers() {
        return this.hasMembers;
    }

    public final boolean equals(Object param1) {
        return param1 instanceof EntryPointType && ((EntryPointType)param1).typeId == this.typeId;
    }

    public final int hashCode() {
        return this.typeId;
    }
}
