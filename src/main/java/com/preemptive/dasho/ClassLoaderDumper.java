package com.preemptive.dasho;

import com.preemptive.dasho.DumpRecord;
import com.preemptive.dasho.JettyHttpServer;
import java.io.IOException;
import java.net.URLClassLoader;
import org.eclipse.jetty.util.component.Dumpable;

public class ClassLoaderDumper
implements Dumpable {
    public final ClassLoader classLoader;

    public ClassLoaderDumper(ClassLoader param1) {
        this.classLoader = param1;
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        if (this.classLoader == null) {
            param1.append("No ClassLoader\n");
            return;
        }
        if (this.classLoader instanceof Dumpable) {
            ((Dumpable)((Object)this.classLoader)).dump(param1, param2);
            return;
        }
        if (this.classLoader instanceof URLClassLoader) {
            String v3 = this.classLoader.toString();
            DumpRecord v4 = DumpRecord.withMessage("URLs", ((URLClassLoader)this.classLoader).getURLs());
            ClassLoader v5 = this.classLoader.getParent();
            if (v5 == null) {
                Dumpable.dump(param1, param2, v3, v4);
                return;
            }
            if (v5 == JettyHttpServer.class.getClassLoader()) {
                Dumpable.dump(param1, param2, v3, v4, v5.toString());
                return;
            }
            if (!(v5 instanceof Dumpable)) {
                Dumpable.dump(param1, param2, v3, v4, new ClassLoaderDumper(v5));
                return;
            }
            Dumpable.dump(param1, param2, v3, v4, v5);
            return;
        }
        String v3 = this.classLoader.toString();
        ClassLoader v4 = this.classLoader.getParent();
        if (v4 == null) {
            Dumpable.dumpObject(param1, v3);
        }
        if (v4 == JettyHttpServer.class.getClassLoader()) {
            Dumpable.dump(param1, param2, v3, v4.toString());
            return;
        }
        if (!(v4 instanceof Dumpable)) {
            if (v4 == null) return;
            Dumpable.dump(param1, param2, v3, new ClassLoaderDumper(v4));
            return;
        }
        Dumpable.dump(param1, param2, v3, v4);
    }
}

