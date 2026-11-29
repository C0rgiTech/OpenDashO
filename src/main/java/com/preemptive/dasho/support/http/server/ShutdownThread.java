package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.concurrent.PrivilegedThreadStarter;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.eclipse.jetty.util.component.Destroyable;
import org.eclipse.jetty.util.component.LifeCycle;

public class ShutdownThread
extends Thread {
    private static final Logger logger = ResourceLoader.getLogger(ShutdownThread.class);
    private static final ShutdownThread INSTANCE = PrivilegedThreadStarter.startThread(() -> new ShutdownThread());
    private boolean hooked;
    private final List<LifeCycle> lifeCycles = new CopyOnWriteArrayList<LifeCycle>();

    private ShutdownThread() {
        super("JettyShutdownThread");
    }

    private final synchronized void addShutdownHook() {
        try {
            if (!this.hooked) {
                Runtime.getRuntime().addShutdownHook(this);
            }
            this.hooked = true;
            return;
        }
        catch (Exception v1) {
            logger.fatal(v1);
        }
        logger.info("shutdown already commenced", new Object[0]);
    }

    private final synchronized void removeShutdownHook() {
        try {
            this.hooked = false;
            Runtime.getRuntime().removeShutdownHook(this);
            return;
        }
        catch (Exception v1) {
            logger.fatal(v1);
        }
        logger.debug("shutdown already commenced", new Object[0]);
    }

    public static synchronized void register(LifeCycle ... param0) {
        ShutdownThread.INSTANCE.lifeCycles.addAll(Arrays.asList(param0));
        if (ShutdownThread.INSTANCE.lifeCycles.size() > 0) {
            INSTANCE.addShutdownHook();
        }
    }

    public static synchronized void unregister(LifeCycle param0) {
        ShutdownThread.INSTANCE.lifeCycles.remove(param0);
        if (ShutdownThread.INSTANCE.lifeCycles.size() == 0) {
            INSTANCE.removeShutdownHook();
        }
    }

    public static synchronized boolean isRegistered(LifeCycle param0) {
        return ShutdownThread.INSTANCE.lifeCycles.contains(param0);
    }

    /*
     * Exception decompiling
     */
    @Override
    public void run() {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         *
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [4[UNCONDITIONALDOLOOP]], but top level block is 9[SIMPLE_IF_TAKEN]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        for (LifeCycle v2 : this.lifeCycles) {
            try {
                if (v2.isRunning()) {
                    v2.stop();
                    logger.debug("Stopped {}", new Object[]{v2});
                }
                if (v2 instanceof Destroyable) {
                    ((Destroyable)v2).destroy();
                    logger.debug("Destroyed {}", new Object[]{v2});
                }
            }
            catch (Exception v3) {
                logger.debugThrowable(v3);
            }
        }
    }
}
