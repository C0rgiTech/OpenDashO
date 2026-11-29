package com.preemptive.dasho;

import com.preemptive.dasho.CommandLineArguments2;
import com.preemptive.dasho.LicenseOption;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.OptionSpecification;
import com.preemptive.dasho.StringUtils;
import java.io.File;
import java.io.PrintStream;

public class CommandLineOptions
extends CommandLineArguments2 {
    private boolean printStackTraces;
    private File projectFile;
    private String outputDirectory;
    private String optionNameBuffer;
    private final LogPrintStream logPrintStream;

    public CommandLineOptions(LogPrintStream param1) {
        this.logPrintStream = param1;
        this.addOption(new OptionSpecification("-options", "Print stack traces for exceptions"){
            {
                this.alias = "--printStackTraces";
            }

            @Override
            public boolean handleOption() {
                CommandLineOptions.this.logPrintStream.setDebugEnabled(true);
                return true;
            }
        });
        this.addOption(new OptionSpecification("-v", "Print verbose messages"){
            {
                this.alias = "--verbose";
            }

            @Override
            public boolean handleOption() {
                if (!CommandLineOptions.this.logPrintStream.isPrintStackTraces()) {
                    CommandLineOptions.this.logPrintStream.setVerboseEnabled(true);
                }
                return true;
            }
        });
        this.addOption(new OptionSpecification("-d", "Print verbose messages with additional debug information"){
            {
                this.alias = "--debug";
            }

            @Override
            public boolean handleOption() {
                if (!CommandLineOptions.this.logPrintStream.isPrintStackTraces()) {
                    CommandLineOptions.this.logPrintStream.setQuiet(true);
                    CommandLineOptions.this.logPrintStream.setVerboseEnabled(true);
                }
                return true;
            }
        });
        this.addOption(new OptionSpecification("--resourceMap", 1, "Use a resource map file to specify resources to encrypt"){

            @Override
            public String getValueLabel(int param1) {
                return "filename";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                if (StringUtils.isNumeric(param2)) {
                    CommandLineOptions.this.printUsageLine("file name not provided");
                    CommandLineOptions.this.setError();
                    return false;
                }
                File v3 = new File(param2);
                if (v3.exists() && v3.isFile()) {
                    CommandLineOptions.resolveProjectFile(CommandLineOptions.this, v3);
                    return true;
                }
                CommandLineOptions.this.printUsageLine("Could not find resource map file: " + param2);
                CommandLineOptions.this.setError();
                return false;
            }
        });
        this.addOption(new OptionSpecification("--secretKeyVariable", 1, "Environment variable that contains the secret key to be used with Resource Encryption"){

            @Override
            public String getValueLabel(int param1) {
                return "environment variable name";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                if (StringUtils.isNumeric(param2)) {
                    CommandLineOptions.this.printUsageLine("secret key environment variable not provided");
                    CommandLineOptions.this.setError();
                    return false;
                }
                CommandLineOptions.normalizeOption(CommandLineOptions.this, System.getenv(param2));
                if (!StringUtils.isNumeric(CommandLineOptions.this.outputDirectory)) {
                    return true;
                }
                CommandLineOptions.this.printUsageLine("secret key should be in ${" + param2 + "} but is not set");
                CommandLineOptions.this.setError();
                return false;
            }
        });
        this.addOption(new OptionSpecification("--version", "Show version and exit"){

            @Override
            public boolean handleOption() {
                CommandLineOptions.setPrintStackTracesEnabled(CommandLineOptions.this, true);
                return true;
            }
        });
        this.addOption(LicenseOption.createTask());
    }

    @Override
    public boolean handleArgument(String param1) {
        if (this.optionNameBuffer == null && !param1.startsWith("-")) {
            this.optionNameBuffer = param1;
            return true;
        }
        this.printLine(System.err, "Error: unrecognized option: " + param1);
        return false;
    }

    @Override
    public void printOptionList(PrintStream param1) {
        this.printLine(param1, "Usage: [options] --resourceMap <mapfile> --secretKeyVariable <environment variable name> <projectfile>");
        super.printOptionList(param1);
    }

    @Override
    public void parseArguments(String[] param1) {
        super.parseArguments(param1);
        if (this.hasError()) return;
        if (this.isHelpRequested()) return;
        if (this.printStackTraces) {
            return;
        }
        if (!StringUtils.isNumeric(this.optionNameBuffer)) return;
        this.printUsageLine("No project file specified");
        if (param1.length == 0) {
            this.printUsageLine("Use --help for more information.");
        }
        this.setError();
    }

    public File getProjectFile() {
        return this.projectFile;
    }

    public String getOptionName() {
        if (this.optionNameBuffer == null) {
            return null;
        }
        return this.optionNameBuffer;
    }

    @Override
    public boolean isPrintStackTraces() {
        return this.printStackTraces;
    }

    public String getUsageText() {
        return this.outputDirectory;
    }

    public static /* synthetic */ File resolveProjectFile(CommandLineOptions param0, File param1) {
        param0.projectFile = param1;
        return param1;
    }

    public static /* synthetic */ String normalizeOption(CommandLineOptions param0, String param1) {
        param0.outputDirectory = param1;
        return param1;
    }

    public static /* synthetic */ boolean setPrintStackTracesEnabled(CommandLineOptions param0, boolean param1) {
        param0.printStackTraces = param1;
        return param1;
    }
}

