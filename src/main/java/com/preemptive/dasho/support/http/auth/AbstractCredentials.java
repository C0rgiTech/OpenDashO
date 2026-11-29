package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.support.logging.BoundsCounter;
import com.preemptive.dasho.bytecode.constantpool.CharsetConstants;
import com.preemptive.dasho.support.text.CharsetSupport;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.http.HttpResponse3;
import com.preemptive.dasho.support.http.NamedItemRegistry;
import com.preemptive.dasho.support.http.ProxyDirection;
import com.preemptive.dasho.bytecode.instructions.StackFrameTable;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectStreamException;
import java.io.Serializable;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public abstract class AbstractCredentials
extends AuthSchemeHeaderParser
implements Serializable {
    private static final long serialVersionUID = -2845454858205884623L;
    private final Map<String, String> charset = new HashMap<String, String>();
    private transient Charset principal;

    public AbstractCredentials(Charset param1) {
        this.principal = param1 != null ? param1 : CharsetConstants.US_ASCII;
    }

    public AbstractCredentials() {
        this(CharsetConstants.US_ASCII);
    }

    public Charset getCharset() {
        Charset charset;
        if (this.principal != null) {
            charset = this.principal;
            return charset;
        }
        charset = CharsetConstants.US_ASCII;
        return charset;
    }

    public final String getCredentials(HttpResponse3 param1) {
        String v2 = (String)param1.getParams().getParameter("http.auth.credential-charset");
        if (v2 == null) {
            v2 = this.getCharset().name();
        }
        return v2;
    }

    @Override
    public void parseChallengeElement(GrowableCharBuffer param1, int param2, int param3) throws AuthenticationException {
        StackFrameTable v4 = StackFrameTable.firstChild;
        BoundsCounter v5 = new BoundsCounter(param2, param1.length());
        NamedItemRegistry[] v6 = v4.parseHeaders(param1, v5);
        this.charset.clear();
        for (NamedItemRegistry v9 : v6) {
            this.charset.put(v9.getName().toLowerCase(Locale.ROOT), v9.getDescription());
        }
    }

    public Map<String, String> getParameterMap() {
        return this.charset;
    }

    public String normalizeCredential(String param1) {
        if (param1 == null) {
            return null;
        }
        return this.charset.get(param1.toLowerCase(Locale.ROOT));
    }

    @Override
    public String getRealm() {
        return this.normalizeCredential("realm");
    }

    private final void writeObject(ObjectOutputStream param1) throws IOException {
        param1.defaultWriteObject();
        param1.writeUTF(this.principal.name());
        param1.writeObject((Object)this.schemeType);
    }

    private final void readObject(ObjectInputStream param1) throws IOException, ClassNotFoundException {
        param1.defaultReadObject();
        this.principal = CharsetSupport.forName(param1.readUTF());
        if (this.principal == null) {
            this.principal = CharsetConstants.US_ASCII;
        }
        this.schemeType = (ProxyDirection)((Object)param1.readObject());
    }

    private final void readObjectNoData() throws ObjectStreamException {
    }
}
