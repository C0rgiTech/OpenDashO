package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.support.validation.CheckFrequency;
import com.preemptive.dasho.annotations.NonNull;
import java.util.Properties;

public class Messages {
    public static final Messages BYPASS_DASHO = new Messages("Bypass DashO", CheckFrequency.EACH_TIME);
    public static final Messages INPUT_TYPE_DIRECTORY = new Messages("Input type: Directory", CheckFrequency.EACH_TIME);
    public static final Messages INPUT_TYPE_JAR = new Messages("Input type: JAR", CheckFrequency.EACH_TIME);
    public static final Messages INPUT_TYPE_ZIP = new Messages("Input type: ZIP", CheckFrequency.EACH_TIME);
    public static final Messages INPUT_TYPE_APK = new Messages("Input type: APK", CheckFrequency.EACH_TIME);
    public static final Messages INPUT_TYPE_ANDROID_PROJECT = new Messages("Input Type: Android Project", CheckFrequency.EACH_TIME);
    public static final Messages INPUT_TYPE_WAR = new Messages("Input Type: WAR", CheckFrequency.EACH_TIME);
    public static final Messages SPRING_BOOT_HANDLER_USED = new Messages("SpringBootHandlerUsed", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages AN_INPUT_IS_CONFIGURED_TO_USE_THE_LIBRARY_HANDLER_TYPE = new Messages("An input is configured to use the Library Handler type.", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages AN_INPUT_IS_CONFIGURED_TO_USE_THE_EXTENSIBLE_LIBRARY_HANDLER_TYPE = new Messages("An input is configured to use the Extensible Library Handler type.", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages REMOVE_UNUSED_MEMBERS_ON = new Messages("Remove Unused Members - On", CheckFrequency.EACH_TIME);
    public static final Messages REMOVE_UNUSED_MEMBERS_OFF = new Messages("Remove Unused Members - Off", CheckFrequency.EACH_TIME);
    public static final Messages REMOVE_UNUSED_MEMBERS_NON_PUBLICS_ONLY = new Messages("Remove Unused Members - Non-publics Only", CheckFrequency.EACH_TIME);
    public static final Messages CONST_POOL_TAG = new Messages("Const Pool Tag", CheckFrequency.EACH_TIME);
    public static final Messages SOURCE_FILE_VALUE = new Messages("SourceFile Value", CheckFrequency.EACH_TIME);
    public static final Messages OPTIMIZATION = new Messages("Optimization", CheckFrequency.EACH_TIME);
    public static final Messages STRING_ENCRYPTION = new Messages("String Encryption", CheckFrequency.EACH_TIME);
    public static final Messages STRING_ENCRYPTION_CUSTOM_CIPHER = new Messages("String Encryption - Custom Cipher", CheckFrequency.EACH_TIME);
    public static final Messages CONTROL_FLOW = new Messages("Control Flow", CheckFrequency.EACH_TIME);
    public static final Messages CONTROL_FLOW_TRY_CATCH = new Messages("Control Flow - Try/Catch", CheckFrequency.EACH_TIME);
    public static final Messages CONTROL_FLOW_SPLITTING = new Messages("Control Flow - Splitting", CheckFrequency.EACH_TIME);
    public static final Messages METHOD_CALL_REMOVAL = new Messages("Method Call Removal", CheckFrequency.EACH_TIME);
    public static final Messages CONST_POOL_HAS_MULTIPLE_ENTRIES = new Messages("ConstPoolHasMultipleEntries", CheckFrequency.EACH_TIME);
    public static final Messages SHOW_HELP = new Messages("Show Help", CheckFrequency.EACH_TIME);
    public static final Messages NEW_PROJECT_ADVANCED = new Messages("New Project - Advanced", CheckFrequency.EACH_TIME);
    public static final Messages NEW_PROJECT_ANDROID = new Messages("New Project - Android", CheckFrequency.EACH_TIME);
    public static final Messages MRU_LIST_LOAD = new Messages("MRU List Load", CheckFrequency.EACH_TIME);
    public static final Messages VIEW_PROJECT = new Messages("View - Project", CheckFrequency.EACH_TIME);
    public static final Messages VIEW_REPORT = new Messages("View - Report", CheckFrequency.EACH_TIME);
    public static final Messages VIEW_RENAME_REPORT = new Messages("View - Rename Report", CheckFrequency.EACH_TIME);
    public static final Messages COMMAND_LINE_CREATE = new Messages("Command Line - create", CheckFrequency.EACH_TIME);
    public static final Messages COMMAND_LINE_CREATE_WIZARD = new Messages("Command Line - createWizard", CheckFrequency.EACH_TIME);
    public static final Messages COMMAND_LINE_LOAD_MAP = new Messages("Command Line - Load Map", CheckFrequency.EACH_TIME);
    public static final Messages CONVERT_JAR_MODE_PROJECT = new Messages("Convert Jar Mode Project", CheckFrequency.EACH_TIME);
    public static final Messages LOAD_PROJECT_ADVANCED = new Messages("Load Project - Advanced", CheckFrequency.EACH_TIME);
    public static final Messages COMMAND_LINE_LOAD_PROJECT_ADVANCED = new Messages("Command Line - Load Project Advanced", CheckFrequency.EACH_TIME);
    public static final Messages DECODE_STACK_LINES = new Messages("Decode Stack - Lines", CheckFrequency.EACH_TIME);
    public static final Messages DECODE_STACK_ELEMENTS = new Messages("Decode Stack - Elements", CheckFrequency.EACH_TIME);
    public static final Messages NEW_PROJECT_WIZARD_DASH_O_GRADLE_PLUGIN_FOR_ANDROID = new Messages("New Project - Wizard (DashO Gradle Plugin for Android)", CheckFrequency.EACH_TIME);
    public static final Messages NEW_PROJECT_WIZARD_MIGRATION_TO_DASH_O_GRADLE_PLUGIN_FOR_ANDROID = new Messages("New Project - Wizard (Migration to DashO Gradle Plugin for Android)", CheckFrequency.EACH_TIME);
    public static final Messages NEW_PROJECT_WIZARD_ANDROID_APK = new Messages("New Project - Wizard (Android-Apk)", CheckFrequency.EACH_TIME);
    public static final Messages NEW_PROJECT_WIZARD_APPLICATION = new Messages("New Project - Wizard (Application)", CheckFrequency.EACH_TIME);
    public static final Messages NEW_PROJECT_WIZARD_LIBRARY = new Messages("New Project - Wizard (Library)", CheckFrequency.EACH_TIME);
    public static final Messages NEW_PROJECT_WIZARD_WAR = new Messages("New Project - Wizard (WAR)", CheckFrequency.EACH_TIME);
    public static final Messages NEW_PROJECT_WIZARD_SPRING_BOOT_JAR = new Messages("New Project - Wizard (SpringBoot Jar)", CheckFrequency.EACH_TIME);
    public static final Messages NEW_PROJECT_WIZARD_SPRING_BOOT_WAR = new Messages("New Project - Wizard (SpringBoot WAR)", CheckFrequency.EACH_TIME);
    public static final Messages MAKE_PUBLIC_FORCED_ON = new Messages("Make Public - Forced On", CheckFrequency.EACH_TIME);
    public static final Messages MAKE_PUBLIC_FORCED_OFF = new Messages("Make Public - Forced Off", CheckFrequency.EACH_TIME);
    public static final Messages MAKE_SYNTHETIC_NONE = new Messages("Make Synthetic - None", CheckFrequency.EACH_TIME);
    public static final Messages MAKE_SYNTHETIC_PRIVATE = new Messages("Make Synthetic - Private", CheckFrequency.EACH_TIME);
    public static final Messages MAKE_SYNTHETIC_NON_PUBLIC = new Messages("Make Synthetic - Non-Public", CheckFrequency.EACH_TIME);
    public static final Messages MAKE_SYNTHETIC_ALL = new Messages("Make Synthetic - All", CheckFrequency.EACH_TIME);
    public static final Messages OUTPUT_MERGED_DIRECTORY = new Messages("Output - Merged directory", CheckFrequency.EACH_TIME);
    public static final Messages OUTPUT_MERGED_JAR = new Messages("Output - Merged jar", CheckFrequency.EACH_TIME);
    public static final Messages PREVERIFY = new Messages("Preverify", CheckFrequency.EACH_TIME);
    public static final Messages NON_CLASS_FILES = new Messages("Non-class Files", CheckFrequency.EACH_TIME);
    public static final Messages OUTPUT_DIRECTORY = new Messages("Output - directory", CheckFrequency.EACH_TIME);
    public static final Messages CLEAR_PREFS = new Messages("ClearPrefs", CheckFrequency.EACH_TIME);
    public static final Messages BUILD_FROM_ANT = new Messages("Build from Ant", CheckFrequency.EACH_TIME);
    public static final Messages BUILD_PROJECT_ADVANCED = new Messages("Build Project Advanced", CheckFrequency.EACH_TIME, MessageVerbosity.EXTENDED);
    public static final Messages COMMAND_LINE_BUILD_PROJECT_ADVANCED = new Messages("Command Line - Build Project Advanced", CheckFrequency.EACH_TIME, MessageVerbosity.EXTENDED);
    public static final Messages COMMAND_LINE_BUILD_PROJECT_ANDROID = new Messages("Command Line - Build Project Android", CheckFrequency.EACH_TIME, MessageVerbosity.EXTENDED);
    public static final Messages RENAMING = new Messages("Renaming", CheckFrequency.EACH_TIME, MessageVerbosity.EXTENDED);
    public static final Messages SIGNING = new Messages("Signing", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages WATERMARK = new Messages("Watermark", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages SHELF_LIFE_START_DATE_SOURCE = new Messages("Shelf Life - StartDateSource", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages SHELF_LIFE_EXPIRY_KEY_FILE = new Messages("Shelf Life - ExpiryKeyFile", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages SHELF_LIFE_CHECK = new Messages("ShelfLifeCheck", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages TAMPER_CHECK = new Messages("TamperCheck", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages ANDROID_TAMPER_CHECK = new Messages("AndroidTamperCheck", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages TAMPER_RESPONSE = new Messages("TamperResponse", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages DEBUGGING_CHECK = new Messages("DebuggingCheck", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages ANDROID_DEBUGGING_CHECK = new Messages("AndroidDebuggingCheck", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages DEBUGGING_RESPONSE = new Messages("DebuggingResponse", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages DEBUG_ENABLED_CHECK = new Messages("DebugEnabledCheck", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages ANDROID_DEBUG_ENABLED_CHECK = new Messages("AndroidDebugEnabledCheck", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages DEBUG_ENABLED_RESPONSE = new Messages("DebugEnabledResponse", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages TAMPER_USED = new Messages("TamperUsed", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages DEBUG_USED = new Messages("DebugUsed", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages SHELF_LIFE_USED = new Messages("ShelfLifeUsed", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages INJECTION_USED = new Messages("InjectionUsed", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages EXIT_ACTION_USED_ON_ANDROID = new Messages("ExitActionUsedOnAndroid", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages ROOT_CHECK = new Messages("RootCheck", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages ROOT_RESPONSE = new Messages("RootResponse", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages ROOT_USED = new Messages("RootUsed", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages EMULATOR_CHECK = new Messages("EmulatorCheck", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages EMULATOR_RESPONSE = new Messages("EmulatorResponse", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages EMULATOR_USED = new Messages("EmulatorUsed", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages ANDROID_HOOK_CHECK = new Messages("AndroidHookCheck", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages HOOK_RESPONSE = new Messages("HookResponse", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages HOOK_USED = new Messages("HookUsed", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages KOTLIN_USED = new Messages("Kotlin Used", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages MODULE_SUPPORT = new Messages("Module Support", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages RESOURCE_ENCRYPTION_ENABLED = new Messages("ResourceEncryptionEnabled", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages RESOURCE_ENCRYPTION_ASSET_OPEN_STRING = new Messages("ResourceEncryption_Asset_open_String", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages RESOURCE_ENCRYPTION_ASSET_OPEN_STRING_INT = new Messages("ResourceEncryption_Asset_open_String_int", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages RESOURCE_ENCRYPTION_RESOURCE_OPEN_RAW_INT = new Messages("ResourceEncryption_Resource_openRaw_int", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages RESOURCE_ENCRYPTION_RESOURCE_OPEN_RAW_INT_TYPED_VALUE = new Messages("ResourceEncryption_Resource_openRaw_int_TypedValue", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages ANNOTATION_RULES_USED = new Messages("AnnotationRulesUsed", CheckFrequency.ONCE_PER_BUILD);
    public static final Messages SUPERTYPE_RULES_USED = new Messages("SupertypeRulesUsed", CheckFrequency.ONCE_PER_BUILD);
    private final String name;
    private final CheckFrequency frequency;
    private final MessageVerbosity detailLevel;

    public Messages(@NonNull String param1, @NonNull CheckFrequency param2) {
        this(param1, param2, MessageVerbosity.INSTANT);
    }

    public Messages(@NonNull String param1, @NonNull CheckFrequency param2, @NonNull MessageVerbosity param3) {
        this.name = param1;
        this.frequency = param2;
        this.detailLevel = param3;
    }

    public String getName() {
        return this.name;
    }

    public boolean isOncePerBuild() {
        if (this.frequency != CheckFrequency.ONCE_PER_BUILD) return false;
        return true;
    }

    public boolean isExtended() {
        return this.detailLevel == MessageVerbosity.EXTENDED;
    }

    public boolean hasProperties() {
        return true;
    }

    public Properties getProperties() {
        return null;
    }
}
