package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNamedElement;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.AuthSchemeHeaderParser;
import com.preemptive.dasho.AuthenticationException;
import com.preemptive.dasho.BasicHeader2;
import com.preemptive.dasho.ConfigurationException;
import com.preemptive.dasho.Credentials2;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.NTCredentials;
import com.preemptive.dasho.NtlmEngine;
import com.preemptive.dasho.NtlmEngineImpl;

public class NtlmScheme
extends AuthSchemeHeaderParser {
    private final NtlmEngine engine;
    private NtlmState state;
    private String schemeName;

    public NtlmScheme(NtlmEngine param1) {
        ArgumentAssertions.checkNotNull(param1, "NTLM engine");
        this.engine = param1;
        this.state = NtlmState.UNINITIATED;
        this.schemeName = null;
    }

    public NtlmScheme() {
        this(new NtlmEngineImpl());
    }

    @Override
    public String getSchemeName() {
        return "ntlm";
    }

    @Override
    public String getRealm() {
        return null;
    }

    @Override
    public boolean isConnectionBased() {
        return true;
    }

    @Override
    public void parseChallengeElement(GrowableCharBuffer param1, int param2, int param3) throws AuthenticationException {
        this.schemeName = param1.subSequence(param2, param3);
        if (this.schemeName.isEmpty()) {
            if (this.state == NtlmState.UNINITIATED) {
                this.state = NtlmState.CHALLENGE_RECEIVED;
                return;
            }
            this.state = NtlmState.FAILED;
            return;
        }
        if (this.state.compareTo(NtlmState.MSG_TYPE1_GENERATED) < 0) {
            this.state = NtlmState.FAILED;
            throw new AuthenticationException("Out of sequence NTLM response message");
        }
        if (this.state != NtlmState.MSG_TYPE1_GENERATED) return;
        this.state = NtlmState.MSG_TYPE2_RECEVIED;
    }

    @Override
    public AttributeValue authenticate(Credentials2 param1, HttpResponse3 param2) throws AbstractNamedElement {
        String v4;
        block7: {
            NTCredentials v3;
            block6: {
                try {
                    v3 = (NTCredentials)param1;
                    if (this.state == NtlmState.FAILED) {
                        throw new AbstractNamedElement("NTLM authentication failed");
                    }
                    if (this.state != NtlmState.CHALLENGE_RECEIVED) break block6;
                }
                catch (ClassCastException classCastException) {
                    throw new ConfigurationException("Credentials cannot be used for NTLM authentication: " + param1.getClass().getName());
                }
                v4 = this.engine.generateType1Message(v3.getDomain(), v3.getWorkstation());
                this.state = NtlmState.MSG_TYPE1_GENERATED;
                break block7;
            }
            if (this.state != NtlmState.MSG_TYPE2_RECEVIED) {
                throw new AbstractNamedElement("Unexpected state: " + (Object)((Object)this.state));
            }
            v4 = this.engine.computeDigestResponse(v3.getUserName(), v3.getPassword(), v3.getDomain(), v3.getWorkstation(), this.schemeName);
            this.state = NtlmState.MSG_TYPE3_GENERATED;
        }
        GrowableCharBuffer v5 = new GrowableCharBuffer(32);
        if (this.isProxy()) {
            v5.appendString("Proxy-Authorization");
        } else {
            v5.appendString("Authorization");
        }
        v5.appendString(": NTLM ");
        v5.appendString(v4);
        return new BasicHeader2(v5);
    }

    @Override
    public boolean isComplete() {
        if (this.state == NtlmState.MSG_TYPE3_GENERATED) return true;
        if (this.state != NtlmState.FAILED) return false;
        return true;
    }

    public static enum NtlmState {
        UNINITIATED,
        CHALLENGE_RECEIVED,
        MSG_TYPE1_GENERATED,
        MSG_TYPE2_RECEVIED,
        MSG_TYPE3_GENERATED,
        FAILED;

    }
}

