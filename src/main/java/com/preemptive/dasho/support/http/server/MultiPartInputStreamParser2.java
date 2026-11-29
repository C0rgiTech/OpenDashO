package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.text.EscapedStringTokenizer;
import com.preemptive.dasho.support.io.ExposedByteArrayOutputStream;
import com.preemptive.dasho.support.io.LineSplitInputStream;
import com.preemptive.dasho.support.collections.ListNormalizer;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.collections.MultiValueMap;
import com.preemptive.dasho.support.logging.MultipleExceptionsException;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FilterInputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import javax.servlet.MultipartConfigElement;
import javax.servlet.ServletInputStream;
import javax.servlet.http.Part;

@Deprecated
public class MultiPartInputStreamParser2 {
    private static final Logger LOG = ResourceLoader.getLogger(MultiPartInputStreamParser2.class);
    public static final MultipartConfigElement DEFAULT_MULTIPART_CONFIG = new MultipartConfigElement(System.getProperty("java.io.tmpdir"));
    public static final MultiValueMap<Part> EMPTY_MAP = new MultiValueMap(Collections.emptyMap());
    public InputStream inputStream;
    public MultipartConfigElement multipartConfig;
    public String contentType;
    public MultiValueMap<Part> partsByName;
    public Exception parseError;
    public File tmpDir;
    public File contextTmpDir;
    public boolean isWriteFilesWithFilenames;
    public boolean parsed;
    private EnumSet<NonCompliance> nonComplianceWarnings = EnumSet.noneOf(NonCompliance.class);

    public EnumSet<NonCompliance> getNonComplianceWarnings() {
        return this.nonComplianceWarnings;
    }

    public MultiPartInputStreamParser2(InputStream param1, String param2, MultipartConfigElement param3, File param4) {
        this.contentType = param2;
        this.multipartConfig = param3;
        this.contextTmpDir = param4;
        if (this.contextTmpDir == null) {
            this.contextTmpDir = new File(System.getProperty("java.io.tmpdir"));
        }
        if (this.multipartConfig == null) {
            this.multipartConfig = new MultipartConfigElement(this.contextTmpDir.getAbsolutePath());
        }
        if (param1 instanceof ServletInputStream && ((ServletInputStream)param1).isFinished()) {
            this.partsByName = EMPTY_MAP;
            this.parsed = true;
            return;
        }
        this.inputStream = new LineSplitInputStream(param1);
    }

    public Collection<Part> getParsedParts() {
        if (this.partsByName == null) {
            return Collections.emptyList();
        }
        Collection v1 = this.partsByName.values();
        ArrayList<Part> v2 = new ArrayList<Part>();
        Iterator v3 = v1.iterator();
        while (v3.hasNext()) {
            List v4 = (List)v3.next();
            List v5 = ListNormalizer.toList(v4, false);
            v2.addAll(v5);
        }
        return v2;
    }

   public void deleteParts() {
      if (this.parsed) {
         var v1 = this.getParsedParts();
         var v2 = new MultipleExceptionsException();

         for (Object v4 : v1) {
            try {
               ((MultiPartInputStreamParser2.MultiPart2)v4).cleanUp();
            } catch (Exception var6) {
               v2.addCause(var6);
            }
         }

         this.partsByName.clear();
         v2.printSuppressed();
      }
   }

    public Collection<Part> getParts() throws IOException {
        if (!this.parsed) {
            this.parse();
        }
        this.throwIfError();
        Collection v1 = this.partsByName.values();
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
        if (!this.parsed) {
            this.parse();
        }
        this.throwIfError();
        return this.partsByName.get(param1, 0);
    }

