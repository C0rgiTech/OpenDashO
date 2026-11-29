package com.preemptive.dasho.support.io;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassStreamProvider;
import java.io.IOException;
import java.io.InputStream;

public class HostInputStreamProvider
implements ClassStreamProvider {
    private final ArchiveRepository connectionProvider;

    public HostInputStreamProvider(ArchiveRepository param1) {
        this.connectionProvider = param1;
    }

    @Override
    public InputStream openStream(ClassName param1) throws IOException {
        AbstractClassArchive v2 = this.connectionProvider.getArchiveForType(param1);
        if (v2 == null) {
            return null;
        }
        return v2.openEntry(param1.getInternalName());
    }
}
