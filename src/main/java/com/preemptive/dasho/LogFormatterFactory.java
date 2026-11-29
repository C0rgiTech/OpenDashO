package com.preemptive.dasho;

import com.preemptive.dasho.FileAccessFactory;
import com.preemptive.dasho.HostResolver;
import com.preemptive.dasho.MacMachineIdentifier;
import com.preemptive.dasho.MachineIdProvider;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Platform;
import com.preemptive.dasho.WindowsMachineIdentifier;

public class LogFormatterFactory {
    private final Platform consoleConfig;

    public LogFormatterFactory(@NonNull Platform param1) {
        this.consoleConfig = param1;
    }

    public HostResolver createFormatter() {
        if (this.consoleConfig.isWindows()) {
            return new WindowsMachineIdentifier();
        }
        if (!this.consoleConfig.isMacOs()) {
            return new MachineIdProvider(new FileAccessFactory());
        }
        return new MacMachineIdentifier();
    }
}