    public void throwIfError() throws IOException {
        if (this.parseError == null) {
            return;
        }
        if (this.parseError instanceof IOException) {
            throw (IOException)this.parseError;
        }
        if (!(this.parseError instanceof IllegalStateException)) {
            throw new IllegalStateException(this.parseError);
        }
        throw (IllegalStateException)this.parseError;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     * Could not resolve type clashes
     */
   public void parse() {
      if (!this.parsed) {
         this.parsed = true;
         long v1 = 0L;
         this.partsByName = new MultiValueMap<>();
         if (this.contentType != null && this.contentType.startsWith("multipart/form-data")) {
            try {
               if (this.multipartConfig.getLocation() == null) {
                  this.tmpDir = this.contextTmpDir;
               } else if ("".equals(this.multipartConfig.getLocation())) {
                  this.tmpDir = this.contextTmpDir;
               } else {
                  var v3 = new File(this.multipartConfig.getLocation());
                  if (v3.isAbsolute()) {
                     this.tmpDir = v3;
                  } else {
                     this.tmpDir = new File(this.contextTmpDir, this.multipartConfig.getLocation());
                  }
               }

               if (!this.tmpDir.exists()) {
                  this.tmpDir.mkdirs();
               }

               var var35 = "";
               int v4 = this.contentType.indexOf("boundary=");
               if (v4 >= 0) {
                  var v5 = this.contentType.indexOf(";", v4);
                  v5 = v5 < 0 ? this.contentType.length() : v5;
                  var35 = EscapedStringTokenizer.escape(this.unquoteParamValue(this.contentType.substring(v4, v5)).trim());
               }

               var var37 = "--" + var35;
               var v6 = var37 + "--";
               var v7 = v6.getBytes(StandardCharsets.ISO_8859_1);
               String v8 = null;

               try {
                  v8 = ((LineSplitInputStream)this.inputStream).getLineEnding();
               } catch (IOException var32) {
                  LOG.debug2("Badly formatted multipart request");
                  throw var32;
               }

               if (v8 == null) {
                  throw new IOException("Missing content for multipart request");
               }

               boolean v9 = false;
               var v10 = v8;
               v8 = v8.trim();

               while (v8 != null && !v8.equals(var37) && !v8.equals(v6)) {
                  if (!v9) {
                     LOG.debug2("Badly formatted multipart request");
                     v9 = true;
                  }

                  v8 = ((LineSplitInputStream)this.inputStream).getLineEnding();
                  v10 = v8;
                  if (v8 != null) {
                     v8 = v8.trim();
                  }
               }

               if (v8 == null || v8.length() == 0) {
                  throw new IOException("Missing initial multi part boundary");
               }

               if (v8.equals(v6)) {
                  return;
               }

               if (Character.isWhitespace(v10.charAt(0))) {
                  this.nonComplianceWarnings.add(MultiPartInputStreamParser2.NonCompliance.NO_CRLF_AFTER_PREAMBLE);
               }

               boolean v11 = false;

               label703:
               while (!v11) {
                  String v12 = null;
                  String v13 = null;
                  String v14 = null;
                  var v15 = new MultiValueMap();

                  while (true) {
                     v8 = ((LineSplitInputStream)this.inputStream).getLineEnding();
                     if (v8 == null) {
                        break label703;
                     }

                     if ("".equals(v8)) {
                        boolean var41 = false;
                        if (v12 == null) {
                           throw new IOException("Missing content-disposition");
                        }

                        var var42 = new EscapedStringTokenizer(v12, ";", false, true);
                        String var43 = null;
                        String v19 = null;

                        while (var42.hasMoreTokens()) {
                           var v20 = var42.nextToken().trim();
                           var v21 = v20.toLowerCase(Locale.ENGLISH);
                           if (v21.startsWith("form-data")) {
                              var41 = true;
                           } else if (v21.startsWith("name=")) {
                              var43 = this.unquoteParamValue(v20);
                           } else if (v21.startsWith("filename=")) {
                              v19 = this.unquoteFilenameValue(v20);
                           }
                        }

                        if (var41 && var43 != null) {
                           var var44 = new MultiPartInputStreamParser2.MultiPart2(var43, v19);
                           var44.setHeaders(v15);
                           var44.setContentType(v13);
                           this.partsByName.add(var43, var44);
                           var44.open();
                           BufferedInputStream var45 = null;
                           if ("base64".equalsIgnoreCase(v14)) {
                              this.nonComplianceWarnings.add(MultiPartInputStreamParser2.NonCompliance.BASE64_TRANSFER_ENCODING);
                              var45 = new BufferedInputStream(new MultiPartInputStreamParser2.Base64InputStream((LineSplitInputStream)this.inputStream));
                           } else if ("quoted-printable".equalsIgnoreCase(v14)) {
                              this.nonComplianceWarnings.add(MultiPartInputStreamParser2.NonCompliance.QUOTED_PRINTABLE_TRANSFER_ENCODING);
                              var45 = new BufferedInputStream(new FilterInputStream(this.inputStream) {
                                 @Override
                                 public int read() throws IOException {
                                    int v1x = this.in.read();
                                    if (v1x >= 0 && v1x == 61) {
                                       int v2 = this.in.read();
                                       int v3 = this.in.read();
                                       if (v2 < 0 || v3 < 0) {
                                          throw new IOException("Unexpected end to quoted-printable byte");
                                       }

                                       var v4x = new char[]{(char)v2, (char)v3};
                                       v1x = Integer.parseInt(new String(v4x), 16);
                                    }

                                    return v1x;
                                 }
                              });
                           } else {
                              var45 = (BufferedInputStream)this.inputStream;
                           }

                           try {
                              int v22 = -2;
                              boolean v23 = false;
                              boolean v24 = false;

                              while (true) {
                                 int v25 = 0;

                                 int v26;
                                 while ((v26 = v22 != -2 ? v22 : var45.read()) != -1) {
                                    if (this.multipartConfig.getMaxRequestSize() > 0L && ++v1 > this.multipartConfig.getMaxRequestSize()) {
                                       throw new IllegalStateException("Request exceeds maxRequestSize (" + this.multipartConfig.getMaxRequestSize() + ")");
                                    }

                                    v22 = -2;
                                    if (v26 == 13 || v26 == 10) {
                                       if (v26 == 13) {
                                          var45.mark(1);
                                          int v27 = var45.read();
                                          if (v27 != 10) {
                                             var45.reset();
                                          } else {
                                             v22 = v27;
                                          }
                                       }
                                       break;
                                    }

                                    if (v25 >= 0 && v25 < v7.length && v26 == v7[v25]) {
                                       v25++;
                                    } else {
                                       if (v23) {
                                          var44.write(13);
                                       }

                                       if (v24) {
                                          var44.write(10);
                                       }

                                       v24 = false;
                                       v23 = false;
                                       if (v25 > 0) {
                                          var44.write(v7, 0, v25);
                                       }

                                       v25 = -1;
                                       var44.write(v26);
                                    }
                                 }

                                 if (v25 > 0 && v25 < v7.length - 2 || v25 == v7.length - 1) {
                                    if (v23) {
                                       var44.write(13);
                                    }

                                    if (v24) {
                                       var44.write(10);
                                    }

                                    v24 = false;
                                    v23 = false;
                                    var44.write(v7, 0, v25);
                                    v25 = -1;
                                 }

                                 if (v25 > 0 || v26 == -1) {
                                    if (v25 == v7.length) {
                                       v11 = true;
                                    }

                                    if (v22 == 10) {
                                       int var47 = -2;
                                    }
                                    continue label703;
                                 }

                                 if (v23) {
                                    var44.write(13);
                                 }

                                 if (v24) {
                                    var44.write(10);
                                 }

                                 v23 = v26 == 13;
                                 v24 = v26 == 10 || v22 == 10;
                                 if (v22 == 10) {
                                    v22 = -2;
                                 }
                              }
                           } finally {
                              var44.close();
                           }
                        }
                        break;
                     }

                     v1 += v8.length();
                     if (this.multipartConfig.getMaxRequestSize() > 0L && v1 > this.multipartConfig.getMaxRequestSize()) {
                        throw new IllegalStateException("Request exceeds maxRequestSize (" + this.multipartConfig.getMaxRequestSize() + ")");
                     }

                     int v16 = v8.indexOf(58);
                     if (v16 > 0) {
                        var v17 = v8.substring(0, v16).trim().toLowerCase(Locale.ENGLISH);
                        var v18 = v8.substring(v16 + 1).trim();
                        v15.putSingle(v17, v18);
                        if (v17.equalsIgnoreCase("content-disposition")) {
                           v12 = v18;
                        }

                        if (v17.equalsIgnoreCase("content-type")) {
                           v13 = v18;
                        }

                        if (v17.equals("content-transfer-encoding")) {
                           v14 = v18;
                        }
                     }
                  }
               }

               if (!v11) {
                  throw new IOException("Incomplete parts");
               }

               while (v8 != null) {
                  v8 = ((LineSplitInputStream)this.inputStream).getLineEnding();
               }

               var var40 = ((LineSplitInputStream)this.inputStream).getLineEndings();
               if (var40.contains(LineSplitInputStream.LineEnding.eField)) {
                  this.nonComplianceWarnings.add(MultiPartInputStreamParser2.NonCompliance.CR_LINE_TERMINATION);
               }

               if (var40.contains(LineSplitInputStream.LineEnding.eField2)) {
                  this.nonComplianceWarnings.add(MultiPartInputStreamParser2.NonCompliance.LF_LINE_TERMINATION);
               }
            } catch (Exception var34) {
               this.parseError = var34;
            }
         }
      }
   }

    public boolean isWriteFilesWithFilenames() {
        return this.isWriteFilesWithFilenames;
    }

    private final String unquoteParamValue(String param1) {
        int v2 = param1.indexOf(61);
        String v3 = param1.substring(v2 + 1).trim();
        return EscapedStringTokenizer.unescape(v3);
    }

    private final String unquoteFilenameValue(String param1) {
        char v5;
        int v2 = param1.indexOf(61);
        String v3 = param1.substring(v2 + 1).trim();
        if (!v3.matches(".??[a-z,A-Z]\\:\\\\[^\\\\].*")) return EscapedStringTokenizer.unescapeWithOptions(v3, true);
        char v4 = v3.charAt(0);
        if (v4 == '\"' || v4 == '\'') {
            v3 = v3.substring(1);
        }
        if ((v5 = v3.charAt(v3.length() - 1)) == '\"') return v3.substring(0, v3.length() - 1);
        if (v5 != '\'') return v3;
        return v3.substring(0, v3.length() - 1);
    }

    private static class Base64InputStream
    extends InputStream {
        public LineSplitInputStream inputStream;
        public String currentLine;
        public byte[] buffer;
        public int position;
        public Base64.Decoder base64Decoder = Base64.getDecoder();

        public Base64InputStream(LineSplitInputStream param1) {
            this.inputStream = param1;
        }

        @Override
        public int read() throws IOException {
            block4: {
                block5: {
                    block2: {
                        block3: {
                            if (this.buffer != null && this.position < this.buffer.length) break block2;
                            this.currentLine = this.inputStream.getLineEnding();
                            if (this.currentLine == null) {
                                return -1;
                            }
                            if (!this.currentLine.startsWith("--")) break block3;
                            this.buffer = (this.currentLine + "\r\n").getBytes();
                            break block4;
                        }
                        if (this.currentLine.length() != 0) break block5;
                        this.buffer = "\r\n".getBytes();
                        break block4;
                    }
                    return this.buffer[this.position++];
                }
                ByteArrayOutputStream v1 = new ByteArrayOutputStream(4 * this.currentLine.length() / 3 + 2);
                v1.write(this.base64Decoder.decode(this.currentLine));
                v1.write(13);
                v1.write(10);
                this.buffer = v1.toByteArray();
            }
            this.position = 0;
            return this.buffer[this.position++];
        }
    }

    public class MultiPart2
    implements Part {
        public String name;
        public String filename;
        public File file;
        public OutputStream outputStream;
        public ExposedByteArrayOutputStream contentBuffer;
        public String contentType;
        public MultiValueMap<String> headersByName;
        public long size = 0L;
        public boolean temporary = true;

        public MultiPart2(String param2, String param3) throws IOException {
            this.name = param2;
            this.filename = param3;
        }

        public String toString() {
            return String.format("Part{n=%s,fn=%s,ct=%s,s=%d,t=%b,f=%s}", this.name, this.filename, this.contentType, this.size, this.temporary, this.file);
        }

        public void setContentType(String param1) {
            this.contentType = param1;
        }

        public void open() throws IOException {
            if (MultiPartInputStreamParser2.this.isWriteFilesWithFilenames() && this.filename != null && this.filename.trim().length() > 0) {
                this.createFile();
                return;
            }
            this.contentBuffer = new ExposedByteArrayOutputStream();
            this.outputStream = this.contentBuffer;
        }

        public void close() throws IOException {
            this.outputStream.close();
        }

        public void write(int param1) throws IOException {
            if (MultiPartInputStreamParser2.this.multipartConfig.getMaxFileSize() > 0L && this.size + 1L > MultiPartInputStreamParser2.this.multipartConfig.getMaxFileSize()) {
                throw new IllegalStateException("Multipart Mime part " + this.name + " exceeds max filesize");
            }
            if (MultiPartInputStreamParser2.this.multipartConfig.getFileSizeThreshold() > 0 && this.size + 1L > (long)MultiPartInputStreamParser2.this.multipartConfig.getFileSizeThreshold() && this.file == null) {
                this.createFile();
            }
            this.outputStream.write(param1);
            ++this.size;
        }

        public void write(byte[] param1, int param2, int param3) throws IOException {
            if (MultiPartInputStreamParser2.this.multipartConfig.getMaxFileSize() > 0L && this.size + (long)param3 > MultiPartInputStreamParser2.this.multipartConfig.getMaxFileSize()) {
                throw new IllegalStateException("Multipart Mime part " + this.name + " exceeds max filesize");
            }
            if (MultiPartInputStreamParser2.this.multipartConfig.getFileSizeThreshold() > 0 && this.size + (long)param3 > (long)MultiPartInputStreamParser2.this.multipartConfig.getFileSizeThreshold() && this.file == null) {
                this.createFile();
            }
            this.outputStream.write(param1, param2, param3);
            this.size += (long)param3;
        }

        public void createFile() throws IOException {
            Path v1 = MultiPartInputStreamParser2.this.tmpDir.toPath();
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
            this.headersByName = param1;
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
            return this.headersByName.get(param1.toLowerCase(Locale.ENGLISH), 0);
        }

        @Override
        public Collection<String> getHeaderNames() {
            return this.headersByName.keySet();
        }

        @Override
        public Collection<String> getHeaders(String param1) {
            return this.headersByName.getList(param1);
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
            return this.getContentDispositionFilename();
        }

        @Override
        public String getName() {
            return this.name;
        }

        @Override
        public long getSize() {
            return this.size;
        }

        @Override
        public void write(String param1) throws IOException {
            File v1 = new File(param1);
            if (!v1.isAbsolute()) {
                v1 = new File(MultiPartInputStreamParser2.this.tmpDir, param1);
            }
            if (this.file != null) {
                this.temporary = false;
                Path v2 = this.file.toPath();
                Files.move(v2, v1.toPath(), StandardCopyOption.REPLACE_EXISTING);
                this.file = v1;
                return;
            }
            this.temporary = false;
            this.file = v1;
            FilterOutputStream v2 = null;
            try {
                v2 = new BufferedOutputStream(new FileOutputStream(this.file));
                this.contentBuffer.writeTo(v2);
                ((BufferedOutputStream)v2).flush();
            }
            catch (Throwable v32x) {
                if (v2 != null) {
                    v2.close();
                }
                this.contentBuffer = null;
                throw v32x;
            }
            if (v2 != null) {
                v2.close();
            }
            this.contentBuffer = null;
        }

        @Override
        public void delete() throws IOException {
            if (this.file != null && this.file.exists()) {
                this.file.delete();
            }
        }

        public void cleanUp() throws IOException {
            if (this.temporary && this.file != null && this.file.exists()) {
                this.file.delete();
            }
        }

        public String getContentDispositionFilename() {
            return this.filename;
        }
    }

    public static enum NonCompliance {
        CR_LINE_TERMINATION("https://tools.ietf.org/html/rfc2046#section-4.1.1"),
        LF_LINE_TERMINATION("https://tools.ietf.org/html/rfc2046#section-4.1.1"),
        NO_CRLF_AFTER_PREAMBLE("https://tools.ietf.org/html/rfc2046#section-5.1.1"),
        BASE64_TRANSFER_ENCODING("https://tools.ietf.org/html/rfc7578#section-4.7"),
        QUOTED_PRINTABLE_TRANSFER_ENCODING("https://tools.ietf.org/html/rfc7578#section-4.7");

        public final String rfcReference;

        private NonCompliance(String param3) {
            this.rfcReference = param3;
        }

        public String getUrl() {
            return this.rfcReference;
        }
    }
}
