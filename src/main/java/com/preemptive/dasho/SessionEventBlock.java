package com.preemptive.dasho;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.AbstractReportElement;
import com.preemptive.dasho.AttributionReportSection;
import com.preemptive.dasho.UniqueIdGenerator;
import java.util.Hashtable;
import java.util.Vector;

public final class SessionEventBlock
extends AbstractReportElement {
    private static final String ELEMENT_NAME;
    private static final String ATTR_NAME;
    private static final String ATTR_ACTION;
    private static final String ATTR_VALUE;
    private static final String ATTR_TIME;
    private static final String ATTR_INDEX;
    private static final String ATTR_TYPE;
    private static final Vector sessionParameters;
    private final String sessionName;
    private final String action;
    private final UniqueIdGenerator relatedSession;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
   public SessionEventBlock(UniqueIdGenerator param1, String param2, AttributionReportSection param3, Hashtable param4, int param5) {
      super(param1, param3, param4);
      this.sessionName = param2;
      switch (param5) {
         case 0:
            this.action = "tick";
            this.relatedSession = null;
            break;
         case 1:
            synchronized (sessionParameters) {
               this.action = "start";
               this.relatedSession = null;
               sessionParameters.insertElementAt(new SessionEventBlock.SessionParameter(param2, this.ijField), 0);
               break;
            }
         case 2:
            synchronized (sessionParameters) {
               this.action = "stop";
               this.relatedSession = findSession(param2);
               break;
            }
         default:
            throw new IllegalArgumentException();
      }
   }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "feature");
    }

    public void writeSectionBody(StringBuffer param1) {
        super.writeSectionBody(param1);
        SessionEventBlock.appendStringAttribute((StringBuffer)param1, (String)"group", (String)(this.relatedSession != null ? this.relatedSession : this.ijField).toString());
        SessionEventBlock.appendStringAttribute((StringBuffer)param1, (String)"name", (String)this.sessionName);
        SessionEventBlock.appendStringAttribute((StringBuffer)param1, (String)"event", (String)this.action);
    }

    private static UniqueIdGenerator findSession(String param0) {
        SessionParameter v3;
        int v2;
        block4: {
            int v1 = System.identityHashCode(Thread.currentThread());
            v2 = 0;
            boolean bl = true;
            do {
                if (!bl || (bl = false) || !true) {
                    ++v2;
                }
                if (v2 >= sessionParameters.size()) break block4;
            } while (!(v3 = (SessionParameter)sessionParameters.elementAt(v2)).matchesValue(param0, v1));
            sessionParameters.removeElementAt(v2);
            return v3.session;
        }
        v2 = 0;
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (v2 < sessionParameters.size()) continue;
            logHandler.warning("Unable to determine feature group for " + param0);
            return null;
        } while (!(v3 = (SessionParameter)sessionParameters.elementAt(v2)).matchesName(param0));
        sessionParameters.removeElementAt(v2);
        return v3.session;
    }

    static {
        sessionParameters = new Vector();
        ELEMENT_NAME = "feature";
        ATTR_NAME = "group";
        ATTR_ACTION = "name";
        ATTR_VALUE = "event";
        ATTR_TIME = "tick";
        ATTR_INDEX = "start";
        ATTR_TYPE = "stop";
    }

    private static final class SessionParameter {
        public final String name;
        public final int value;
        public final UniqueIdGenerator session;

        public SessionParameter(String param1, UniqueIdGenerator param2) {
            this.name = param1;
            this.value = System.identityHashCode(Thread.currentThread());
            this.session = param2;
        }

        public boolean matchesName(String param1) {
            return this.name.equals(param1);
        }

        public boolean matchesValue(String param1, int param2) {
            if (param2 != this.value) return false;
            if (!this.matchesName(param1)) return false;
            return true;
        }
    }

}

