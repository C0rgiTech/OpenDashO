package org.eclipse.jetty.io.ssl;

import java.util.EventListener;
import javax.net.ssl.SSLException;
import org.eclipse.jetty.io.ssl.Event;

public interface SslHandshakeListener
extends EventListener {
    default public void handshakeSucceeded(Event param1) throws SSLException {
    }

    default public void handshakeFailed(Event param1, Throwable param2) {
    }
}

