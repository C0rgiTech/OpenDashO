package com.preemptive.dasho;

import com.preemptive.dasho.HttpConnection2;
import com.preemptive.dasho.HttpInput;
import com.preemptive.dasho.JettyRequestState;
import java.io.IOException;

public class CommitCommand
extends HttpInput {
    public CommitCommand(JettyRequestState param1) {
        super(param1);
    }

    @Override
    public void interrupt() throws IOException {
        ((HttpConnection2)this.getRequestState().getHttpChannel().getTransport().getEndPoint()).isSecure();
    }
}

