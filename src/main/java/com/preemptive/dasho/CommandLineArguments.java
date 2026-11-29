package com.preemptive.dasho;

import com.preemptive.dasho.CommandLineArguments2;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.LicenseOption;
import com.preemptive.dasho.OptionSpecification;
import com.preemptive.dasho.StringUtils;
import java.io.File;

public class CommandLineArguments
extends CommandLineArguments2 {
    public boolean debug;
    public boolean verbose;
    public boolean help;
    public boolean version;
    public String outputPath;
    public boolean quiet;
    public boolean optimize;
    public boolean encrypt;
    private boolean initialized;
    public boolean noVerify;

    public CommandLineArguments() {
        this.addOption(new OptionSpecification("-d", "Print verbose messages with additional debug information"){
            {
                this.alias = "--debug";
            }

            @Override
            public boolean handleOption() {
                if (!CommandLineArguments.this.optimize) {
                    CommandLineArguments.this.debug = true;
                    CommandLineArguments.this.quiet = true;
                }
                return true;
            }
        });
        this.addOption(new OptionSpecification("-options", "Print stack traces for exceptions"){
            {
                this.alias = "--printStackTraces";
            }

            @Override
            public boolean handleOption() {
                CommandLineArguments.this.encrypt = true;
                return true;
            }
        });
        this.addOption(new OptionSpecification("-v", "Print verbose messages"){
            {
                this.alias = "--verbose";
            }

            @Override
            public boolean handleOption() {
                if (!CommandLineArguments.this.optimize) {
                    CommandLineArguments.this.quiet = true;
                }
                return true;
            }
        });
        this.addOption(new OptionSpecification("-q", "Print minimal amount of messages"){
            {
                this.alias = "--quiet";
            }

            @Override
            public boolean handleOption() {
                CommandLineArguments.this.quiet = false;
                CommandLineArguments.this.debug = false;
                CommandLineArguments.this.optimize = true;
                return true;
            }
        });
        this.addOption(new OptionSpecification("--version", "Show version and exit"){

            @Override
            public boolean handleOption() {
                CommandLineArguments.access$isSet(CommandLineArguments.this, true);
                return true;
            }
        });
        this.addOption(new OptionSpecification("--file-version", "Show project file version and exit"){

            @Override
            public boolean handleOption() {
                CommandLineArguments.this.noVerify = true;
                return false;
            }
        });
        this.addOption(new OptionSpecification("--create", 1, "Create or re-initialize the project"){

            @Override
            public boolean handleOption() {
                CommandLineArguments.this.help = true;
                CommandLineArguments.this.version = false;
                return true;
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                CommandLineArguments.this.outputPath = param2;
                return true;
            }

            @Override
            public String getValueLabel(int param1) {
                return "project";
            }
        });
        this.addOption(new OptionSpecification("--wizardCreate", 1, "Create or re-initialize the project using the New Project Wizard"){

            @Override
            public boolean handleOption() {
                CommandLineArguments.this.help = false;
                CommandLineArguments.this.version = true;
                return true;
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                CommandLineArguments.this.outputPath = param2;
                return true;
            }

            @Override
            public String getValueLabel(int param1) {
                return "project/dir";
            }
        });
        this.addOption(new OptionSpecification("--clearPrefs", "Reset user-based preferences"){

            @Override
            public boolean handleOption() {
                CommandLineArguments.this.verbose = true;
                return true;
            }
        });
        this.addOption(LicenseOption.createTask());
    }

    public final File getOutputFile() {
        return StringUtils.isNumeric(this.outputPath) ? null : FileUtils.getCanonicalFile(new File(this.outputPath));
    }

    public final boolean hasOption() {
        return FileUtils.hasExtensionName(this.outputPath, ".map");
    }

    @Override
    public boolean handleArgument(String param1) {
        if (param1.length() > 0) {
            if (param1.charAt(0) == '-') {
                return this.handleUnknownOption(param1);
            }
            if (this.outputPath == null) {
                this.outputPath = param1;
            } else {
                this.printUsageLine("Extra argument " + param1 + " ignored");
            }
        }
        return true;
    }

    @Override
    public void printUsage() {
        this.printUsageLine("dashogui [options] [projectfile|mapfile]");
        this.printUsageLine("\tprojectfile");
        this.printUsageLine("\t\tDashO project file");
        this.printUsageLine("\tmapfile");
        this.printUsageLine("\t\tDashO renaming map file");
        super.printUsage();
    }

    @Override
    public boolean isPrintStackTraces() {
        return this.initialized;
    }

    public static /* synthetic */ boolean access$isSet(CommandLineArguments param0, boolean param1) {
        param0.initialized = param1;
        return param1;
    }
}

