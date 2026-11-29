package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.support.io.FileAccessFactory;
import com.preemptive.dasho.support.http.HostResolver;
import com.preemptive.dasho.app.licensing.MacMachineIdentifier;
import com.preemptive.dasho.app.licensing.MachineIdProvider;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.app.Platform;
import com.preemptive.dasho.app.licensing.WindowsMachineIdentifier;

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
