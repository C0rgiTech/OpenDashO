package com.preemptive.dasho;

import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.BufferedTokenWriter;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.UnexpectedEndOfInputException;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.io.PrintWriter;
import java.util.Formatter;
import java.util.Locale;

public class ErrorCatchingPrintWriter
extends PrintWriter {
    private static final Logger context = ResourceLoader.getLogger(ErrorCatchingPrintWriter.class);
    private final BufferedTokenWriter logSink;
    private final Locale locale;
    private final String lineSeparator;
    private IOException failure;
    private boolean closed = false;
    private Formatter formatter;

    public ErrorCatchingPrintWriter(BufferedTokenWriter param1, Locale param2, String param3) {
        super(param1, false);
        this.logSink = param1;
        this.locale = param2;
        this.lineSeparator = param3;
    }

    public boolean checkErrorState(Locale param1, String param2) {
        if (this.locale == null && param1 != null) {
            return false;
        }
        if (this.lineSeparator == null && param2 != null) {
            return false;
        }
        if (!this.lineSeparator.equalsIgnoreCase(param2)) return false;
        if (!this.locale.equals(param1)) return false;
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void flushQuietly() {
        var v1 = this.lock;
        synchronized (v1) {
            this.closed = false;
            this.clearError();
            this.out = this.logSink;
            return;
        }
    }

    @Override
    public void clearError() {
        var v1 = this.lock;
        synchronized (v1) {
            this.failure = null;
            super.clearError();
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public boolean checkError() {
        var v1 = this.lock;
        synchronized (v1) {
            if (this.failure != null) return true;
            if (!super.checkError()) return false;
            return true;
        }
    }

    private final void reportFailure(Throwable param1) {
        super.setError();
        if (param1 instanceof IOException) {
            this.failure = (IOException)param1;
        } else {
            this.failure = new IOException(String.valueOf(param1));
            this.failure.initCause(param1);
        }
        if (!context.isDebugEnabled()) return;
        context.debugThrowable(param1);
    }

    @Override
    public void setError() {
        this.reportFailure(new IOException());
    }

    private final void closeQuietly() throws IOException {
        if (this.failure != null) {
            throw this.failure;
        }
        if (!this.closed) {
            return;
        }
        this.failure = new UnexpectedEndOfInputException("Stream closed");
        throw this.failure;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void flush() {
        try {
            var v1 = this.lock;
            synchronized (v1) {
                this.closeQuietly();
                this.out.flush();
                return;
            }
        }
        catch (Throwable v1) {
            this.reportFailure(v1);
            return;
        }
    }

    @Override
    public void close() {
        try {
            var v1 = this.lock;
            synchronized (v1) {
                this.out.close();
                this.closed = true;
                return;
            }
        }
        catch (InterruptedIOException v1) {
            context.debugThrowable(v1);
            Thread.currentThread().interrupt();
            return;
        }
        catch (IOException v1) {
            this.reportFailure(v1);
            return;
        }
    }

    public void writePromise(AsyncOperationListener param1) {
        var v2 = this.lock;
        synchronized (v2) {
            this.closed = true;
        }
        this.logSink.writeToken(param1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void write(int param1) {
        try {
            var v2 = this.lock;
            synchronized (v2) {
                this.closeQuietly();
                this.out.write(param1);
                return;
            }
        }
        catch (IOException v2) {
            this.reportFailure(v2);
            return;
        }
    }

    @Override
    public void write(char[] param1, int param2, int param3) {
        try {
            var v4 = this.lock;
            synchronized (v4) {
                this.closeQuietly();
                this.out.write(param1, param2, param3);
                return;
            }
        }
        catch (IOException v4) {
            this.reportFailure(v4);
            return;
        }
    }

    @Override
    public void write(char[] param1) {
        this.write(param1, 0, param1.length);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void write(String param1, int param2, int param3) {
        try {
            var v4 = this.lock;
            synchronized (v4) {
                this.closeQuietly();
                this.out.write(param1, param2, param3);
                return;
            }
        }
        catch (InterruptedIOException v4) {
            context.debugThrowable(v4);
            Thread.currentThread().interrupt();
        }
        catch (IOException v4) {
            this.reportFailure(v4);
            return;
        }
    }

    @Override
    public void write(String param1) {
        this.write(param1, 0, param1.length());
    }

    @Override
    public void print(boolean param1) {
        this.write(param1 ? "true" : "false");
    }

    @Override
    public void print(char param1) {
        this.write(param1);
    }

    @Override
    public void print(int param1) {
        this.write(String.valueOf(param1));
    }

    @Override
    public void print(long param1) {
        this.write(String.valueOf(param1));
    }

    @Override
    public void print(float param1) {
        this.write(String.valueOf(param1));
    }

    @Override
    public void print(double param1) {
        this.write(String.valueOf(param1));
    }

    @Override
    public void print(char[] param1) {
        this.write(param1);
    }

    @Override
    public void print(String param1) {
        if (param1 == null) {
            param1 = "null";
        }
        this.write(param1);
    }

    @Override
    public void print(Object param1) {
        this.write(String.valueOf(param1));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public void println() {
        try {
            var v1 = this.lock;
            synchronized (v1) {
                this.closeQuietly();
                this.out.write(System.lineSeparator());
            }
            return;
        }
        catch (InterruptedIOException v2) {
            context.debugThrowable(v2);
            Thread.currentThread().interrupt();
        }
        catch (IOException v1) {
            this.reportFailure(v1);
            return;
        }
    }

    @Override
    public void println(boolean param1) {
        this.println(Boolean.toString(param1));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void println(char param1) {
        try {
            var v2 = this.lock;
            synchronized (v2) {
                this.closeQuietly();
                this.out.write(param1);
                this.out.write(System.lineSeparator());
                return;
            }
        }
        catch (IOException v2) {
            this.reportFailure(v2);
            return;
        }
    }

    @Override
    public void println(int param1) {
        this.println(String.valueOf(param1));
    }

    @Override
    public void println(long param1) {
        this.println(String.valueOf(param1));
    }

    @Override
    public void println(float param1) {
        this.println(String.valueOf(param1));
    }

    @Override
    public void println(double param1) {
        this.println(String.valueOf(param1));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void println(char[] param1) {
        try {
            var v2 = this.lock;
            synchronized (v2) {
                this.closeQuietly();
                this.out.write(param1, 0, param1.length);
                this.out.write(System.lineSeparator());
                return;
            }
        }
        catch (IOException v2) {
            this.reportFailure(v2);
            return;
        }
    }

    @Override
    public void println(String param1) {
        if (param1 == null) {
            param1 = "null";
        }
        try {
            var v2 = this.lock;
            synchronized (v2) {
                this.closeQuietly();
                this.out.write(param1, 0, param1.length());
                this.out.write(System.lineSeparator());
                return;
            }
        }
        catch (InterruptedIOException v4) {
            context.debugThrowable(v4);
            Thread.currentThread().interrupt();
            return;
        }
        catch (IOException v2) {
            this.reportFailure(v2);
            return;
        }
    }

    @Override
    public void println(Object param1) {
        this.println(String.valueOf(param1));
    }

    @Override
    public PrintWriter printf(String param1, Object ... param2) {
        this.format(this.locale, param1, param2);
        return this;
    }

    @Override
    public PrintWriter printf(Locale param1, String param2, Object ... param3) {
        this.format(param1, param2, param3);
        return this;
    }

    @Override
    public PrintWriter format(String param1, Object ... param2) {
        this.format(this.locale, param1, param2);
        return this;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public PrintWriter format(Locale param1, String param2, Object ... param3) {
        try {
            if (param1 == null) {
                param1 = this.locale;
            }
            synchronized (this.lock) {
                this.closeQuietly();
                if (this.formatter == null) {
                    this.formatter = new Formatter(this, param1);
                } else if (!this.formatter.locale().equals(param1)) {
                    this.formatter = new Formatter(this, param1);
                }
                this.formatter.format(param1, param2, param3);
                // ** MonitorExit[v4] (shouldn't be in output)
                return this;
            }
        }
        catch (IOException v4) {
            this.reportFailure(v4);
            return this;
        }
    }
}

