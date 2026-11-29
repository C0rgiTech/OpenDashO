package com.preemptive.dasho;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Action;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.preemptive.dasho.AbstractReportElement;
import com.preemptive.dasho.AttributionReportSection;
import com.preemptive.dasho.ExceptionElement;
import com.preemptive.dasho.StackFrame;
import com.preemptive.dasho.UniqueIdGenerator;
import java.util.Hashtable;
import java.util.Vector;

public class FaultEventElement
extends AbstractReportElement {
    private static final String FAULT_TAG = "fault";
    private static final String EVENT_ATTRIBUTE = "event";
    private static final String COMMENT_ATTRIBUTE = "comment";
    private static final String CONTACT_ATTRIBUTE = "contact";
    private static final String[] EVENT_NAMES = new String[3];
    private final int eventIndex;
    private final Vector exceptions;
    private String comment;
    private String contact;

    public FaultEventElement(UniqueIdGenerator param1, int param2, Throwable param3, AttributionReportSection param4, Hashtable param5) {
        super(param1, param4, param5);
        this.exceptions = new Vector();
        if (param3 != null && param2 >= 0 && param2 < EVENT_NAMES.length) {
            this.eventIndex = param2;
            stringEncoder.handleFailure(param3, this);
            return;
        }
        throw new IllegalArgumentException();
    }

   public FaultEventElement(
      UniqueIdGenerator param1, String param2, String param3, int param4, StackFrame[] param5, AttributionReportSection param6, Hashtable param7
   ) {
      super(param1, param6, param7);
      this.exceptions = new Vector();
      if (param3 != null && param2 != null && param4 >= 0 && param4 < EVENT_NAMES.length) {
         this.eventIndex = param4;
         var v8 = new ExceptionElement(param2, param3);
         boolean v9 = false;
         if (param5 != null) {
            int v10 = param5.length;

            for (int v11 = 0; v11 < v10; v11++) {
               if (param5[v11] != null) {
                  v8.addChild(param5[v11]);
                  v9 = true;
               }
            }
         }

         if (!v9) {
            v8.addChild(StackFrame.copy());
         }

         this.addException(v8);
      } else {
         throw new IllegalArgumentException();
      }
   }

    public void addException(ExceptionElement param1) {
        param1.setSeq(this.exceptions.size());
        this.exceptions.addElement(param1);
    }

    public void setComment(String param1) {
        this.comment = FaultEventElement.truncate((String)FaultEventElement.trimOrEmpty((String)param1), (int)500);
    }

    public void setContact(String param1) {
        this.contact = FaultEventElement.truncate((String)FaultEventElement.trimOrEmpty((String)param1), (int)500);
    }

    public void writeSectionHeader(StringBuffer param1) {
        this.appendElementStart(param1, "fault");
    }

    public boolean hasChildren() {
        if (super.hasChildren()) return true;
        if (this.exceptions.size() <= 0) return false;
        return true;
    }

    public void writeSectionBody(StringBuffer param1) {
        super.writeSectionBody(param1);
        XmlEscapeUtils.appendStringAttribute((StringBuffer)param1, (String)"event", (String)EVENT_NAMES[this.eventIndex]);
        XmlEscapeUtils.appendElement((StringBuffer)param1, (String)"comment", (String)this.comment);
        XmlEscapeUtils.appendElement((StringBuffer)param1, (String)"contact", (String)this.contact);
    }

    public void writeChildren(StringBuffer param1) {
        super.writeChildren(param1);
        int v2 = this.exceptions.size();
        int v3 = 0;
        while (v3 < v2) {
            ((ExceptionElement)this.exceptions.elementAt(v3)).writeSectionHeader(param1);
            ++v3;
        }
        return;
    }

    static {
        FaultEventElement.EVENT_NAMES[0] = "thrown";
        FaultEventElement.EVENT_NAMES[1] = "caught";
        FaultEventElement.EVENT_NAMES[2] = "uncaught";
    }

}
