package com.preemptive.dasho;

import com.preemptive.dasho.EntryPointType;
import com.preemptive.dasho.ObfuscationEntry;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;

public class EntryPoint
extends ObfuscationEntry {
    private Set<String> entryPoints = new TreeSet<String>();

    public EntryPoint(String param1, String param2, String param3, boolean param4, boolean param5, boolean param6, boolean param7, String param8, boolean param9) {
        super(param1, EntryPointType.SPRING_BEAN, param2, param3, param4, param5, param6);
        this.setRenameClass(param7);
        this.setEntryPoints(param8);
        this.setRenameMembers(param9);
    }

    @Override
    public ObfuscationEntry copy() {
        EntryPoint v1 = new EntryPoint(this.getName(), this.getAnnotations(), this.getSupertype(), this.isRegex(), this.isDefaultPackage(), this.isRenamePackage(), this.isRenameClass(), this.getEntryPoints(), this.isRenameMembers());
        v1.setType(this.getType());
        return v1;
    }

    public String getEntryPoints() {
        return this.getAttribute("ep", "");
    }

    public void setEntryPoints(String param1) {
        if (param1 == null) {
            throw new IllegalArgumentException();
        }
        this.putAttribute("ep", EntryPoint.parseEntryPoints(this.entryPoints, param1));
    }

    public static String parseEntryPoints(Set<String> param0, String param1) {
        param0.clear();
        String[] v2 = param1.split(",");
        int v3 = v2.length;
        int v4 = 0;
        while (v4 < v3) {
            String v6;
            String v5 = v2[v4];
            if (v5 != null && (v6 = v5.trim()).length() > 0) {
                param0.add(v6);
            }
            ++v4;
        }
        return EntryPoint.formatEntryPoints(param0);
    }

    public static String formatEntryPoints(Set<String> param0) {
        StringBuffer v1 = new StringBuffer();
        Iterator<String> v2 = param0.iterator();
        while (v2.hasNext()) {
            v1.append((Object)v2.next());
            if (!v2.hasNext()) continue;
            v1.append(',');
        }
        return v1.toString();
    }

    public static String normalizeEntryPoints(String param0, String param1) {
        TreeSet<String> v2 = new TreeSet<String>();
        TreeSet<String> v3 = new TreeSet<String>();
        EntryPoint.parseEntryPoints(v2, param0);
        EntryPoint.parseEntryPoints(v3, param1);
        v2.addAll(v3);
        return EntryPoint.formatEntryPoints(v2);
    }

    public Set<String> getEntryPointSet() {
        TreeSet<String> v1 = new TreeSet<String>();
        v1.addAll(this.entryPoints);
        return v1;
    }

    public void copyFrom(EntryPoint param1) {
        if (param1 == null) return;
        if (!this.getName().equals(param1.getName())) {
            throw new IllegalArgumentException("Only Spring Beans for the same class can be merged.");
        }
        this.setRegex(this.isRegex() && param1.isRegex());
        this.setDefaultPackage(this.isDefaultPackage() && param1.isDefaultPackage());
        this.setRenamePackage(this.isRenamePackage() && param1.isRenamePackage());
        this.setRenameClass(this.isRenameClass() && param1.isRenameClass());
        EntryPoint entryPoint = this;
        entryPoint.setEntryPoints(EntryPoint.normalizeEntryPoints(entryPoint.getEntryPoints(), param1.getEntryPoints()));
        this.setRenameMembers(this.isRenameMembers() && param1.isRenameMembers());
    }

    public void setRenameClass(boolean param1) {
        this.setFlagAttribute("rpm", param1);
    }

    @Override
    public boolean isRenameClass() {
        return this.getFlagAttribute("rpm", false);
    }

    public void setRenameMembers(boolean param1) {
        this.setFlagAttribute("rep", param1);
    }

    @Override
    public boolean isRenameMembers() {
        return this.getFlagAttribute("rep", false);
    }
}

