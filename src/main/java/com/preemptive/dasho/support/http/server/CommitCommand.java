package com.preemptive.dasho.support.http.server;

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
