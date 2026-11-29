package com.preemptive.dasho.support.io;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassStreamProvider;
import java.io.IOException;
import java.io.InputStream;

public class ClassFileSource2
implements ClassStreamProvider {
    private final ArchiveRepository classArchive;

    public ClassFileSource2(ArchiveRepository param1) {
        this.classArchive = param1;
    }

    @Override
    public InputStream openStream(ClassName param1) throws IOException {
        return this.classArchive.openEntryStream(param1.getInternalName());
    }
}
