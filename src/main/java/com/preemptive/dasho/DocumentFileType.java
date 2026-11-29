package com.preemptive.dasho;

import com.preemptive.dasho.AndroidGradleProjectFilter;
import com.preemptive.dasho.AndroidPackageFileFilter;
import com.preemptive.dasho.AndroidSdkDirectoryFilter;
import com.preemptive.dasho.AnyFileFilter;
import com.preemptive.dasho.AspNetFileFilter;
import com.preemptive.dasho.DelegatingFileFilter;
import com.preemptive.dasho.DirectoryFilter;
import com.preemptive.dasho.ExecutableFileFilter;
import com.preemptive.dasho.ExtensionFileFilter;
import com.preemptive.dasho.FileExtensionFilter;
import com.preemptive.dasho.JarFileFilter;
import com.preemptive.dasho.NonClassFileFilter;
import com.preemptive.dasho.SourceFileFilter;
import com.preemptive.dasho.ToolType;
import com.preemptive.dasho.VersionControlFileFilter;

public enum DocumentFileType {
    DOX_PROJECT(ToolType.DOX, ExtensionFileFilter.DOX_FILTER),
    PROPERTY_CLASS(ToolType.DOX_CLOUD, ExtensionFileFilter.MAP_FILTER),
    LUCIDATOR_PROJECT(ToolType.LUCIDATOR, ExtensionFileFilter.MAP_FILTER),
    DOX_ENTRY(ToolType.DOX_STANDARD, VersionControlFileFilter.getInstance()),
    EDITOR_FILE(ToolType.EDITOR, ExecutableFileFilter.getInstance()),
    DOX_ENTRY_ALT(ToolType.DOX_STANDARD, VersionControlFileFilter.getInstance()),
    DOX_SUB_G(ToolType.DOX_DESKTOP, JarFileFilter.getInstance()),
    DOX_SUB_C(ToolType.DOX_SERVER, SourceFileFilter.DIRECTORY_JAR_APK_ZIP),
    DOX_SUB_H(ToolType.DOX_SERVER_PRO, SourceFileFilter.DIRECTORY_JAR_MODULE_APK_ZIP),
    DOX_SUB_K(ToolType.DOX_MOBILE, NonClassFileFilter.getInstance()),
    PROPERTY_CLASS_ALT(ToolType.DOX_CLOUD, ExtensionFileFilter.MAP_FILTER),
    PROPERTY_CLASS_U(ToolType.DOX_CLOUD, ExtensionFileFilter.TEXT_FILTER),
    PROPERTY_CLASS_ALT2(ToolType.DOX_CLOUD, ExtensionFileFilter.MAP_FILTER),
    DOX_SUB_V(ToolType.DOX_SERVER_ENTERPRISE, AspNetFileFilter.getInstance()),
    JDK_CONFIG(ToolType.JDK, DirectoryFilter.getInstance(), true),
    JDK_CONFIG_ALT(ToolType.JDK, ExecutableFileFilter.getInstance()),
    SIGNING_JAVA_CONFIG(ToolType.SIGNING_JAVA, ExecutableFileFilter.getInstance()),
    SIGNING_ANDROID_CONFIG(ToolType.SIGNING_ANDROID, ExecutableFileFilter.getInstance()),
    ANDROID_CONFIG(ToolType.ANDROID, DirectoryFilter.getInstance(), true),
    ANDROID_MANIFEST(ToolType.ANDROID, AndroidSdkDirectoryFilter.getInstance(), true),
    DOX_ENTRY_O(ToolType.DOX_STANDARD, ExtensionFileFilter.SLKEY_FILTER),
    DOX_SUB_Q(ToolType.DOX_EMBEDDED, JarFileFilter.getInstance()),
    DOX_SUB_Q_ALT(ToolType.DOX_EMBEDDED, DirectoryFilter.getInstance(), true),
    PROPERTY_CLASS_U2(ToolType.DOX_CLOUD, ExtensionFileFilter.TEXT_FILTER),
    DOX_SUB_E(ToolType.DOX_SERVER_BASIC, SourceFileFilter.JAR_OR_ZIP),
    DOX_SUB_E_ALT(ToolType.DOX_SERVER_BASIC, SourceFileFilter.JAR_OR_ZIP),
    DOX_SUB_E_K(ToolType.DOX_SERVER_BASIC, SourceFileFilter.WAR_JAR_OR_ZIP),
    DOX_SUB_E_X(ToolType.DOX_SERVER_BASIC, AndroidGradleProjectFilter.getInstance()),
    DOX_SUB_E_G(ToolType.DOX_SERVER_BASIC, ExtensionFileFilter.APK_FILTER),
    DOX_SUB_E_D(ToolType.DOX_SERVER_BASIC, new AndroidPackageFileFilter()),
    DOX_SUB_E_O(ToolType.DOX_SERVER_BASIC, JarFileFilter.getInstance()),
    DOX_SUB_E_S(ToolType.DOX_SERVER_BASIC, SourceFileFilter.JAR_OR_MODULE),
    DOX_SUB_E_X2(ToolType.DOX_SERVER_BASIC, ExtensionFileFilter.DOX_FILTER),
    DOX_SUB_E_J(ToolType.DOX_SERVER_BASIC, DirectoryFilter.getInstance(), true),
    WIZARD_SYSTEM_JAVA_CONFIG(ToolType.WIZARD_SYSTEM_JAVA, SourceFileFilter.JAR_OR_MODULE),
    WIZARD_SYSTEM_ANDROID_CONFIG(ToolType.WIZARD_SYSTEM_ANDROID, JarFileFilter.getInstance()),
    PROPERTY_FILE(ToolType.PROPERTY, AnyFileFilter.getInstance(), false),
    DOX_SUB_E_Y(ToolType.DOX_SERVER_BASIC, SourceFileFilter.DIRECTORY_JAR_WAR_APK_ZIP);

    private final ToolType documentType;
    private final FileExtensionFilter fileFilter;
    private final boolean isRequired;

    private DocumentFileType(ToolType param3, ExtensionFileFilter param4) {
        this(param3, new DelegatingFileFilter(param4), false);
    }

    private DocumentFileType(ToolType param3, FileExtensionFilter param4) {
        this(param3, param4, false);
    }

    private DocumentFileType(ToolType param3, FileExtensionFilter param4, boolean param5) {
        this.documentType = param3;
        this.fileFilter = param4;
        this.isRequired = param5;
    }

    public ToolType getDocumentType() {
        return this.documentType;
    }

    public FileExtensionFilter getFileFilter() {
        return this.fileFilter;
    }

    public boolean isRequired() {
        return this.isRequired;
    }
}

