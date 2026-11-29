package com.preemptive.dasho.support.http.server;
import com.preemptive.dasho.support.logging.MultipleExceptionsException;


import com.preemptive.dasho.support.io.ByteBufferUtil;
import com.preemptive.dasho.support.text.EscapedStringTokenizer;
import com.preemptive.dasho.support.io.ExposedByteArrayOutputStream;
import com.preemptive.dasho.support.collections.ListNormalizer;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.MultiPartParser;
import com.preemptive.dasho.support.collections.MultiValueMap;
import com.preemptive.dasho.support.text.StringCache;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import javax.servlet.MultipartConfigElement;
import javax.servlet.ServletInputStream;
import javax.servlet.http.Part;

public class MultiPartInputStreamParser {
    private static final Logger LOG = ResourceLoader.getLogger(MultiPartInputStreamParser.class);
    private static final MultiValueMap<Part> EMPTY_HEADERS = new MultiValueMap(Collections.emptyMap());
    private final MultiValueMap<Part> parts;
    private final EnumSet<MultiPartState> states = EnumSet.noneOf(MultiPartState.class);
    private InputStream inputStreamField;
    private MultipartConfigElement config;
    private String contentType;
    private Throwable error;
    private File location;
    private File partsDirectory;
    private boolean parsed;
    private boolean deleted;
    private int bufferSize = 16384;

    public EnumSet<MultiPartState> getStates() {
        return this.states;
    }

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
   public MultiPartInputStreamParser(InputStream param1, String param2, MultipartConfigElement param3, File param4) {
      this.contentType = param2;
      this.config = param3;
      this.partsDirectory = param4;
      if (this.partsDirectory == null) {
         this.partsDirectory = new File(System.getProperty("java.io.tmpdir"));
      }

      if (this.config == null) {
         this.config = new MultipartConfigElement(this.partsDirectory.getAbsolutePath());
      }

      var v5 = new MultiValueMap();
      if (param1 instanceof ServletInputStream && ((ServletInputStream)param1).isFinished()) {
         v5 = EMPTY_HEADERS;
         this.deleted = true;
      }

      if (!this.deleted) {
         this.inputStreamField = new BufferedInputStream(param1);
      }

      this.parts = v5;
   }

    /*
     * Exception decompiling
     */
    public void close() {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         *
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [2[UNCONDITIONALDOLOOP]], but top level block is 0[TRYBLOCK]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        MultipleExceptionsException v1 = null;
        try {
            Iterator v2 = this.parts.values().iterator();
            while (v2.hasNext()) {
                List v3 = (List)v2.next();
                for (Part v5 : (List<Part>)v3) {
                    ((MultiPartInputStreamParser.MultiPart)v5).delete();
                }
            }
        }
        catch (Exception v6) {
            if (v1 == null) {
                v1 = new MultipleExceptionsException();
            }
            v1.addCause(v6);
        }
        this.parts.clear();
        if (v1 != null) {
            v1.printSuppressed();
        }
    }

    public Collection<Part> getParts() throws IOException {
        if (!this.deleted) {
            this.delete();
        }
        this.parse();
        if (this.parts.isEmpty()) {
            return Collections.emptyList();
        }
        Collection v1 = this.parts.values();
        ArrayList<Part> v2 = new ArrayList<Part>();
        Iterator v3 = v1.iterator();
        while (v3.hasNext()) {
            List v4 = (List)v3.next();
            List v5 = ListNormalizer.toList(v4, false);
            v2.addAll(v5);
        }
        return v2;
    }

    public Part getPart(String param1) throws IOException {
        if (!this.deleted) {
            this.delete();
        }
        this.parse();
        return this.parts.get(param1, 0);
    }

