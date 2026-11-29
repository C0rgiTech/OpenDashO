package com.preemptive.dasho.support.http;

public class SocketOptions
implements Cloneable {
    public static final SocketOptions defaults = new Builder().build();
    private final int soTimeout;
    private final boolean soReuseAddress;
    private final int soLinger;
    private final boolean tcpNoDelay;
    private final boolean soKeepAlive;
    private final int sendBufferSize;
    private final int receiveBufferSize;
    private final int backlogSize;

    public SocketOptions(int param1, boolean param2, int param3, boolean param4, boolean param5, int param6, int param7, int param8) {
        this.soTimeout = param1;
        this.soReuseAddress = param2;
        this.soLinger = param3;
        this.tcpNoDelay = param4;
        this.soKeepAlive = param5;
        this.sendBufferSize = param6;
        this.receiveBufferSize = param7;
        this.backlogSize = param8;
    }

    public int getSoLinger() {
        return this.soTimeout;
    }

    public boolean isReuseAddress() {
        return this.soReuseAddress;
    }

    public int getSoTimeout() {
        return this.soLinger;
    }

    public boolean isKeepAlive() {
        return this.tcpNoDelay;
    }

    public boolean isTcpNoDelay() {
        return this.soKeepAlive;
    }

    public int getSendBufferSize() {
        return this.sendBufferSize;
    }

    public int getReceiveBufferSize() {
        return this.receiveBufferSize;
    }

    public SocketOptions clone() throws CloneNotSupportedException {
        return (SocketOptions)super.clone();
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("[soTimeout=").append(this.soTimeout).append(", soReuseAddress=").append(this.soReuseAddress).append(", soLinger=").append(this.soLinger).append(", soKeepAlive=").append(this.tcpNoDelay).append(", tcpNoDelay=").append(this.soKeepAlive).append(", sndBufSize=").append(this.sendBufferSize).append(", rcvBufSize=").append(this.receiveBufferSize).append(", backlogSize=").append(this.backlogSize).append("]");
        return v1.toString();
    }

    public static class Builder {
        private int soTimeout;
        private boolean soReuseAddress;
        private int soLinger = -1;
        private boolean tcpNoDelay;
        private boolean soKeepAlive = true;
        private int sendBufferSize;
        private int receiveBufferSize;
        private int backlogSize;

        public SocketOptions build() {
            return new SocketOptions(this.soTimeout, this.soReuseAddress, this.soLinger, this.tcpNoDelay, this.soKeepAlive, this.sendBufferSize, this.receiveBufferSize, this.backlogSize);
        }
    }
}
