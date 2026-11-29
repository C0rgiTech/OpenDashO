package com.preemptive.dasho.engine.watermark;

import com.preemptive.dasho.app.CommandLineArguments2;
import com.preemptive.dasho.app.licensing.LicenseOption;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.app.OptionSpecification;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.support.text.TextCodec2;

public final class PremarkCommandLine
extends CommandLineArguments2 {
    private final LogPrintStream log;
    private boolean versionRequested;
    public boolean markWatermark;
    public boolean readWatermark;
    public String inputFile;
    public String watermarkString;
    public String outputFile;
    public String passphrase;
    public TextCodec2 charMap;
    public boolean truncate;
    private String charMapName = TextCodec2.defaultCodecName();

    public PremarkCommandLine(final LogPrintStream param1) {
        this.log = param1;
        this.addOption(new OptionSpecification("-e", "Print stack traces for exceptions"){
            {
                this.alias = "--printStackTraces";
            }

            @Override
            public boolean handleOption() {
                param1.setDebugEnabled(true);
                return true;
            }
        });
        this.addOption(new OptionSpecification("-v", "Print verbose messages"){
            {
                this.alias = "--verbose";
            }

            @Override
            public boolean handleOption() {
                if (!param1.isPrintStackTraces()) {
                    param1.setVerboseEnabled(true);
                }
                return true;
            }
        });
        this.addOption(new OptionSpecification("-isVerboseEnabled", "Print minimal amount of messages"){
            {
                this.alias = "--quiet";
            }

            @Override
            public boolean handleOption() {
                param1.setVerboseEnabled(false);
                param1.setQuiet(false);
                param1.setPrintStackTraces(true);
                return true;
            }
        });
        this.addOption(new OptionSpecification("--version", "Show version and exit"){

            @Override
            public boolean handleOption() {
                PremarkCommandLine.accessSetVersionRequested(PremarkCommandLine.this, true);
                return true;
            }
        });
        this.addOption(new OptionSpecification("-r", "Read watermark"){
            {
                this.alias = "--read";
            }

            @Override
            public boolean handleOption() {
                PremarkCommandLine.this.readWatermark = true;
                return true;
            }
        });
        this.addOption(new OptionSpecification("-m", 1, "Add watermark"){
            {
                this.alias = "--mark";
            }

            @Override
            public boolean handleOption() {
                PremarkCommandLine.this.markWatermark = true;
                return true;
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                PremarkCommandLine.this.watermarkString = param2;
                return true;
            }

            @Override
            public String getValueLabel(int param1) {
                return "watermark";
            }
        });
        this.addOption(new OptionSpecification("-o", 1, "Output file"){
            {
                this.alias = "--output";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                PremarkCommandLine.this.outputFile = param2;
                return true;
            }

            @Override
            public String getValueLabel(int param1) {
                return "file";
            }
        });
        this.addOption(new OptionSpecification("-p", 1, "Passphrase to encrypt/decrypt watermark string"){
            {
                this.alias = "--passphrase";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                PremarkCommandLine.this.passphrase = param2;
                return true;
            }

            @Override
            public String getValueLabel(int param1) {
                return "passphrase";
            }
        });
        this.addOption(new OptionSpecification("-t", "Truncate watermark if too big (default: fail)"){
            {
                this.alias = "--truncate";
            }

            @Override
            public boolean handleOption() {
                PremarkCommandLine.this.truncate = true;
                return true;
            }
        });
        this.addOption(new OptionSpecification("-c", 1, "Character map name (6bit-a|6bit-b|7bit-a|4bit-a|utf8)"){
            {
                this.alias = "--charmap";
            }

            @Override
            public boolean applyValue(int param1, String param2) {
                PremarkCommandLine.accessSetCharMapName(PremarkCommandLine.this, param2);
                return true;
            }

            @Override
            public String getValueLabel(int param1) {
                return "charmap";
            }
        });
        this.addOption(new OptionSpecification("\u0000legacy:-m"){
            private String argument;
            {
            }

            @Override
            public boolean matches(String param1) {
                this.argument = param1;
                if (!param1.startsWith("-m")) return false;
                if (param1.length() < 3) return false;
                return true;
            }

            @Override
            public boolean handleOption() {
                PremarkCommandLine.this.printUsageLine("Use of -m without space is deprecated");
                PremarkCommandLine.this.markWatermark = true;
                PremarkCommandLine.this.watermarkString = this.argument.substring(2);
                return true;
            }
        });
        this.addOption(new OptionSpecification("\u0000legacy:-o"){
            private String argument;
            {
            }

            @Override
            public boolean matches(String param1) {
                this.argument = param1;
                return param1.startsWith("-o") && param1.length() >= 3;
            }

            @Override
            public boolean handleOption() {
                PremarkCommandLine.this.printUsageLine("Use of -o without space is deprecated");
                PremarkCommandLine.this.outputFile = this.argument.substring(2);
                return true;
            }
        });
        this.addOption(new OptionSpecification("\u0000legacy:-p"){
            private String argument;
            {
            }

            @Override
            public boolean matches(String param1) {
                this.argument = param1;
                if (!param1.startsWith("-p")) return false;
                if (param1.length() < 3) return false;
                return true;
            }

            @Override
            public boolean handleOption() {
                PremarkCommandLine.this.printUsageLine("Use of -p without space is deprecated");
                PremarkCommandLine.this.passphrase = this.argument.substring(2);
                return true;
            }
        });
        this.addOption(new OptionSpecification("\u0000legacy:-c"){
            private String argument;
            {
            }

            @Override
            public boolean matches(String param1) {
                this.argument = param1;
                if (!param1.startsWith("-c")) return false;
                if (param1.length() < 3) return false;
                return true;
            }

            @Override
            public boolean handleOption() {
                PremarkCommandLine.this.printUsageLine("Use of -c without space is deprecated");
                PremarkCommandLine.accessSetCharMapName(PremarkCommandLine.this, this.argument.substring(2));
                return true;
            }
        });
        this.addOption(LicenseOption.createTask());
    }

    @Override
    public boolean handleArgument(String param1) {
        if (param1.length() <= 0) return true;
        if (param1.charAt(0) == '-') {
            return this.handleUnknownOption(param1);
        }
        if (this.inputFile != null) {
            this.printUsageLine("Extra argument " + param1 + " ignored");
            return true;
        }
        this.inputFile = param1;
        return true;
    }

    @Override
    public boolean handleUnknownOption(String param1) {
        super.handleUnknownOption(param1);
        this.setError();
        return false;
    }

    public final void printSettings() {
        if (this.log.isVerboseEnabled() && !this.readWatermark) {
            this.log.println();
            this.log.println("Using following settings:");
            this.log.println("Input            : " + this.inputFile);
            this.log.println("Output           : " + this.outputFile);
            this.log.println("Encoding         : " + this.charMapName);
            this.log.println("Watermark String : " + this.watermarkString);
            this.log.println("Passphrase       : " + (this.passphrase == null ? "" : this.passphrase));
            this.log.println("Truncate         : " + this.truncate);
            this.log.println();
        }
    }

    @Override
    public void printUsage() {
        this.printUsageLine("premark [options] inputfile");
        super.printUsage();
    }

    @Override
    public void printUsageLine(String param1) {
        if (param1 != null && param1.length() > 0) {
            this.log.println(param1);
            return;
        }
        this.log.println();
    }

    @Override
    public void parseArguments(String[] param1) {
        super.parseArguments(param1);
        if (this.hasError()) return;
        if (this.isHelpRequested()) return;
        if (this.versionRequested) {
            return;
        }
        if (StringUtils.isNumeric(this.inputFile)) {
            this.printUsageLine("No input file specified");
            this.setError();
            return;
        }
        if (this.readWatermark && this.markWatermark) {
            this.printUsageLine("-m and -r mutually exclusive");
            this.setError();
            return;
        }
        if (!this.readWatermark && !this.markWatermark) {
            this.printUsageLine("Must specify either -m or -r");
            this.setError();
            return;
        }
        if (this.markWatermark && StringUtils.isNumeric(this.watermarkString)) {
            this.printUsageLine("Watermark string cannot be null.");
            this.setError();
            return;
        }
        if (StringUtils.isNumeric(this.charMapName)) {
            this.printUsageLine("Charmap encoding cannot be blank");
            this.setError();
            return;
        }
        this.charMap = TextCodec2.forName(this.charMapName);
        if (this.charMap == null) {
            this.printUsageLine("Unknown charmap : " + this.charMapName);
            this.setError();
            return;
        }
        if (StringUtils.isNumeric(this.outputFile)) {
            this.outputFile = "dashowm.jar";
        }
        if (!StringUtils.isNumeric(this.passphrase)) return;
        this.passphrase = null;
    }

    @Override
    public boolean isPrintStackTraces() {
        return this.versionRequested;
    }

    public static /* synthetic */ boolean accessSetVersionRequested(PremarkCommandLine param0, boolean param1) {
        param0.versionRequested = param1;
        return param1;
    }

    public static /* synthetic */ String accessSetCharMapName(PremarkCommandLine param0, String param1) {
        param0.charMapName = param1;
        return param1;
    }
}
