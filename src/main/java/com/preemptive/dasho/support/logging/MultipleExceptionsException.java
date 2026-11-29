package com.preemptive.dasho.support.logging;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class MultipleExceptionsException
extends Exception {
    private List<Throwable> causes;

    public MultipleExceptionsException() {
        super("Multiple exceptions", null, false, false);
        this.causes = new ArrayList<Throwable>();
    }

    private MultipleExceptionsException(List<Throwable> param1) {
        super("Multiple exceptions");
        this.causes = new ArrayList<Throwable>(param1);
        if (param1.size() > 0) {
            this.initCause(param1.get(0));
        }
        Iterator<Throwable> v2 = param1.iterator();
        while (v2.hasNext()) {
            Throwable v3 = v2.next();
            if (v3 == this) continue;
            this.addSuppressed(v3);
        }
        return;
    }

    public void addCause(Throwable param1) {
        if (param1 instanceof MultipleExceptionsException) {
            MultipleExceptionsException v2 = (MultipleExceptionsException)param1;
            this.causes.addAll(v2.causes);
        } else {
            this.causes.add(param1);
        }
    }

    public int getCount() {
        if (this.causes == null) {
            return 0;
        }
        int n = this.causes.size();
        return n;
    }

    public Throwable getCauseAt(int param1) {
        return this.causes.get(param1);
    }

    public void printAll() throws Exception {
        if (this.causes == null) {
            return;
        }
        switch (this.causes.size()) {
            case 1: {
                Throwable v1 = this.causes.get(0);
                if (v1 instanceof Error) {
                    throw (Error)v1;
                }
                if (!(v1 instanceof Exception)) {
                    throw new MultipleExceptionsException(this.causes);
                }
                throw (Exception)v1;
            }
            case 0: {
                return;
            }
        }
        throw new MultipleExceptionsException(this.causes);
    }

    public void printSuppressed() throws Error {
        if (this.causes == null) {
            return;
        }
        switch (this.causes.size()) {
            default: {
                throw new RuntimeException(new MultipleExceptionsException(this.causes));
            }
            case 0: {
                return;
            }
            case 1:
        }
        Throwable v1 = this.causes.get(0);
        if (!(v1 instanceof Error)) {
            if (!(v1 instanceof RuntimeException)) throw new RuntimeException(v1);
            throw (RuntimeException)v1;
        }
        throw (Error)v1;
    }

    public void clearCauses() throws MultipleExceptionsException {
        if (this.causes == null) {
            return;
        }
        if (this.causes.size() > 0) {
            throw new MultipleExceptionsException(this.causes);
        }
    }

    @Override
    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append(MultipleExceptionsException.class.getSimpleName());
        if (this.causes != null && this.causes.size() > 0) {
            v1.append(this.causes);
        } else {
            v1.append("[]");
        }
        return v1.toString();
    }
}