    public void parse() throws IOException {
        if (this.error == null) {
            return;
        }
        if (LOG.isDebugEnabled()) {
            LOG.debugThrowableMessage("MultiPart parsing failure ", this.error);
        }
        this.error.addSuppressed(new Throwable());
        if (this.error instanceof IOException) {
            throw (IOException)this.error;
        }
        if (!(this.error instanceof IllegalStateException)) {
            throw new IllegalStateException(this.error);
        }
        throw (IllegalStateException)this.error;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public void delete() {
      if (!this.deleted) {
         this.deleted = true;
         MultiPartParser v1 = null;
         var v2 = new MultiPartInputStreamParser.MultiPartParser2();

         try {
            if (this.contentType == null || !this.contentType.startsWith("multipart/form-data")) {
               return;
            }

            if (this.config.getLocation() == null) {
               this.location = this.partsDirectory;
            } else if ("".equals(this.config.getLocation())) {
               this.location = this.partsDirectory;
            } else {
               var v3 = new File(this.config.getLocation());
               if (v3.isAbsolute()) {
                  this.location = v3;
               } else {
                  this.location = new File(this.partsDirectory, this.config.getLocation());
               }
            }

            if (!this.location.exists()) {
               this.location.mkdirs();
            }

            var var11 = "";
            int v4 = this.contentType.indexOf("boundary=");
            if (v4 >= 0) {
               var v5 = this.contentType.indexOf(";", v4);
               v5 = v5 < 0 ? this.contentType.length() : v5;
               var11 = EscapedStringTokenizer.escape(parseNameValue(this.contentType.substring(v4, v5)).trim());
            }

            v1 = new MultiPartParser(v2, var11);
            var var13 = new byte[this.bufferSize];
            long v6 = 0L;

            while (true) {
               int v8 = this.inputStreamField.read(var13);
               if (v8 > 0) {
                  v6 += v8;
                  if (this.config.getMaxRequestSize() > 0L && v6 > this.config.getMaxRequestSize()) {
                     this.error = new IllegalStateException("Request exceeds maxRequestSize (" + this.config.getMaxRequestSize() + ")");
                     return;
                  }

                  var v9 = ByteBufferUtil.wrapBytes(var13);
                  ((Buffer)v9).limit(v8);
                  if (v1.parse(v9, false)) {
                     break;
                  }

                  if (v9.hasRemaining()) {
                     throw new IllegalStateException("Buffer did not fully consume");
                  }
               } else if (v8 == -1) {
                  v1.parse(ByteBufferUtil.EMPTY_BUFFER, true);
                  break;
               }
            }

            if (this.error != null) {
               return;
            }

            if (v1.getState() != MultiPartParser.ParserState.END) {
               if (v1.getState() == MultiPartParser.ParserState.PREAMBLE) {
                  this.error = new IOException("Missing initial multi part boundary");
               } else {
                  this.error = new IOException("Incomplete Multipart");
               }
            }

            if (LOG.isDebugEnabled()) {
               LOG.debug("Parsing Complete {} err={}", v1, this.error);
            }
         } catch (Throwable var10) {
            this.error = var10;
            if (v1 != null) {
               v1.parse(ByteBufferUtil.EMPTY_BUFFER, true);
            }
         }
      }
   }

    public boolean isEmpty() {
        return this.parsed;
    }

    private static String parseNameValue(String param0) {
        int v1 = param0.indexOf(61);
        String v2 = param0.substring(v1 + 1).trim();
        return EscapedStringTokenizer.unescape(v2);
    }

    private static String parseFileNameValue(String param0) {
        char v4;
        int v1 = param0.indexOf(61);
        String v2 = param0.substring(v1 + 1).trim();
        if (!v2.matches(".??[a-z,A-Z]\\:\\\\[^\\\\].*")) {
            return EscapedStringTokenizer.unescapeWithOptions(v2, true);
        }
        char v3 = v2.charAt(0);
        if (v3 == '\"' || v3 == '\'') {
            v2 = v2.substring(1);
        }
        if ((v4 = v2.charAt(v2.length() - 1)) == '\"') return v2.substring(0, v2.length() - 1);
        if (v4 != '\'') return v2;
        return v2.substring(0, v2.length() - 1);
    }

    public static /* synthetic */ String accessParseNameValue(String param0) {
        return MultiPartInputStreamParser.parseNameValue(param0);
    }

    public static /* synthetic */ String accessParseFileNameValue(String param0) {
        return MultiPartInputStreamParser.parseFileNameValue(param0);
    }

    public static /* synthetic */ MultiValueMap accessHeaders(MultiPartInputStreamParser param0) {
        return param0.parts;
    }

    public static /* synthetic */ Throwable accessError(MultiPartInputStreamParser param0, Throwable param1) {
        param0.error = param1;
        return param1;
    }

    public class MultiPartParser2
    implements MultiPartParser.MultiPartHandler {
        private MultiPart currentPart = null;
        private String partName = null;
        private String fileName = null;
        private MultiValueMap<String> headers = new MultiValueMap();

        @Override
        public boolean isFormField() {
            return true;
        }

        @Override
        public void setContentDisposition(String param1, String param2) {
            this.headers.putSingle(StringCache.toLowerCase(param1), param2);
            if (param1.equalsIgnoreCase("content-disposition")) {
                this.partName = param2;
            } else if (param1.equalsIgnoreCase("content-type")) {
                this.fileName = param2;
            }
            if (param1.equalsIgnoreCase("content-transfer-encoding") && !"8bit".equalsIgnoreCase(param2) && !"binary".equalsIgnoreCase(param2)) {
                MultiPartInputStreamParser.this.states.add(MultiPartState.DELETED);
            }
        }

        @Override
      public boolean isEncoded() {
         if (MultiPartInputStreamParser.LOG.isDebugEnabled()) {
            MultiPartInputStreamParser.LOG.debug("headerComplete {}", this);
         }

         try {
            var v1 = false;
            if (this.partName == null) {
               throw new IOException("Missing content-disposition");
            } else {
               var v2 = new EscapedStringTokenizer(this.partName, ";", false, true);
               String v3 = null;
               String v4 = null;

               while (v2.hasMoreTokens()) {
                  var v5 = v2.nextToken().trim();
                  var v6 = StringCache.toLowerCase(v5);
                  if (v6.startsWith("form-data")) {
                     v1 = true;
                  } else if (v6.startsWith("name=")) {
                     v3 = MultiPartInputStreamParser.parseNameValue(v5);
                  } else if (v6.startsWith("filename=")) {
                     v4 = MultiPartInputStreamParser.parseFileNameValue(v5);
                  }
               }

               if (!v1) {
                  throw new IOException("Part not form-data");
               } else if (v3 == null) {
                  throw new IOException("No name in part");
               } else {
                  this.currentPart = MultiPartInputStreamParser.this.new MultiPart(v3, v4);
                  this.currentPart.setHeaders(this.headers);
                  this.currentPart.setContentType(this.fileName);
                  MultiPartInputStreamParser.this.parts.add(v3, this.currentPart);

                  try {
                     this.currentPart.openOutputStream();
                     return false;
                  } catch (IOException var7) {
                     MultiPartInputStreamParser.this.error = var7;
                     return true;
                  }
               }
            }
         } catch (Exception var8) {
            MultiPartInputStreamParser.this.error = var8;
            return true;
         }
      }

        @Override
      public boolean handleContent(ByteBuffer param1, boolean param2) {
         if (this.currentPart == null) {
            return false;
         } else {
            IOException var10000;
            label41: {
               if (ByteBufferUtil.isEmpty(param1)) {
                  try {
                     this.currentPart.write(param1.array(), param1.arrayOffset() + param1.position(), param1.remaining());
                  } catch (IOException var5) {
                     var10000 = var5;
                     break label41;
                  }
               }

               if (!param2) {
                  return false;
               }

               try {
                  this.currentPart.closeOutputStream();
                  return false;
               } catch (IOException var4) {
                  var10000 = var4;
               }
            }

            var v3 = var10000;
            MultiPartInputStreamParser.this.error = v3;
            return true;
         }
      }

        @Override
        public void closePart() {
            this.reset();
        }

        @Override
        public void finishPart() {
            if (LOG.isDebugEnabled()) {
                LOG.debug("Early EOF {}", MultiPartInputStreamParser.this);
            }
            try {
                if (this.currentPart == null) return;
                this.currentPart.closeOutputStream();
                return;
            }
            catch (IOException v1) {
                LOG.warnWithError("part could not be closed", v1);
                return;
            }
        }

        public void reset() {
            this.currentPart = null;
            this.partName = null;
            this.fileName = null;
            this.headers = new MultiValueMap();
        }
    }

    public class MultiPart
    implements Part {
        public String name;
        public String submittedFileName;
        public File file;
        public OutputStream outputStream;
        public ExposedByteArrayOutputStream contentBuffer;
        public String contentType;
        public MultiValueMap<String> headers;
        public long size = 0L;
        public boolean bufferInMemory = true;

        public MultiPart(String param2, String param3) {
            this.name = param2;
            this.submittedFileName = param3;
        }

        public String toString() {
            return String.format("Part{n=%s,fn=%s,ct=%s,s=%d,tmp=%b,file=%s}", this.name, this.submittedFileName, this.contentType, this.size, this.bufferInMemory, this.file);
        }

        public void setContentType(String param1) {
            this.contentType = param1;
        }

        public void openOutputStream() throws IOException {
            if (MultiPartInputStreamParser.this.isEmpty() && this.submittedFileName != null && !this.submittedFileName.trim().isEmpty()) {
                this.switchToFile();
            } else {
                this.contentBuffer = new ExposedByteArrayOutputStream();
                this.outputStream = this.contentBuffer;
            }
        }

        public void closeOutputStream() throws IOException {
            this.outputStream.close();
        }

        public void write(byte[] param1, int param2, int param3) throws IOException {
            if (MultiPartInputStreamParser.this.config.getMaxFileSize() > 0L && this.size + (long)param3 > MultiPartInputStreamParser.this.config.getMaxFileSize()) {
                throw new IllegalStateException("Multipart Mime part " + this.name + " exceeds max filesize");
            }
            if (MultiPartInputStreamParser.this.config.getFileSizeThreshold() > 0 && this.size + (long)param3 > (long)MultiPartInputStreamParser.this.config.getFileSizeThreshold() && this.file == null) {
                this.switchToFile();
            }
            this.outputStream.write(param1, param2, param3);
            this.size += (long)param3;
        }

        public void switchToFile() throws IOException {
            Path v1 = MultiPartInputStreamParser.this.location.toPath();
            Path v2 = Files.createTempFile(v1, "MultiPart", "", new FileAttribute[0]);
            this.file = v2.toFile();
            OutputStream v3 = Files.newOutputStream(v2, StandardOpenOption.WRITE);
            BufferedOutputStream v4 = new BufferedOutputStream(v3);
            if (this.size > 0L && this.outputStream != null) {
                this.outputStream.flush();
                this.contentBuffer.writeTo(v4);
                this.outputStream.close();
            }
            this.contentBuffer = null;
            this.outputStream = v4;
        }

        public void setHeaders(MultiValueMap<String> param1) {
            this.headers = param1;
        }

        @Override
        public String getContentType() {
            return this.contentType;
        }

        @Override
        public String getHeader(String param1) {
            if (param1 == null) {
                return null;
            }
            return this.headers.get(StringCache.toLowerCase(param1), 0);
        }

        @Override
        public Collection<String> getHeaderNames() {
            return this.headers.keySet();
        }

        @Override
        public Collection<String> getHeaders(String param1) {
            List<String> list;
            List<String> v2 = this.headers.getList(param1);
            if (v2 == null) {
                list = Collections.emptyList();
                return list;
            }
            list = v2;
            return list;
        }

        @Override
        public InputStream getInputStream() throws IOException {
            if (this.file != null) {
                return new BufferedInputStream(new FileInputStream(this.file));
            }
            return new ByteArrayInputStream(this.contentBuffer.getBuffer(), 0, this.contentBuffer.size());
        }

        @Override
        public String getSubmittedFileName() {
            return this.resolveSubmittedFileName();
        }

        @Override
        public String getName() {
            return this.name;
        }

        @Override
        public long getSize() {
            return this.size;
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        @Override
        public void write(String param1) throws IOException {
            if (this.file != null) {
                Path v22 = this.file.toPath();
                Path v3 = v22.resolveSibling(param1);
                Files.move(v22, v3, StandardCopyOption.REPLACE_EXISTING);
                this.file = v3.toFile();
                return;
            }
            this.bufferInMemory = false;
            this.file = new File(MultiPartInputStreamParser.this.location, param1);
            try (java.io.OutputStream v22 = new BufferedOutputStream(new FileOutputStream(this.file))) {
                this.contentBuffer.writeTo(v22);
                v22.flush();
            }
            this.contentBuffer = null;
        }

        @Override
        public void delete() throws IOException {
            if (this.file != null && this.file.exists() && !this.file.delete()) {
                throw new IOException("Could Not Delete File");
            }
        }

        public void deleteFile() throws IOException {
            if (this.bufferInMemory) {
                this.delete();
            }
        }

        public String resolveSubmittedFileName() {
            return this.submittedFileName;
        }
    }

    public static enum MultiPartState {
        DELETED("https://tools.ietf.org/html/rfc7578#section-4.7");

        public final String stateName;

        private MultiPartState(String param3) {
            this.stateName = param3;
        }

        public String getStateName() {
            return this.stateName;
        }
    }

    public static MultipartConfigElement accessConfig(MultiPartInputStreamParser inst) {
        return inst.config;
    }

    public static File accessLocation(MultiPartInputStreamParser inst) {
        return inst.location;
    }

    public static EnumSet accessStates(MultiPartInputStreamParser inst) {
        return inst.states;
    }

    public static Logger accessLog() {
        return LOG;
    }
}
