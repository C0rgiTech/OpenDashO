package com.preemptive.dasho;

import com.preemptive.dasho.AbstractResourceRewriter;
import com.preemptive.dasho.AttributeNameRewriter;
import com.preemptive.dasho.CacheConfigParser;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.DomTreeHelper;
import com.preemptive.dasho.FileTreeExtractor;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.InvalidInputException;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.PackageNameQualifier;
import com.preemptive.dasho.SpringBeanScanner;
import com.preemptive.dasho.XmlUtils;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PushbackInputStream;
import java.util.Iterator;
import java.util.List;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public abstract class AbstractDomRewriter
extends AbstractResourceRewriter {
    public Document document;
    public String path;

    @Override
    public final InputStream rewrite(String param1, InputStream param2) throws Exception {
        this.logRewriting(param1);
        this.path = param1;
        PushbackInputStream v3 = new PushbackInputStream(param2, 4);
        byte[] v4 = new byte[4];
        int v5 = v3.read(v4);
        if (v5 == 4) {
            // empty if block
        }
        if (v5 > 0) {
            v3.unread(v4, 0, v5);
        }
        this.document = XmlUtils.parse(v3);
        this.normalize();
        if (this.log.isVerboseEnabled()) {
            this.log.printMessage(new InvalidInputException("File " + param1 + " contents rewritten"));
        }
        return XmlUtils.toInputStream(this.document);
    }

    public final InputStream rewriteDocument(String param1, Document param2) throws Exception {
        this.logRewriting(param1);
        this.path = param1;
        this.document = param2;
        this.normalize();
        return XmlUtils.toInputStream(this.document);
    }

    public abstract void normalize();

    public static InputStream rewriteResource(String param0, InputStream param1, ClassRepository param2, LogPrintStream param3) throws Exception {
        ByteArrayOutputStream v4 = new ByteArrayOutputStream();
        Document v5 = null;
        try {
            FileTreeExtractor.copyStream(param1, v4);
            v5 = XmlUtils.parse(new ByteArrayInputStream(v4.toByteArray()));
            if (v5 != null) {
                Element v6 = v5.getDocumentElement();
                String v7 = v6.getNodeName();
                if (v7.equals("beans")) {
                    return new SpringBeanScanner(param2, param3).rewriteDocument(param0, v5);
                }
                if (v7.equals("hibernate-mapping")) {
                    return new PackageNameQualifier(param2, param3).rewriteDocument(param0, v5);
                }
                if (v7.equals("mapping")) {
                    return new AttributeNameRewriter(param2, param3).rewriteDocument(param0, v5);
                }
                if (v7.equals("ehcache")) {
                    return new CacheConfigParser(param2, param3).rewriteDocument(param0, v5);
                }
            }
        }
        catch (RuntimeException v8) {
            throw v8;
        }
        catch (Exception v9) {
            param3.printErrorException(v9);
            param3.printMessage(new UnsupportedFormatException("Encountered issue parsing file " + param0 + " (not rewritten) - " + v9.getLocalizedMessage()));
        }
        finally {
            FileUtils.closeQuietly(param1);
        }
        if (v5 == null && param3.isVerboseEnabled()) {
            param3.printMessage(new InvalidInputException("File " + param0 + " contents not rewritten."));
        }
        return new ByteArrayInputStream(v4.toByteArray());
    }

   public AbstractDomRewriter(ClassRepository param1, LogPrintStream param2) {
      super(param1, param2);
   }

    public void rewriteElements(List<Node> param1) {
        Iterator<Node> v2 = param1.iterator();
        while (v2.hasNext()) {
            Node v3 = v2.next();
            this.rewriteElement((Element)v3);
        }
        return;
    }

    public ClassInfo rewriteDocument(String param1) {
        return this.findClassDefinition(param1);
    }

    public static String rewriteElement(ClassInfo param1) {
        return getClassName(param1);
    }

    public ClassInfo rewriteElement(Element param1) {
        Node v3;
        ClassInfo v2 = null;
        if (param1 != null && (v3 = DomTreeHelper.normalizeElement(param1)) != null && (v2 = this.rewriteDocument(v3.getNodeValue().trim())) != null) {
            v3.setNodeValue(AbstractDomRewriter.rewriteElement((ClassInfo)v2));
        }
        return v2;
    }

    public String getAttribute(NamedNodeMap param1, String param2) {
        Node v3 = param1.getNamedItem(param2);
        if (v3 != null) {
            return v3.getNodeValue();
        }
        return null;
    }

    public String getValue(Node param1) {
        Node v5;
        block3: {
            int v4;
            NodeList v3;
            String v2;
            block2: {
                v2 = this.getAttribute(param1.getAttributes(), "value");
                if (v2 != null) return v2;
                v3 = param1.getChildNodes();
                v4 = 0;
                if (!true) break block2;
                if (v4 >= v3.getLength()) return v2;
                if ("value".equals((v5 = v3.item(v4)).getNodeName())) break block3;
            }
            do {
                ++v4;
                if (v4 >= v3.getLength()) return v2;
            } while (!"value".equals((v5 = v3.item(v4)).getNodeName()));
        }
        return v5.getTextContent();
    }

    public void setValue(Node param1, String param2) {
        Node v6;
        block4: {
            int v5;
            NodeList v4;
            block3: {
                Node v3 = param1.getAttributes().getNamedItem("value");
                if (v3 != null) {
                    v3.setNodeValue(param2);
                    return;
                }
                v4 = param1.getChildNodes();
                v5 = 0;
                if (!true) break block3;
                if (v5 >= v4.getLength()) return;
                if ("value".equals((v6 = v4.item(v5)).getNodeName())) break block4;
            }
            do {
                ++v5;
                if (v5 >= v4.getLength()) return;
            } while (!"value".equals((v6 = v4.item(v5)).getNodeName()));
        }
        v6.setTextContent(param2);
    }
}

