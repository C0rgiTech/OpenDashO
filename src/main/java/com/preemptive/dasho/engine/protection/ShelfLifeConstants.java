package com.preemptive.dasho.engine.protection;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public interface ShelfLifeConstants {
    public static final File USER_HOME_DIR = new File(System.getProperty("user.home"));
    public static final File WORKING_DIR = new File(System.getProperty("user.dir"));
    public static final Set<String> SHELF_LIFE_JARS = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList("shelflife-java.jar", "shelflife-android.jar", "DecryptLib.jar", "bootstrap-runtime.jar")));
}
