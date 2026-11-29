package com.preemptive.dasho;

import com.preemptive.dasho.ArchiveType;
import com.preemptive.dasho.IconLoader;
import com.preemptive.dasho.ResourceBundleHelper;
import com.preemptive.dasho.dox.model.PathElementType;
import java.io.File;
import javax.swing.ImageIcon;

public final class FileIconRegistry
extends IconLoader {
    public static final ImageIcon JAR_ICON = FileIconRegistry.loadIcon((String)"Jar16.png");
    public static final ImageIcon FOLDER_ICON = FileIconRegistry.loadIcon((String)"Folder16.png");
    public static final ImageIcon JMOD_FOLDER_ICON = FileIconRegistry.loadIcon((String)"folder_jmod16.png");
    public static final ImageIcon FILE_ICON = FileIconRegistry.loadIcon((String)"file_obj.png");
    public static final ImageIcon ANDROID_ICON = FileIconRegistry.loadIcon((String)"Android16.png");
    public static final ImageIcon ANDROID_PIRATE_ICON = FileIconRegistry.loadIcon((String)"Android_pirate16.png");
    public static final ImageIcon JMOD_ICON = FileIconRegistry.loadIcon((String)"jmod16.png");
    public static final ImageIcon ANDROID_EXT_LIBRARY_ICON = FileIconRegistry.loadIcon((String)"AndroidExtLibrary16.png");
    public static final ImageIcon ANDROID_LIBRARY_ICON = FileIconRegistry.loadIcon((String)"AndroidLibrary16.png");
    public static final ImageIcon EXT_LIBRARY_ICON = FileIconRegistry.loadIcon((String)"ExtLibrary16.png");
    public static final ImageIcon FOLDER_EXT_LIBRARY_ICON = FileIconRegistry.loadIcon((String)"FolderExtLibrary16.png");
    public static final ImageIcon FOLDER_LIBRARY_ICON = FileIconRegistry.loadIcon((String)"FolderLibrary16.png");
    public static final ImageIcon JAR_EXT_LIBRARY_ICON = FileIconRegistry.loadIcon((String)"JarExtLibrary16.png");
    public static final ImageIcon JAR_LIBRARY_ICON = FileIconRegistry.loadIcon((String)"JarLibrary16.png");
    public static final ImageIcon JAR_SPRING_BOOT_ICON = FileIconRegistry.loadIcon((String)"JarSpringBoot16.png");
    public static final ImageIcon LIBRARY_ICON = FileIconRegistry.loadIcon((String)"Library16.png");
    public static final ImageIcon SPRING_BOOT_ICON = FileIconRegistry.loadIcon((String)"SpringBootLogo16.png");

    public static ImageIcon forFile(File param0) {
        switch (ArchiveType.create(param0)) {
            case DIRECTORY: {
                return FOLDER_ICON;
            }
            case OTHER: {
                return JMOD_FOLDER_ICON;
            }
            case APK: {
                return ANDROID_ICON;
            }
            case AAR: {
                return ANDROID_PIRATE_ICON;
            }
            case JAR: 
            case WAR: 
            case ZIP: {
                return JAR_ICON;
            }
            case JMOD: {
                return JMOD_ICON;
            }
        }
        return FILE_ICON;
    }

    public static ImageIcon forPathElement(PathElementType param0, String param1) {
        File v2 = new File(param0.getLocation());
        if (param0.getHandler() == null) {
            switch (ArchiveType.create(v2)) {
                case JAR: 
                case WAR: {
                    return JAR_ICON;
                }
            }
            return FILE_ICON;
        }
        switch (ArchiveType.create(v2)) {
            case JAR: {
                if (param0.getHandler().equalsIgnoreCase(ResourceBundleHelper.getString(param1 + ".SpringBoot.text"))) {
                    return JAR_SPRING_BOOT_ICON;
                }
                return JAR_ICON;
            }
            case WAR: {
                if (param0.getHandler().equalsIgnoreCase(ResourceBundleHelper.getString(param1 + ".Library.text"))) {
                    return JAR_LIBRARY_ICON;
                }
                if (param0.getHandler().equalsIgnoreCase(ResourceBundleHelper.getString(param1 + ".Extensiblelibrary.text"))) {
                    return JAR_EXT_LIBRARY_ICON;
                }
                if (param0.getHandler().equalsIgnoreCase(ResourceBundleHelper.getString(param1 + ".SpringBoot.text"))) {
                    return JAR_SPRING_BOOT_ICON;
                }
                return JAR_ICON;
            }
            case DIRECTORY: {
                if (param0.getHandler().equalsIgnoreCase(ResourceBundleHelper.getString(param1 + ".Library.text"))) {
                    return FOLDER_LIBRARY_ICON;
                }
                if (param0.getHandler().equalsIgnoreCase(ResourceBundleHelper.getString(param1 + ".Extensiblelibrary.text"))) {
                    return FOLDER_EXT_LIBRARY_ICON;
                }
                if (param0.getHandler().equalsIgnoreCase(ResourceBundleHelper.getString(param1 + ".SpringBoot.text"))) {
                    return FILE_ICON;
                }
                return FOLDER_ICON;
            }
            case APK: 
            case AAR: {
                if (param0.getHandler().equalsIgnoreCase(ResourceBundleHelper.getString(param1 + ".Library.text"))) {
                    return ANDROID_LIBRARY_ICON;
                }
                if (param0.getHandler().equalsIgnoreCase(ResourceBundleHelper.getString(param1 + ".Extensiblelibrary.text"))) {
                    return ANDROID_EXT_LIBRARY_ICON;
                }
                return ANDROID_ICON;
            }
        }
        return FILE_ICON;
    }
}

