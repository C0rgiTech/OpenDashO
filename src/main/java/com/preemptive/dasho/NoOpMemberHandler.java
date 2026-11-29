package com.preemptive.dasho;

import com.preemptive.dasho.TypeToken;

public class NoOpMemberHandler
extends TypeToken {
    public NoOpMemberHandler(String param1) {
        super(param1, Object.class);
    }

    @Override
    public Class<?>[] getParameterTypes() {
        return new Class[0];
    }

    @Override
    public void setValue(Object param1, Object param2) throws Exception {
    }
}

