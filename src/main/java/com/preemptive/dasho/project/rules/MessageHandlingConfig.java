package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.bytecode.constantpool.CharsetConstants;
import com.preemptive.dasho.support.http.MessageConstraints;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;

public class MessageHandlingConfig
implements Cloneable {
    public static final MessageHandlingConfig DEFAULT = new Builder().build();
    private final int bufferSize;
    private final int fragmentSizeHint;
    private final Charset charset;
    private final CodingErrorAction malformedInputAction;
    private final CodingErrorAction unmappableInputAction;
    private final MessageConstraints messageConstraints;

    public MessageHandlingConfig(int param1, int param2, Charset param3, CodingErrorAction param4, CodingErrorAction param5, MessageConstraints param6) {
        this.bufferSize = param1;
        this.fragmentSizeHint = param2;
        this.charset = param3;
        this.malformedInputAction = param4;
        this.unmappableInputAction = param5;
        this.messageConstraints = param6;
    }

    public int getBufferSize() {
        return this.bufferSize;
    }

    public int getFragmentSizeHint() {
        return this.fragmentSizeHint;
    }

    public Charset getCharset() {
        return this.charset;
    }

    public CodingErrorAction getMalformedInputAction() {
        return this.malformedInputAction;
    }

    public CodingErrorAction getUnmappableInputAction() {
        return this.unmappableInputAction;
    }

    public MessageConstraints getMessageConstraints() {
        return this.messageConstraints;
    }

    public MessageHandlingConfig clone() throws CloneNotSupportedException {
        return (MessageHandlingConfig)super.clone();
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("[bufferSize=").append(this.bufferSize).append(", fragmentSizeHint=").append(this.fragmentSizeHint).append(", charset=").append(this.charset).append(", malformedInputAction=").append(this.malformedInputAction).append(", unmappableInputAction=").append(this.unmappableInputAction).append(", messageConstraints=").append(this.messageConstraints).append("]");
        return v1.toString();
    }

    public static class Builder {
        private int bufferSize;
        private int fragmentSizeHint = -1;
        private Charset charset;
        private CodingErrorAction malformedInputAction;
        private CodingErrorAction unmappableInputAction;
        private MessageConstraints messageConstraints;

        public MessageHandlingConfig build() {
            Charset v1 = this.charset;
            if (v1 == null && (this.malformedInputAction != null || this.unmappableInputAction != null)) {
                v1 = CharsetConstants.US_ASCII;
            }
            int v2 = this.bufferSize > 0 ? this.bufferSize : 8192;
            int v3 = this.fragmentSizeHint >= 0 ? this.fragmentSizeHint : v2;
            return new MessageHandlingConfig(v2, v3, v1, this.malformedInputAction, this.unmappableInputAction, this.messageConstraints);
        }
    }
}
