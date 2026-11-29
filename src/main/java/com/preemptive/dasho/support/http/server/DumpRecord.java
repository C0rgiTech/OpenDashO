package com.preemptive.dasho.support.http.server;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.eclipse.jetty.util.component.Dumpable;

public class DumpRecord
implements Dumpable {
    private final String dumpName;
    private final Collection<?> dumpValues;

    public DumpRecord(String param1, Collection<?> param2) {
        this.dumpName = param1;
        this.dumpValues = param2;
    }

    public static DumpRecord withMessage(String param0, Object[] param1) {
        return new DumpRecord(param0, param1 == null ? Collections.emptyList() : Arrays.asList(param1));
    }

    public static DumpRecord withArguments(String param0, Object ... param1) {
        List<Object> list;
        if (param1 == null) {
            list = Collections.emptyList();
            return new DumpRecord(param0, list);
        }
        list = Arrays.asList(param1);
        return new DumpRecord(param0, list);
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        Object[] v3 = this.dumpValues == null ? null : this.dumpValues.toArray();
        Dumpable.dump(param1, param2, this.dumpName + " size=" + (v3 == null ? 0 : v3.length), v3);
    }
}
