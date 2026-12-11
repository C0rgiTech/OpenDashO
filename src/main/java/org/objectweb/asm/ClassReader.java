package org.objectweb.asm;

import com.preemptive.dasho.bytecode.asm.InvokeDynamicEntry;
import com.preemptive.dasho.bytecode.asm.MethodVisitorState;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ClassReader {
    @Deprecated
    public final byte[] b;
    public final int header;
    public final byte[] classFileBuffer;
    private final int[] constantPoolOffsets;
    private final String[] constantUtf8Values;
    private final InvokeDynamicEntry[] invokeDynamicCache;
    private final int[] bootstrapMethodOffsets;
    private final int maxStringLength;

    public ClassReader(byte[] classFile) {
        this(classFile, 0, classFile.length);
    }

    public ClassReader(byte[] classFile, int classFileOffset, int classFileLength) {
        this(classFile, classFileOffset, true);
    }

   public ClassReader(byte[] param1, int classFileOffset, boolean checkClassVersion) {
      this.classFileBuffer = param1;
      this.b = param1;
      if (checkClassVersion && this.readShort(classFileOffset + 6) > 70) {
         short param0 = this.readShort(classFileOffset + 6);
         throw new IllegalArgumentException("Unsupported class file major version " + param0);
      } else {
         int constantPoolCount = this.readUnsignedShort(classFileOffset + 8);
         this.constantPoolOffsets = new int[constantPoolCount];
         this.constantUtf8Values = new String[constantPoolCount];
         int currentCpInfoIndex = 1;
         int currentCpInfoOffset = classFileOffset + 10;
         int currentMaxStringLength7 = 0;
         boolean hasBootstrapMethods = false;
         boolean hasConstantDynamic = false;

         while (currentCpInfoIndex < constantPoolCount) {
            this.constantPoolOffsets[currentCpInfoIndex++] = currentCpInfoOffset + 1;
            int v10;
            switch (param1[currentCpInfoOffset]) {
               case 1:
                  v10 = 3 + this.readUnsignedShort(currentCpInfoOffset + 1);
                  if (v10 > currentMaxStringLength7) {
                     currentMaxStringLength7 = v10;
                  }
                  break;
               case 2:
               case 13:
               case 14:
               default:
                  throw new IllegalArgumentException();
               case 3:
               case 4:
               case 9:
               case 10:
               case 11:
               case 12:
                  v10 = 5;
                  break;
               case 5:
               case 6:
                  v10 = 9;
                  currentCpInfoIndex++;
                  break;
               case 7:
               case 8:
               case 16:
               case 19:
               case 20:
                  v10 = 3;
                  break;
               case 15:
                  v10 = 4;
                  break;
               case 17:
                  v10 = 5;
                  hasBootstrapMethods = true;
                  hasConstantDynamic = true;
                  break;
               case 18:
                  v10 = 5;
                  hasBootstrapMethods = true;
            }

            currentCpInfoOffset += v10;
         }

         this.maxStringLength = currentMaxStringLength7;
         this.header = currentCpInfoOffset;
         this.invokeDynamicCache = hasConstantDynamic ? new InvokeDynamicEntry[constantPoolCount] : null;
         this.bootstrapMethodOffsets = hasBootstrapMethods ? this.readBootstrapMethods(currentMaxStringLength7) : null;
      }
   }

   /* synthetic */

   public ClassReader(InputStream param1) throws IOException {
        this(ClassReader.readAllBytes(param1, false));
    }

   private static byte[] readAllBytes(InputStream param0, boolean param1) throws IOException {
      if (param0 == null) {
         throw new IOException("Class not found");
      } else {
         int v2 = computeBufferSize(param0);

         byte[] v4;
         try {
            var v3 = new ByteArrayOutputStream();

            label118: {
               byte[] v7;
               try {
                  v4 = new byte[v2];

                  int v5;
                  int v6;
                  for (v5 = 0; (v6 = param0.read(v4, 0, v2)) != -1; v5++) {
                     v3.write(v4, 0, v6);
                  }

                  v3.flush();
                  if (v5 == 1) {
                     break label118;
                  }

                  v7 = v3.toByteArray();
               } catch (Throwable var13) {
                  try {
                     v3.close();
                  } catch (Throwable var12) {
                  }

                  throw var13;
               }

               v3.close();
               return v7;
            }

            v3.close();
         } finally {
            if (param1) {
               param0.close();
            }
         }

         return v4;
      }
   }

    private static int computeBufferSize(InputStream param0) throws IOException {
        int v1 = param0.available();
        if (v1 < 256) {
            return 4096;
        }
        return Math.min(v1, 0x100000);
    }

    public void accept(ClassVisitor param1, int param2) {
        this.accept(param1, new Attribute[0], param2);
    }

   public void accept(ClassVisitor param1, Attribute[] param2, int param3) {
      var v4 = new MethodVisitorState();
      v4.attributes = param2;
      v4.maxStack = param3;
      v4.buffer = new char[this.maxStringLength];
      var v5 = v4.buffer;
      int v6 = this.header;
      int v7 = this.readUnsignedShort(v6);
      var v8 = this.readClass(v6 + 2, v5);
      var v9 = this.readClass(v6 + 4, v5);
      var v10 = new String[this.readUnsignedShort(v6 + 6)];
      v6 += 8;

      for (int v11 = 0; v11 < v10.length; v11++) {
         v10[v11] = this.readClass(v6, v5);
         v6 += 2;
      }

      int var36 = 0;
      int v12 = 0;
      String v13 = null;
      String v14 = null;
      String v15 = null;
      int v16 = 0;
      int v17 = 0;
      int v18 = 0;
      int v19 = 0;
      int v20 = 0;
      int v21 = 0;
      String v22 = null;
      String v23 = null;
      int v24 = 0;
      int v25 = 0;
      int v26 = 0;
      Attribute v27 = null;
      int v28 = this.getFirstAttributeOffset();

      for (int v29 = this.readUnsignedShort(v28 - 2); v29 > 0; v29 += -1) {
         var v30 = this.readUTF8(v28, v5);
         var v31 = this.readInt(v28 + 2);
         v28 += 6;
         if ("SourceFile".equals(v30)) {
            v14 = this.readUTF8(v28, v5);
         } else if ("InnerClasses".equals(v30)) {
            var36 = v28;
         } else if ("EnclosingMethod".equals(v30)) {
            v12 = v28;
         } else if ("NestHost".equals(v30)) {
            v23 = this.readClass(v28, v5);
         } else if ("NestMembers".equals(v30)) {
            v24 = v28;
         } else if ("PermittedSubclasses".equals(v30)) {
            v25 = v28;
         } else if ("Signature".equals(v30)) {
            v13 = this.readUTF8(v28, v5);
         } else if ("RuntimeVisibleAnnotations".equals(v30)) {
            v16 = v28;
         } else if ("RuntimeVisibleTypeAnnotations".equals(v30)) {
            v18 = v28;
         } else if ("Deprecated".equals(v30)) {
            v7 |= 131072;
         } else if ("Synthetic".equals(v30)) {
            v7 |= 4096;
         } else if ("SourceDebugExtension".equals(v30)) {
            if (v31 > this.classFileBuffer.length - v28) {
               throw new IllegalArgumentException();
            }

            v15 = this.decodeModifiedUtf8(v28, v31, new char[v31]);
         } else if ("RuntimeInvisibleAnnotations".equals(v30)) {
            v17 = v28;
         } else if ("RuntimeInvisibleTypeAnnotations".equals(v30)) {
            v19 = v28;
         } else if ("Record".equals(v30)) {
            v26 = v28;
            v7 |= 65536;
         } else if ("Module".equals(v30)) {
            v20 = v28;
         } else if ("ModuleMainClass".equals(v30)) {
            v22 = this.readClass(v28, v5);
         } else if ("ModulePackages".equals(v30)) {
            v21 = v28;
         } else if (!"BootstrapMethods".equals(v30)) {
            Attribute v32 = this.readAttribute(param2, v30, v28, v31, v5, -1, null);
            v32.nextAttribute = v27;
            v27 = v32;
         }

         v28 += v31;
      }

      param1.visit(this.readInt(this.constantPoolOffsets[1] - 7), v7, v8, v13, v9, v10);
      if ((param3 & 2) == 0 && (v14 != null || v15 != null)) {
         param1.visitSource(v14, v15);
      }

      if (v20 != 0) {
         this.readModule(param1, v4, v20, v21, v22);
      }

      if (v23 != null) {
         param1.visitInnerClass(v23);
      }

      if (v12 != 0) {
         String var39 = this.readClass(v12, v5);
         var var50 = this.readUnsignedShort(v12 + 2);
         var var65 = var50 == 0 ? null : this.readUTF8(this.constantPoolOffsets[var50], v5);
         var var70 = var50 == 0 ? null : this.readUTF8(this.constantPoolOffsets[var50] + 2, v5);
         param1.visitAnnotationDefault(var39, var65, var70);
      }

      if (v16 != 0) {
         int var40 = this.readUnsignedShort(v16);
         var var51 = v16 + 2;

         while (true) {
            int var10000 = var40;
            var40 += -1;
            if (var10000 <= 0) {
               break;
            }

            var var66 = this.readUTF8(var51, v5);
            var51 += 2;
            var51 = this.readElementValues(param1.visitAnnotation(var66, true), var51, true, v5);
         }
      }

      if (v17 != 0) {
         int var41 = this.readUnsignedShort(v17);
         var var53 = v17 + 2;

         while (true) {
            int var71 = var41;
            var41 += -1;
            if (var71 <= 0) {
               break;
            }

            var var67 = this.readUTF8(var53, v5);
            var53 += 2;
            var53 = this.readElementValues(param1.visitAnnotation(var67, false), var53, true, v5);
         }
      }

      if (v18 != 0) {
         int var42 = this.readUnsignedShort(v18);
         var var55 = v18 + 2;

         while (true) {
            int var72 = var42;
            var42 += -1;
            if (var72 <= 0) {
               break;
            }

            var55 = this.readTypeAnnotation(v4, var55);
            var var68 = this.readUTF8(var55, v5);
            var55 += 2;
            var55 = this.readElementValues(param1.visitTypeAnnotation(v4.access, v4.typePath, var68, true), var55, true, v5);
         }
      }

      if (v19 != 0) {
         int var43 = this.readUnsignedShort(v19);
         var var58 = v19 + 2;

         while (true) {
            int var73 = var43;
            var43 += -1;
            if (var73 <= 0) {
               break;
            }

            var58 = this.readTypeAnnotation(v4, var58);
            var var69 = this.readUTF8(var58, v5);
            var58 += 2;
            var58 = this.readElementValues(param1.visitTypeAnnotation(v4.access, v4.typePath, var69, false), var58, true, v5);
         }
      }

      while (v27 != null) {
         Attribute var44 = v27.nextAttribute;
         v27.nextAttribute = null;
         param1.visitAttribute(v27);
         v27 = var44;
      }

      if (v24 != 0) {
         int var45 = this.readUnsignedShort(v24);
         var var61 = v24 + 2;

         while (true) {
            int var74 = var45;
            var45 += -1;
            if (var74 <= 0) {
               break;
            }

            param1.visitOuterClass(this.readClass(var61, v5));
            var61 += 2;
         }
      }

      if (v25 != 0) {
         int var46 = this.readUnsignedShort(v25);
         var var62 = v25 + 2;

         while (true) {
            int var75 = var46;
            var46 += -1;
            if (var75 <= 0) {
               break;
            }

            param1.visitEnd(this.readClass(var62, v5));
            var62 += 2;
         }
      }

      if (var36 != 0) {
         int var47 = this.readUnsignedShort(var36);
         var var63 = var36 + 2;

         while (true) {
            int var76 = var47;
            var47 += -1;
            if (var76 <= 0) {
               break;
            }

            param1.visitParameter(this.readClass(var63, v5), this.readClass(var63 + 2, v5), this.readUTF8(var63 + 4, v5), this.readUnsignedShort(var63 + 6));
            var63 += 8;
         }
      }

      if (v26 != 0) {
         int var48 = this.readUnsignedShort(v26);
         v26 += 2;

         while (true) {
            int var77 = var48;
            var48 += -1;
            if (var77 <= 0) {
               break;
            }

            v26 = this.readRecordComponent(param1, v4, v26);
         }
      }

      int var49 = this.readUnsignedShort(v6);
      v6 += 2;

      while (true) {
         int var78 = var49;
         var49 += -1;
         if (var78 <= 0) {
            var var64 = this.readUnsignedShort(v6);
            v6 += 2;

            while (true) {
               var78 = var64;
               var64 += -1;
               if (var78 <= 0) {
                  param1.visitEnd();
                  return;
               }

               v6 = this.readMethod(param1, v4, v6);
            }
         }

         v6 = this.readField(param1, v4, v6);
      }
   }

   private final void readModule(ClassVisitor param1, MethodVisitorState param2, int param3, int param4, String param5) {
      var v6 = param2.buffer;
      var v8 = this.readModuleName(param3, v6);
      int v9 = this.readUnsignedShort(param3 + 2);
      var v10 = this.readUTF8(param3 + 4, v6);
      int v7 = param3 + 6;
      var v11 = param1.visitModule(v8, v9, v10);
      if (v11 != null) {
         if (param5 != null) {
            v11.visitMainClass(param5);
         }

         if (param4 != 0) {
            int v12 = this.readUnsignedShort(param4);
            int v13 = param4 + 2;

            while (true) {
               int var10000 = v12;
               v12 += -1;
               if (var10000 <= 0) {
                  break;
               }

               v11.visitPackage(this.readPackageName(v13, v6));
               v13 += 2;
            }
         }

         int var26 = this.readUnsignedShort(v7);
         v7 += 2;

         while (true) {
            int var41 = var26;
            var26 += -1;
            if (var41 <= 0) {
               int var28 = this.readUnsignedShort(v7);
               v7 += 2;

               while (true) {
                  var41 = var28;
                  var28 += -1;
                  if (var41 <= 0) {
                     int var30 = this.readUnsignedShort(v7);
                     v7 += 2;

                     while (true) {
                        var41 = var30;
                        var30 += -1;
                        if (var41 <= 0) {
                           var var33 = this.readUnsignedShort(v7);
                           v7 += 2;

                           while (true) {
                              var41 = var33;
                              var33 += -1;
                              if (var41 <= 0) {
                                 int var35 = this.readUnsignedShort(v7);
                                 v7 += 2;

                                 while (true) {
                                    var41 = var35;
                                    var35 += -1;
                                    if (var41 <= 0) {
                                       v11.visitEnd();
                                       return;
                                    }

                                    String var37 = this.readClass(v7, v6);
                                    var var39 = this.readUnsignedShort(v7 + 2);
                                    v7 += 4;
                                    String[] var40 = new String[var39];

                                    for (int v20 = 0; v20 < var39; v20++) {
                                       var40[v20] = this.readClass(v7, v6);
                                       v7 += 2;
                                    }

                                    v11.visitProvide(var37, var40);
                                 }
                              }

                              v11.visitUse(this.readClass(v7, v6));
                              v7 += 2;
                           }
                        }

                        var var32 = this.readPackageName(v7, v6);
                        int var34 = this.readUnsignedShort(v7 + 2);
                        int var36 = this.readUnsignedShort(v7 + 4);
                        v7 += 6;
                        String[] var38 = null;
                        if (var36 != 0) {
                           var38 = new String[var36];

                           for (int v19 = 0; v19 < var36; v19++) {
                              var38[v19] = this.readModuleName(v7, v6);
                              v7 += 2;
                           }
                        }

                        v11.visitOpen(var32, var34, var38);
                     }
                  }

                  String var29 = this.readPackageName(v7, v6);
                  var var31 = this.readUnsignedShort(v7 + 2);
                  int v16 = this.readUnsignedShort(v7 + 4);
                  v7 += 6;
                  String[] v17 = null;
                  if (v16 != 0) {
                     v17 = new String[v16];

                     for (int v18 = 0; v18 < v16; v18++) {
                        v17[v18] = this.readModuleName(v7, v6);
                        v7 += 2;
                     }
                  }

                  v11.visitExport(var29, var31, v17);
               }
            }

            String var27 = this.readModuleName(v7, v6);
            int v14 = this.readUnsignedShort(v7 + 2);
            var v15 = this.readUTF8(v7 + 4, v6);
            v7 += 6;
            v11.visitRequire(var27, v14, v15);
         }
      }
   }

   private final int readRecordComponent(ClassVisitor param1, MethodVisitorState param2, int param3) {
      var v4 = param2.buffer;
      var v6 = this.readUTF8(param3, v4);
      var v7 = this.readUTF8(param3 + 2, v4);
      int v5 = param3 + 4;
      String v8 = null;
      int v9 = 0;
      int v10 = 0;
      int v11 = 0;
      int v12 = 0;
      Attribute v13 = null;
      int v14 = this.readUnsignedShort(v5);
      v5 += 2;

      while (true) {
         int var10000 = v14;
         v14 += -1;
         if (var10000 <= 0) {
            var var21 = param1.visitRecordComponent(v6, v7, v8);
            if (var21 == null) {
               return v5;
            } else {
               if (v9 != 0) {
                  int var22 = this.readUnsignedShort(v9);
                  int var27 = v9 + 2;

                  while (true) {
                     var10000 = var22;
                     var22 += -1;
                     if (var10000 <= 0) {
                        break;
                     }

                     var v18 = this.readUTF8(var27, v4);
                     var27 += 2;
                     var27 = this.readElementValues(var21.visitAnnotation(v18, true), var27, true, v4);
                  }
               }

               if (v10 != 0) {
                  int var23 = this.readUnsignedShort(v10);
                  int var29 = v10 + 2;

                  while (true) {
                     var10000 = var23;
                     var23 += -1;
                     if (var10000 <= 0) {
                        break;
                     }

                     var var37 = this.readUTF8(var29, v4);
                     var29 += 2;
                     var29 = this.readElementValues(var21.visitAnnotation(var37, false), var29, true, v4);
                  }
               }

               if (v11 != 0) {
                  int var24 = this.readUnsignedShort(v11);
                  int var31 = v11 + 2;

                  while (true) {
                     var10000 = var24;
                     var24 += -1;
                     if (var10000 <= 0) {
                        break;
                     }

                     var31 = this.readTypeAnnotation(param2, var31);
                     var var38 = this.readUTF8(var31, v4);
                     var31 += 2;
                     var31 = this.readElementValues(var21.visitTypeAnnotation(param2.access, param2.typePath, var38, true), var31, true, v4);
                  }
               }

               if (v12 != 0) {
                  int var25 = this.readUnsignedShort(v12);
                  int var34 = v12 + 2;

                  while (true) {
                     var10000 = var25;
                     var25 += -1;
                     if (var10000 <= 0) {
                        break;
                     }

                     var34 = this.readTypeAnnotation(param2, var34);
                     var var39 = this.readUTF8(var34, v4);
                     var34 += 2;
                     var34 = this.readElementValues(var21.visitTypeAnnotation(param2.access, param2.typePath, var39, false), var34, true, v4);
                  }
               }

               while (v13 != null) {
                  Attribute var26 = v13.nextAttribute;
                  v13.nextAttribute = null;
                  var21.visitAttribute(v13);
                  v13 = var26;
               }

               var21.visitEnd();
               return v5;
            }
         }

         var v15 = this.readUTF8(v5, v4);
         int v16 = this.readInt(v5 + 2);
         v5 += 6;
         if ("Signature".equals(v15)) {
            v8 = this.readUTF8(v5, v4);
         } else if ("RuntimeVisibleAnnotations".equals(v15)) {
            v9 = v5;
         } else if ("RuntimeVisibleTypeAnnotations".equals(v15)) {
            v11 = v5;
         } else if ("RuntimeInvisibleAnnotations".equals(v15)) {
            v10 = v5;
         } else if ("RuntimeInvisibleTypeAnnotations".equals(v15)) {
            v12 = v5;
         } else {
            Attribute v17 = this.readAttribute(param2.attributes, v15, v5, v16, v4, -1, null);
            v17.nextAttribute = v13;
            v13 = v17;
         }

         v5 += v16;
      }
   }

   private final int readField(ClassVisitor param1, MethodVisitorState param2, int param3) {
      var v4 = param2.buffer;
      int v6 = this.readUnsignedShort(param3);
      var v7 = this.readUTF8(param3 + 2, v4);
      var v8 = this.readUTF8(param3 + 4, v4);
      int v5 = param3 + 6;
      Object v9 = null;
      String v10 = null;
      int v11 = 0;
      int v12 = 0;
      int v13 = 0;
      int v14 = 0;
      Attribute v15 = null;
      int v16 = this.readUnsignedShort(v5);
      v5 += 2;

      while (true) {
         int var10000 = v16;
         v16 += -1;
         if (var10000 <= 0) {
            var var23 = param1.visitField(v6, v7, v8, v10, v9);
            if (var23 == null) {
               return v5;
            } else {
               if (v11 != 0) {
                  var var24 = this.readUnsignedShort(v11);
                  var var30 = v11 + 2;

                  while (true) {
                     var10000 = var24;
                     var24 += -1;
                     if (var10000 <= 0) {
                        break;
                     }

                     var v20 = this.readUTF8(var30, v4);
                     var30 += 2;
                     var30 = this.readElementValues(var23.visitAnnotation(v20, true), var30, true, v4);
                  }
               }

               if (v12 != 0) {
                  var var25 = this.readUnsignedShort(v12);
                  var var32 = v12 + 2;

                  while (true) {
                     var10000 = var25;
                     var25 += -1;
                     if (var10000 <= 0) {
                        break;
                     }

                     var var40 = this.readUTF8(var32, v4);
                     var32 += 2;
                     var32 = this.readElementValues(var23.visitAnnotation(var40, false), var32, true, v4);
                  }
               }

               if (v13 != 0) {
                  var var26 = this.readUnsignedShort(v13);
                  var var34 = v13 + 2;

                  while (true) {
                     var10000 = var26;
                     var26 += -1;
                     if (var10000 <= 0) {
                        break;
                     }

                     var34 = this.readTypeAnnotation(param2, var34);
                     var var41 = this.readUTF8(var34, v4);
                     var34 += 2;
                     var34 = this.readElementValues(var23.visitTypeAnnotation(param2.access, param2.typePath, var41, true), var34, true, v4);
                  }
               }

               if (v14 != 0) {
                  var var27 = this.readUnsignedShort(v14);
                  var var37 = v14 + 2;

                  while (true) {
                     var10000 = var27;
                     var27 += -1;
                     if (var10000 <= 0) {
                        break;
                     }

                     var37 = this.readTypeAnnotation(param2, var37);
                     var var42 = this.readUTF8(var37, v4);
                     var37 += 2;
                     var37 = this.readElementValues(var23.visitTypeAnnotation(param2.access, param2.typePath, var42, false), var37, true, v4);
                  }
               }

               while (v15 != null) {
                  Attribute var28 = v15.nextAttribute;
                  v15.nextAttribute = null;
                  var23.visitAttribute(v15);
                  v15 = var28;
               }

               var23.visitEnd();
               return v5;
            }
         }

         var v17 = this.readUTF8(v5, v4);
         var v18 = this.readInt(v5 + 2);
         v5 += 6;
         if ("ConstantValue".equals(v17)) {
            var v19 = this.readUnsignedShort(v5);
            v9 = v19 == 0 ? null : this.readConst(v19, v4);
         } else if ("Signature".equals(v17)) {
            v10 = this.readUTF8(v5, v4);
         } else if ("Deprecated".equals(v17)) {
            v6 |= 131072;
         } else if ("Synthetic".equals(v17)) {
            v6 |= 4096;
         } else if ("RuntimeVisibleAnnotations".equals(v17)) {
            v11 = v5;
         } else if ("RuntimeVisibleTypeAnnotations".equals(v17)) {
            v13 = v5;
         } else if ("RuntimeInvisibleAnnotations".equals(v17)) {
            v12 = v5;
         } else if ("RuntimeInvisibleTypeAnnotations".equals(v17)) {
            v14 = v5;
         } else {
            Attribute var29 = this.readAttribute(param2.attributes, v17, v5, v18, v4, -1, null);
            var29.nextAttribute = v15;
            v15 = var29;
         }

         v5 += v18;
      }
   }

   private final int readMethod(ClassVisitor param1, MethodVisitorState param2, int param3) {
      var v4 = param2.buffer;
      param2.maxLocals = this.readUnsignedShort(param3);
      param2.name = this.readUTF8(param3 + 2, v4);
      param2.descriptor = this.readUTF8(param3 + 4, v4);
      int v5 = param3 + 6;
      int v6 = 0;
      int v7 = 0;
      String[] v8 = null;
      boolean v9 = false;
      int v10 = 0;
      int v11 = 0;
      int v12 = 0;
      int v13 = 0;
      int v14 = 0;
      int v15 = 0;
      int v16 = 0;
      int v17 = 0;
      int v18 = 0;
      Attribute v19 = null;
      int v20 = this.readUnsignedShort(v5);
      v5 += 2;

      while (true) {
         int var10000 = v20;
         v20 += -1;
         if (var10000 <= 0) {
            var var27 = param1.visitMethod(param2.maxLocals, param2.name, param2.descriptor, v10 == 0 ? null : this.readUtf(v10, v4), v8);
            if (var27 == null) {
               return v5;
            }

            if (var27 instanceof MethodWriter) {
               MethodWriter var28 = (MethodWriter)var27;
               if (var28.canCopyMethodInfo(this, v9, (param2.maxLocals & 131072) != 0, this.readUnsignedShort(param3 + 4), v10, v7)) {
                  var28.setCopiedCodeRange(param3, v5 - param3);
                  return v5;
               }
            }

            if (v18 != 0 && (param2.maxStack & 2) == 0) {
               int var29 = this.readByte(v18);
               var var37 = v18 + 1;

               while (true) {
                  var10000 = var29;
                  var29 += -1;
                  if (var10000 <= 0) {
                     break;
                  }

                  var27.visitParameter(this.readUTF8(var37, v4), this.readUnsignedShort(var37 + 2));
                  var37 += 4;
               }
            }

            if (v17 != 0) {
               AnnotationVisitor var30 = var27.visitAnnotationDefault();
               this.readElementValue(var30, v17, null, v4);
               if (var30 != null) {
                  var30.visitEnd();
               }
            }

            if (v11 != 0) {
               int var31 = this.readUnsignedShort(v11);
               var var38 = v11 + 2;

               while (true) {
                  var10000 = var31;
                  var31 += -1;
                  if (var10000 <= 0) {
                     break;
                  }

                  var var48 = this.readUTF8(var38, v4);
                  var38 += 2;
                  var38 = this.readElementValues(var27.visitAnnotation(var48, true), var38, true, v4);
               }
            }

            if (v12 != 0) {
               int var32 = this.readUnsignedShort(v12);
               var var40 = v12 + 2;

               while (true) {
                  var10000 = var32;
                  var32 += -1;
                  if (var10000 <= 0) {
                     break;
                  }

                  var var49 = this.readUTF8(var40, v4);
                  var40 += 2;
                  var40 = this.readElementValues(var27.visitAnnotation(var49, false), var40, true, v4);
               }
            }

            if (v15 != 0) {
               int var33 = this.readUnsignedShort(v15);
               var var42 = v15 + 2;

               while (true) {
                  var10000 = var33;
                  var33 += -1;
                  if (var10000 <= 0) {
                     break;
                  }

                  var42 = this.readTypeAnnotation(param2, var42);
                  var var50 = this.readUTF8(var42, v4);
                  var42 += 2;
                  var42 = this.readElementValues(var27.visitTypeAnnotation(param2.access, param2.typePath, var50, true), var42, true, v4);
               }
            }

            if (v16 != 0) {
               int var34 = this.readUnsignedShort(v16);
               var var45 = v16 + 2;

               while (true) {
                  var10000 = var34;
                  var34 += -1;
                  if (var10000 <= 0) {
                     break;
                  }

                  var45 = this.readTypeAnnotation(param2, var45);
                  var var51 = this.readUTF8(var45, v4);
                  var45 += 2;
                  var45 = this.readElementValues(var27.visitTypeAnnotation(param2.access, param2.typePath, var51, false), var45, true, v4);
               }
            }

            if (v13 != 0) {
               this.readParameterAnnotations(var27, param2, v13, true);
            }

            if (v14 != 0) {
               this.readParameterAnnotations(var27, param2, v14, false);
            }

            while (v19 != null) {
               Attribute var35 = v19.nextAttribute;
               v19.nextAttribute = null;
               var27.visitAttribute(v19);
               v19 = var35;
            }

            if (v6 != 0) {
               var27.endMethod();
               this.readCode(var27, param2, v6);
            }

            var27.visitMaxs();
            return v5;
         }

         var v21 = this.readUTF8(v5, v4);
         int v22 = this.readInt(v5 + 2);
         v5 += 6;
         if ("Code".equals(v21)) {
            if ((param2.maxStack & 1) == 0) {
               v6 = v5;
            }
         } else if ("Exceptions".equals(v21)) {
            v7 = v5;
            v8 = new String[this.readUnsignedShort(v5)];
            var var36 = v5 + 2;

            for (int v24 = 0; v24 < v8.length; v24++) {
               v8[v24] = this.readClass(var36, v4);
               var36 += 2;
            }
         } else if ("Signature".equals(v21)) {
            v10 = this.readUnsignedShort(v5);
         } else if ("Deprecated".equals(v21)) {
            param2.maxLocals |= 131072;
         } else if ("RuntimeVisibleAnnotations".equals(v21)) {
            v11 = v5;
         } else if ("RuntimeVisibleTypeAnnotations".equals(v21)) {
            v15 = v5;
         } else if ("AnnotationDefault".equals(v21)) {
            v17 = v5;
         } else if ("Synthetic".equals(v21)) {
            v9 = true;
            param2.maxLocals |= 4096;
         } else if ("RuntimeInvisibleAnnotations".equals(v21)) {
            v12 = v5;
         } else if ("RuntimeInvisibleTypeAnnotations".equals(v21)) {
            v16 = v5;
         } else if ("RuntimeVisibleParameterAnnotations".equals(v21)) {
            v13 = v5;
         } else if ("RuntimeInvisibleParameterAnnotations".equals(v21)) {
            v14 = v5;
         } else if ("MethodParameters".equals(v21)) {
            v18 = v5;
         } else {
            Attribute v23 = this.readAttribute(param2.attributes, v21, v5, v22, v4, -1, null);
            v23.nextAttribute = v19;
            v19 = v23;
         }

         v5 += v22;
      }
   }

    /*
     * Exception decompiling
     */
    private final void readCode(MethodVisitor param1, MethodVisitorState param2, int param3) {
        byte[] v5 = this.classFileBuffer;
        char[] v6 = param2.buffer;
        int v7 = this.readUnsignedShort(param3);
        int v8 = this.readUnsignedShort(param3 + 2);
        int v9 = this.readInt(param3 + 4);
        int v4 = param3 + 8;
        if (v9 > this.classFileBuffer.length - v4) {
            throw new IllegalArgumentException();
        } else {
            int v10 = v4;
            int v11 = v4 + v9;
            Label[] v12 = param2.localVariables = new Label[v9 + 1];

            label427:
            while (v4 < v11) {
                int v13 = v4 - v10;
                int v14 = v5[v4] & 255;
                switch (v14) {
                    case 0:
                    case 1:
                    case 2:
                    case 3:
                    case 4:
                    case 5:
                    case 6:
                    case 7:
                    case 8:
                    case 9:
                    case 10:
                    case 11:
                    case 12:
                    case 13:
                    case 14:
                    case 15:
                    case 26:
                    case 27:
                    case 28:
                    case 29:
                    case 30:
                    case 31:
                    case 32:
                    case 33:
                    case 34:
                    case 35:
                    case 36:
                    case 37:
                    case 38:
                    case 39:
                    case 40:
                    case 41:
                    case 42:
                    case 43:
                    case 44:
                    case 45:
                    case 46:
                    case 47:
                    case 48:
                    case 49:
                    case 50:
                    case 51:
                    case 52:
                    case 53:
                    case 59:
                    case 60:
                    case 61:
                    case 62:
                    case 63:
                    case 64:
                    case 65:
                    case 66:
                    case 67:
                    case 68:
                    case 69:
                    case 70:
                    case 71:
                    case 72:
                    case 73:
                    case 74:
                    case 75:
                    case 76:
                    case 77:
                    case 78:
                    case 79:
                    case 80:
                    case 81:
                    case 82:
                    case 83:
                    case 84:
                    case 85:
                    case 86:
                    case 87:
                    case 88:
                    case 89:
                    case 90:
                    case 91:
                    case 92:
                    case 93:
                    case 94:
                    case 95:
                    case 96:
                    case 97:
                    case 98:
                    case 99:
                    case 100:
                    case 101:
                    case 102:
                    case 103:
                    case 104:
                    case 105:
                    case 106:
                    case 107:
                    case 108:
                    case 109:
                    case 110:
                    case 111:
                    case 112:
                    case 113:
                    case 114:
                    case 115:
                    case 116:
                    case 117:
                    case 118:
                    case 119:
                    case 120:
                    case 121:
                    case 122:
                    case 123:
                    case 124:
                    case 125:
                    case 126:
                    case 127:
                    case 128:
                    case 129:
                    case 130:
                    case 131:
                    case 133:
                    case 134:
                    case 135:
                    case 136:
                    case 137:
                    case 138:
                    case 139:
                    case 140:
                    case 141:
                    case 142:
                    case 143:
                    case 144:
                    case 145:
                    case 146:
                    case 147:
                    case 148:
                    case 149:
                    case 150:
                    case 151:
                    case 152:
                    case 172:
                    case 173:
                    case 174:
                    case 175:
                    case 176:
                    case 177:
                    case 190:
                    case 191:
                    case 194:
                    case 195:
                        v4++;
                        break;
                    case 16:
                    case 18:
                    case 21:
                    case 22:
                    case 23:
                    case 24:
                    case 25:
                    case 54:
                    case 55:
                    case 56:
                    case 57:
                    case 58:
                    case 169:
                    case 188:
                        v4 += 2;
                        break;
                    case 17:
                    case 19:
                    case 20:
                    case 132:
                    case 178:
                    case 179:
                    case 180:
                    case 181:
                    case 182:
                    case 183:
                    case 184:
                    case 187:
                    case 189:
                    case 192:
                    case 193:
                        v4 += 3;
                        break;
                    case 153:
                    case 154:
                    case 155:
                    case 156:
                    case 157:
                    case 158:
                    case 159:
                    case 160:
                    case 161:
                    case 162:
                    case 163:
                    case 164:
                    case 165:
                    case 166:
                    case 167:
                    case 168:
                    case 198:
                    case 199:
                        this.readLabelClearingFlag(v13 + this.readShort(v4 + 1), v12);
                        v4 += 3;
                        break;
                    case 170:
                        v4 += 4 - (v13 & 3);
                        this.readLabelClearingFlag(v13 + this.readInt(v4), v12);
                        int v15 = this.readInt(v4 + 8) - this.readInt(v4 + 4) + 1;
                        v4 += 12;

                        while (true) {
                            int var129 = v15;
                            v15 += -1;
                            if (var129 <= 0) {
                                continue label427;
                            }

                            this.readLabelClearingFlag(v13 + this.readInt(v4), v12);
                            v4 += 4;
                        }
                    case 171:
                        v4 += 4 - (v13 & 3);
                        this.readLabelClearingFlag(v13 + this.readInt(v4), v12);
                        int v16 = this.readInt(v4 + 4);
                        v4 += 8;

                        while (true) {
                            int var10000 = v16;
                            v16 += -1;
                            if (var10000 <= 0) {
                                continue label427;
                            }

                            this.readLabelClearingFlag(v13 + this.readInt(v4 + 4), v12);
                            v4 += 8;
                        }
                    case 185:
                    case 186:
                        v4 += 5;
                        break;
                    case 196:
                        switch (v5[v4 + 1] & 0xFF) {
                            case 21:
                            case 22:
                            case 23:
                            case 24:
                            case 25:
                            case 54:
                            case 55:
                            case 56:
                            case 57:
                            case 58:
                            case 169:
                                v4 += 4;
                                continue;
                            case 132:
                                v4 += 6;
                                continue;
                            default:
                                throw new IllegalArgumentException();
                        }
                    case 197:
                        v4 += 4;
                        break;
                    case 200:
                    case 201:
                    case 220:
                        this.readLabelClearingFlag(v13 + this.readInt(v4 + 1), v12);
                        v4 += 5;
                        break;
                    case 202:
                    case 203:
                    case 204:
                    case 205:
                    case 206:
                    case 207:
                    case 208:
                    case 209:
                    case 210:
                    case 211:
                    case 212:
                    case 213:
                    case 214:
                    case 215:
                    case 216:
                    case 217:
                    case 218:
                    case 219:
                        this.readLabelClearingFlag(v13 + this.readUnsignedShort(v4 + 1), v12);
                        v4 += 3;
                        break;
                    default:
                        throw new IllegalArgumentException();
                }
            }

            int var55 = this.readUnsignedShort(v4);
            v4 += 2;

            while (true) {
                int var130 = var55;
                var55 += -1;
                if (var130 <= 0) {
                    int var57 = 0;
                    int var59 = 0;
                    boolean var61 = true;
                    int var62 = 0;
                    int v18 = 0;
                    int[] v19 = null;
                    int[] v20 = null;
                    Attribute v21 = null;
                    int v22 = this.readUnsignedShort(v4);
                    v4 += 2;

                    while (true) {
                        var130 = v22;
                        v22 += -1;
                        if (var130 <= 0) {
                            boolean var63 = (param2.maxStack & 8) != 0;
                            if (var57 != 0) {
                                param2.classVersion = -1;
                                param2.constantPoolCount = 0;
                                param2.codeStart = 0;
                                param2.codeLength = 0;
                                param2.constantPool = new Object[v8];
                                param2.constantPoolStrings = 0;
                                param2.bootstrapMethods = new Object[v7];
                                if (var63) {
                                    this.computeInitialLocals(param2);
                                }

                                for (int var64 = var57; var64 < var59 - 2; var64++) {
                                    if (v5[var64] == 8) {
                                        int var68 = this.readUnsignedShort(var64 + 1);
                                        if (var68 >= 0 && var68 < v9 && (v5[v10 + var68] & 255) == 187) {
                                            this.readLabelClearingFlag(var68, v12);
                                        }
                                    }
                                }
                            }

                            if (var63 && (param2.maxStack & 256) != 0) {
                                param1.visitFrame(-1, v8, null, 0, null);
                            }

                            int var65 = 0;
                            int var69 = this.getTypeAnnotationPathOffset(v19, 0);
                            int var71 = 0;
                            int var73 = this.getTypeAnnotationPathOffset(v20, 0);
                            boolean var75 = false;
                            int v29 = (param2.maxStack & 256) == 0 ? 33 : 0;
                            v4 = v10;

                            while (v4 < v11) {
                                int v30 = v4 - v10;
                                this.removedMethodStub(v30);
                                Label v31 = v12[v30];
                                if (v31 != null) {
                                    v31.accept(param1, (param2.maxStack & 2) == 0);
                                }

                                while (var57 != 0 && (param2.classVersion == v30 || param2.classVersion == -1)) {
                                    if (param2.classVersion != -1) {
                                        if (var61 && !var63) {
                                            param1.visitFrame(
                                                param2.constantPoolCount, param2.codeLength, param2.constantPool, param2.constantPoolStrings, param2.bootstrapMethods
                                            );
                                        } else {
                                            param1.visitFrame(-1, param2.codeStart, param2.constantPool, param2.constantPoolStrings, param2.bootstrapMethods);
                                        }

                                        var75 = false;
                                    }

                                    if (var57 < var59) {
                                        var57 = this.readStackMapFrame(var57, var61, var63, param2);
                                    } else {
                                        var57 = 0;
                                    }
                                }

                                if (var75) {
                                    if ((param2.maxStack & 8) != 0) {
                                        param1.visitFrame(256, 0, null, 0, null);
                                    }

                                    var75 = false;
                                }

                                int v32 = v5[v4] & 255;
                                switch (v32) {
                                    case 0:
                                    case 1:
                                    case 2:
                                    case 3:
                                    case 4:
                                    case 5:
                                    case 6:
                                    case 7:
                                    case 8:
                                    case 9:
                                    case 10:
                                    case 11:
                                    case 12:
                                    case 13:
                                    case 14:
                                    case 15:
                                    case 46:
                                    case 47:
                                    case 48:
                                    case 49:
                                    case 50:
                                    case 51:
                                    case 52:
                                    case 53:
                                    case 79:
                                    case 80:
                                    case 81:
                                    case 82:
                                    case 83:
                                    case 84:
                                    case 85:
                                    case 86:
                                    case 87:
                                    case 88:
                                    case 89:
                                    case 90:
                                    case 91:
                                    case 92:
                                    case 93:
                                    case 94:
                                    case 95:
                                    case 96:
                                    case 97:
                                    case 98:
                                    case 99:
                                    case 100:
                                    case 101:
                                    case 102:
                                    case 103:
                                    case 104:
                                    case 105:
                                    case 106:
                                    case 107:
                                    case 108:
                                    case 109:
                                    case 110:
                                    case 111:
                                    case 112:
                                    case 113:
                                    case 114:
                                    case 115:
                                    case 116:
                                    case 117:
                                    case 118:
                                    case 119:
                                    case 120:
                                    case 121:
                                    case 122:
                                    case 123:
                                    case 124:
                                    case 125:
                                    case 126:
                                    case 127:
                                    case 128:
                                    case 129:
                                    case 130:
                                    case 131:
                                    case 133:
                                    case 134:
                                    case 135:
                                    case 136:
                                    case 137:
                                    case 138:
                                    case 139:
                                    case 140:
                                    case 141:
                                    case 142:
                                    case 143:
                                    case 144:
                                    case 145:
                                    case 146:
                                    case 147:
                                    case 148:
                                    case 149:
                                    case 150:
                                    case 151:
                                    case 152:
                                    case 172:
                                    case 173:
                                    case 174:
                                    case 175:
                                    case 176:
                                    case 177:
                                    case 190:
                                    case 191:
                                    case 194:
                                    case 195:
                                        param1.visitInsn(v32);
                                        v4++;
                                        break;
                                    case 16:
                                    case 188:
                                        param1.visitVariable(v32, v5[v4 + 1]);
                                        v4 += 2;
                                        break;
                                    case 17:
                                        param1.visitVariable(v32, this.readShort(v4 + 1));
                                        v4 += 3;
                                        break;
                                    case 18:
                                        param1.visitLdcInsn(this.readConst(v5[v4 + 1] & 255, v6));
                                        v4 += 2;
                                        break;
                                    case 19:
                                    case 20:
                                        param1.visitLdcInsn(this.readConst(this.readUnsignedShort(v4 + 1), v6));
                                        v4 += 3;
                                        break;
                                    case 21:
                                    case 22:
                                    case 23:
                                    case 24:
                                    case 25:
                                    case 54:
                                    case 55:
                                    case 56:
                                    case 57:
                                    case 58:
                                    case 169:
                                        param1.visitVarInsn(v32, v5[v4 + 1] & 255);
                                        v4 += 2;
                                        break;
                                    case 26:
                                    case 27:
                                    case 28:
                                    case 29:
                                    case 30:
                                    case 31:
                                    case 32:
                                    case 33:
                                    case 34:
                                    case 35:
                                    case 36:
                                    case 37:
                                    case 38:
                                    case 39:
                                    case 40:
                                    case 41:
                                    case 42:
                                    case 43:
                                    case 44:
                                    case 45:
                                        v32 += -26;
                                        param1.visitVarInsn(21 + (v32 >> 2), v32 & 3);
                                        v4++;
                                        break;
                                    case 59:
                                    case 60:
                                    case 61:
                                    case 62:
                                    case 63:
                                    case 64:
                                    case 65:
                                    case 66:
                                    case 67:
                                    case 68:
                                    case 69:
                                    case 70:
                                    case 71:
                                    case 72:
                                    case 73:
                                    case 74:
                                    case 75:
                                    case 76:
                                    case 77:
                                    case 78:
                                        v32 += -59;
                                        param1.visitVarInsn(54 + (v32 >> 2), v32 & 3);
                                        v4++;
                                        break;
                                    case 132:
                                        param1.visitIincInsn(v5[v4 + 1] & 255, v5[v4 + 2]);
                                        v4 += 3;
                                        break;
                                    case 153:
                                    case 154:
                                    case 155:
                                    case 156:
                                    case 157:
                                    case 158:
                                    case 159:
                                    case 160:
                                    case 161:
                                    case 162:
                                    case 163:
                                    case 164:
                                    case 165:
                                    case 166:
                                    case 167:
                                    case 168:
                                    case 198:
                                    case 199:
                                        param1.visitJumpInsn(v32, v12[v30 + this.readShort(v4 + 1)]);
                                        v4 += 3;
                                        break;
                                    case 170:
                                        v4 += 4 - (v30 & 3);
                                        Label var95 = v12[v30 + this.readInt(v4)];
                                        int var106 = this.readInt(v4 + 4);
                                        int var114 = this.readInt(v4 + 8);
                                        v4 += 12;
                                        Label[] var120 = new Label[var114 - var106 + 1];

                                        for (int var125 = 0; var125 < var120.length; var125++) {
                                            var120[var125] = v12[v30 + this.readInt(v4)];
                                            v4 += 4;
                                        }

                                        param1.visitTableSwitchInsn(var106, var114, var95, var120);
                                        break;
                                    case 171:
                                        v4 += 4 - (v30 & 3);
                                        Label var94 = v12[v30 + this.readInt(v4)];
                                        int var105 = this.readInt(v4 + 4);
                                        v4 += 8;
                                        int[] var113 = new int[var105];
                                        Label[] var119 = new Label[var105];

                                        for (int var124 = 0; var124 < var105; var124++) {
                                            var113[var124] = this.readInt(v4);
                                            var119[var124] = v12[v30 + this.readInt(v4 + 4)];
                                            v4 += 8;
                                        }

                                        param1.visitLookupSwitchInsn(var94, var113, var119);
                                        break;
                                    case 178:
                                    case 179:
                                    case 180:
                                    case 181:
                                    case 182:
                                    case 183:
                                    case 184:
                                    case 185:
                                        int var93 = this.constantPoolOffsets[this.readUnsignedShort(v4 + 1)];
                                        int var104 = this.constantPoolOffsets[this.readUnsignedShort(var93 + 2)];
                                        String var112 = this.readClass(var93, v6);
                                        String var118 = this.readUTF8(var104, v6);
                                        String var123 = this.readUTF8(var104 + 2, v6);
                                        if (v32 < 182) {
                                            param1.invokeInterface(v32, var112, var118, var123);
                                        } else {
                                            boolean var127 = v5[var93 - 1] == 11;
                                            param1.visitMethodInsn(v32, var112, var118, var123, var127);
                                        }

                                        if (v32 == 185) {
                                            v4 += 5;
                                        } else {
                                            v4 += 3;
                                        }
                                        break;
                                    case 186:
                                        int var92 = this.constantPoolOffsets[this.readUnsignedShort(v4 + 1)];
                                        int var103 = this.constantPoolOffsets[this.readUnsignedShort(var92 + 2)];
                                        String v35 = this.readUTF8(var103, v6);
                                        String v36 = this.readUTF8(var103 + 2, v6);
                                        int v37 = this.bootstrapMethodOffsets[this.readUnsignedShort(var92)];
                                        Handle v38 = (Handle)this.readConst(this.readUnsignedShort(v37), v6);
                                        Object[] v39 = new Object[this.readUnsignedShort(v37 + 2)];
                                        v37 += 4;

                                        for (int v40 = 0; v40 < v39.length; v40++) {
                                            v39[v40] = this.readConst(this.readUnsignedShort(v37), v6);
                                            v37 += 2;
                                        }

                                        param1.visitInvokeDynamicInsn(v35, v36, v38, v39);
                                        v4 += 5;
                                        break;
                                    case 187:
                                    case 189:
                                    case 192:
                                    case 193:
                                        param1.visitTypeInsn(v32, this.readClass(v4 + 1, v6));
                                        v4 += 3;
                                        break;
                                    case 196:
                                        v32 = v5[v4 + 1] & 255;
                                        if (v32 == 132) {
                                            param1.visitIincInsn(this.readUnsignedShort(v4 + 2), this.readShort(v4 + 4));
                                            v4 += 6;
                                        } else {
                                            param1.visitVarInsn(v32, this.readUnsignedShort(v4 + 2));
                                            v4 += 4;
                                        }
                                        break;
                                    case 197:
                                        param1.visitMultiANewArrayInsn(this.readClass(v4 + 1, v6), v5[v4 + 3] & 255);
                                        v4 += 4;
                                        break;
                                    case 200:
                                    case 201:
                                        param1.visitJumpInsn(v32 - v29, v12[v30 + this.readInt(v4 + 1)]);
                                        v4 += 5;
                                        break;
                                    case 202:
                                    case 203:
                                    case 204:
                                    case 205:
                                    case 206:
                                    case 207:
                                    case 208:
                                    case 209:
                                    case 210:
                                    case 211:
                                    case 212:
                                    case 213:
                                    case 214:
                                    case 215:
                                    case 216:
                                    case 217:
                                    case 218:
                                    case 219:
                                        v32 = v32 < 218 ? v32 - 49 : v32 - 20;
                                        Label v33 = v12[v30 + this.readUnsignedShort(v4 + 1)];
                                        if (v32 != 167 && v32 != 168) {
                                            v32 = v32 < 167 ? (v32 + 1 ^ 1) - 1 : v32 ^ 1;
                                            Label v34 = this.readLabelClearingFlag(v30 + 3, v12);
                                            param1.visitJumpInsn(v32, v34);
                                            param1.visitJumpInsn(200, v33);
                                            var75 = true;
                                        } else {
                                            param1.visitJumpInsn(v32 + 33, v33);
                                        }

                                        v4 += 3;
                                        break;
                                    case 220:
                                        param1.visitJumpInsn(200, v12[v30 + this.readInt(v4 + 1)]);
                                        var75 = true;
                                        v4 += 5;
                                        break;
                                    default:
                                        throw new AssertionError();
                                }

                                for (; v19 != null && var65 < v19.length && var69 <= v30; var69 = this.getTypeAnnotationPathOffset(v19, ++var65)) {
                                    if (var69 == v30) {
                                        int var96 = this.readTypeAnnotation(param2, v19[var65]);
                                        String var107 = this.readUTF8(var96, v6);
                                        var96 += 2;
                                        this.readElementValues(param1.visitInsnAnnotation(param2.access, param2.typePath, var107, true), var96, true, v6);
                                    }
                                }

                                for (; v20 != null && var71 < v20.length && var73 <= v30; var73 = this.getTypeAnnotationPathOffset(v20, ++var71)) {
                                    if (var73 == v30) {
                                        int var98 = this.readTypeAnnotation(param2, v20[var71]);
                                        String var108 = this.readUTF8(var98, v6);
                                        var98 += 2;
                                        this.readElementValues(param1.visitInsnAnnotation(param2.access, param2.typePath, var108, false), var98, true, v6);
                                    }
                                }
                            }

                            if (v12[v9] != null) {
                                param1.visitLabel(v12[v9]);
                            }

                            if (var62 != 0 && (param2.maxStack & 2) == 0) {
                                int[] var76 = null;
                                if (v18 != 0) {
                                    var76 = new int[this.readUnsignedShort(v18) * 3];
                                    v4 = v18 + 2;

                                    for (int var78 = var76.length; var78 > 0; v4 += 10) {
                                        int var79 = var78 + -1;
                                        var76[var79] = v4 + 6;
                                        int var80 = var79 + -1;
                                        var76[var80] = this.readUnsignedShort(v4 + 8);
                                        var78 = var80 + -1;
                                        var76[var78] = this.readUnsignedShort(v4);
                                    }
                                }

                                int var81 = this.readUnsignedShort(var62);
                                v4 = var62 + 2;

                                while (true) {
                                    var130 = var81;
                                    var81 += -1;
                                    if (var130 <= 0) {
                                        break;
                                    }

                                    int var89 = this.readUnsignedShort(v4);
                                    int var100 = this.readUnsignedShort(v4 + 2);
                                    String var109 = this.readUTF8(v4 + 4, v6);
                                    String var115 = this.readUTF8(v4 + 6, v6);
                                    int var121 = this.readUnsignedShort(v4 + 8);
                                    v4 += 10;
                                    String var126 = null;
                                    if (var76 != null) {
                                        for (int var128 = 0; var128 < var76.length; var128 += 3) {
                                            if (var76[var128] == var89 && var76[var128 + 1] == var121) {
                                                var126 = this.readUTF8(var76[var128 + 2], v6);
                                                break;
                                            }
                                        }
                                    }

                                    param1.visitLocalVariable(var109, var115, var126, v12[var89], v12[var89 + var100], var121);
                                }
                            }

                            if (v19 != null) {
                                for (int var101 : v19) {
                                    int var110 = this.readByte(var101);
                                    if (var110 == 64 || var110 == 65) {
                                        v4 = this.readTypeAnnotation(param2, var101);
                                        String var116 = this.readUTF8(v4, v6);
                                        v4 += 2;
                                        this.readElementValues(
                                            param1.visitLocalVariableAnnotation(
                                                param2.access, param2.typePath, param2.lineNumbers, param2.labels, param2.intervals, var116, true
                                            ),
                                            v4,
                                            true,
                                            v6
                                        );
                                    }
                                }
                            }

                            if (v20 != null) {
                                for (int var102 : v20) {
                                    int var111 = this.readByte(var102);
                                    if (var111 == 64 || var111 == 65) {
                                        v4 = this.readTypeAnnotation(param2, var102);
                                        String var117 = this.readUTF8(v4, v6);
                                        v4 += 2;
                                        this.readElementValues(
                                            param1.visitLocalVariableAnnotation(
                                                param2.access, param2.typePath, param2.lineNumbers, param2.labels, param2.intervals, var117, false
                                            ),
                                            v4,
                                            true,
                                            v6
                                        );
                                    }
                                }
                            }

                            while (v21 != null) {
                                Attribute var77 = v21.nextAttribute;
                                v21.nextAttribute = null;
                                param1.visitAttribute(v21);
                                v21 = var77;
                            }

                            param1.visitMaxs(v7, v8);
                            return;
                        }

                        String v23 = this.readUTF8(v4, v6);
                        int v24 = this.readInt(v4 + 2);
                        v4 += 6;
                        if ("LocalVariableTable".equals(v23)) {
                            if ((param2.maxStack & 2) == 0) {
                                var62 = v4;
                                int var70 = this.readUnsignedShort(v4);
                                int var67 = v4 + 2;

                                while (true) {
                                    var130 = var70;
                                    var70 += -1;
                                    if (var130 <= 0) {
                                        break;
                                    }

                                    int var72 = this.readUnsignedShort(var67);
                                    this.markLabelFlagged(var72, v12);
                                    int var74 = this.readUnsignedShort(var67 + 2);
                                    this.markLabelFlagged(var72 + var74, v12);
                                    var67 += 10;
                                }
                            }
                        } else if ("LocalVariableTypeTable".equals(v23)) {
                            v18 = v4;
                        } else if ("LineNumberTable".equals(v23)) {
                            if ((param2.maxStack & 2) == 0) {
                                int v26 = this.readUnsignedShort(v4);
                                int var66 = v4 + 2;

                                while (true) {
                                    var130 = v26;
                                    v26 += -1;
                                    if (var130 <= 0) {
                                        break;
                                    }

                                    int v27 = this.readUnsignedShort(var66);
                                    int v28 = this.readUnsignedShort(var66 + 2);
                                    var66 += 4;
                                    this.markLabelFlagged(v27, v12);
                                    v12[v27].addLineNumber(v28);
                                }
                            }
                        } else if ("RuntimeVisibleTypeAnnotations".equals(v23)) {
                            v19 = this.readTypeAnnotations(param1, param2, v4, true);
                        } else if ("RuntimeInvisibleTypeAnnotations".equals(v23)) {
                            v20 = this.readTypeAnnotations(param1, param2, v4, false);
                        } else if ("StackMapTable".equals(v23)) {
                            if ((param2.maxStack & 4) == 0) {
                                var57 = v4 + 2;
                                var59 = v4 + v24;
                            }
                        } else if ("StackMap".equals(v23)) {
                            if ((param2.maxStack & 4) == 0) {
                                var57 = v4 + 2;
                                var59 = v4 + v24;
                                var61 = false;
                            }
                        } else {
                            Attribute v25 = this.readAttribute(param2.attributes, v23, v4, v24, v6, param3, v12);
                            v25.nextAttribute = v21;
                            v21 = v25;
                        }

                        v4 += v24;
                    }
                }

                Label var56 = this.readLabelClearingFlag(this.readUnsignedShort(v4), v12);
                Label var58 = this.readLabelClearingFlag(this.readUnsignedShort(v4 + 2), v12);
                Label var60 = this.readLabelClearingFlag(this.readUnsignedShort(v4 + 4), v12);
                String v17 = this.readUTF8(this.constantPoolOffsets[this.readUnsignedShort(v4 + 6)], v6);
                v4 += 8;
                param1.visitTryCatchBlock(var56, var58, var60, v17);
            }
        }
    }

    public void removedMethodStub(int param1) {
    }

    public Label readLabel(int param1, Label[] param2) {
        if (param2[param1] == null) {
            param2[param1] = new Label();
        }
        return param2[param1];
    }

    private final Label readLabelClearingFlag(int param1, Label[] param2) {
        Label v3 = this.readLabel(param1, param2);
        v3.flags = (short)(v3.flags & 0xFFFFFFFE);
        return v3;
    }

    private final void markLabelFlagged(int param1, Label[] param2) {
        if (param2[param1] == null) {
            this.readLabel((int)param1, (Label[])param2).flags = (short)(this.readLabel((int)param1, (Label[])param2).flags | 1);
        }
    }

   private final int[] readTypeAnnotations(MethodVisitor param1, MethodVisitorState param2, int param3, boolean param4) {
      var v5 = param2.buffer;
      var v7 = new int[this.readUnsignedShort(param3)];
      int v6 = param3 + 2;

      for (int v8 = 0; v8 < v7.length; v8++) {
         int v9;
         v7[v8] = v6;
         v9 = this.readInt(v6);
         label32:
         switch (v9 >>> 24) {
            case 0:
            case 1:
            case 2:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
            case 12:
            case 13:
            case 14:
            case 15:
            case 19:
            case 20:
            case 21:
            case 22:
            case 24:
            case 25:
            case 26:
            case 27:
            case 28:
            case 29:
            case 30:
            case 31:
            case 32:
            case 33:
            case 34:
            case 35:
            case 36:
            case 37:
            case 38:
            case 39:
            case 40:
            case 41:
            case 42:
            case 43:
            case 44:
            case 45:
            case 46:
            case 47:
            case 48:
            case 49:
            case 50:
            case 51:
            case 52:
            case 53:
            case 54:
            case 55:
            case 56:
            case 57:
            case 58:
            case 59:
            case 60:
            case 61:
            case 62:
            case 63:
            default:
               throw new IllegalArgumentException();
            case 16:
            case 17:
            case 18:
            case 23:
            case 66:
            case 67:
            case 68:
            case 69:
            case 70:
               v6 += 3;
               break;
            case 64:
            case 65:
               int v10 = this.readUnsignedShort(v6 + 1);
               v6 += 3;

               while (true) {
                  int var10000 = v10;
                  v10 += -1;
                  if (var10000 <= 0) {
                     break label32;
                  }

                  var v11 = this.readUnsignedShort(v6);
                  var v12 = this.readUnsignedShort(v6 + 2);
                  v6 += 6;
                  this.readLabelClearingFlag(v11, param2.localVariables);
                  this.readLabelClearingFlag(v11 + v12, param2.localVariables);
               }
            case 71:
            case 72:
            case 73:
            case 74:
            case 75:
               v6 += 4;
         }

         int var17 = this.readByte(v6);
         if (v9 >>> 24 == 66) {
            var var18 = var17 == 0 ? null : new TypePath(this.classFileBuffer, v6);
            v6 += 1 + 2 * var17;
            var var19 = this.readUTF8(v6, v5);
            v6 += 2;
            v6 = this.readElementValues(param1.visitTryCatchAnnotation(v9 & -256, var18, var19, param4), v6, true, v5);
         } else {
            v6 += 3 + 2 * var17;
            v6 = this.readElementValues(null, v6, true, v5);
         }
      }

      return v7;
   }

    private final int getTypeAnnotationPathOffset(int[] param1, int param2) {
        if (param1 != null && param2 < param1.length) {
            if (this.readByte(param1[param2]) >= 67) {
                return this.readUnsignedShort(param1[param2] + 1);
            }
        }
        return -1;
    }

    private final int readTypeAnnotation(MethodVisitorState param1, int param2) {
        int v5;
        int v3;
        int v4 = this.readInt(param2);
        switch (v4 >>> 24) {
            case 71: 
            case 72: 
            case 73: 
            case 74: 
            case 75: {
                v4 &= 0xFF0000FF;
                v3 = param2 + 4;
                break;
            }
            case 0: 
            case 1: 
            case 22: {
                v4 &= 0xFFFF0000;
                v3 = param2 + 2;
                break;
            }
            case 64: 
            case 65: {
                v4 &= 0xFF000000;
                v5 = this.readUnsignedShort(param2 + 1);
                v3 = param2 + 3;
                param1.lineNumbers = new Label[v5];
                param1.labels = new Label[v5];
                param1.intervals = new int[v5];
                for (int v6 = 0; v6 < v5; v3 += 6, ++v6) {
                    int v7 = this.readUnsignedShort(v3);
                    int v8 = this.readUnsignedShort(v3 + 2);
                    int v9 = this.readUnsignedShort(v3 + 4);
                    param1.lineNumbers[v6] = this.readLabelClearingFlag(v7, param1.localVariables);
                    param1.labels[v6] = this.readLabelClearingFlag(v7 + v8, param1.localVariables);
                    param1.intervals[v6] = v9;
                }
                break;
            }
            case 16: 
            case 17: 
            case 18: 
            case 23: 
            case 66: {
                v4 &= 0xFFFFFF00;
                v3 = param2 + 3;
                break;
            }
            case 67: 
            case 68: 
            case 69: 
            case 70: {
                v4 &= 0xFF000000;
                v3 = param2 + 3;
                break;
            }
            default: {
                throw new IllegalArgumentException();
            }
            case 19: 
            case 20: 
            case 21: {
                v4 &= 0xFF000000;
                v3 = param2 + 1;
            }
        }
        param1.access = v4;
        v5 = this.readByte(v3);
        param1.typePath = v5 == 0 ? null : new TypePath(this.classFileBuffer, v3);
        return v3 + 1 + 2 * v5;
    }

    private final void readParameterAnnotations(MethodVisitor param1, MethodVisitorState param2, int param3, boolean param4) {
        int v5 = param3 + 1;
        int v6 = this.classFileBuffer[param3] & 0xFF;
        param1.visitAnnotableParameterCount(v6, param4);
        char[] v7 = param2.buffer;
        int v8 = 0;
        while (true) {
            int v9;
            if (v8 < v6) {
                v9 = this.readUnsignedShort(v5);
                v5 += 2;
            } else {
                return;
            }
            while (true) {
                int n = v9;
                v9 += -1;
                if (n <= 0) break;
                String v10 = this.readUTF8(v5, v7);
                v5 += 2;
                v5 = this.readElementValues(param1.visitParameterAnnotation(v8, v10, param4), v5, true, v7);
            }
            ++v8;
        }
    }

    private final int readElementValues(AnnotationVisitor param1, int param2, boolean param3, char[] param4) {
        int v6 = this.readUnsignedShort(param2);
        int v5 = param2 + 2;
        if (param3) {
            while (true) {
                int n = v6;
                v6 += -1;
                if (n > 0) {
                    String v7 = this.readUTF8(v5, param4);
                    v5 = this.readElementValue(param1, v5 + 2, v7, param4);
                    continue;
                }
                break;
            }
        } else {
            while (true) {
                int n = v6;
                v6 += -1;
                if (n <= 0) break;
                v5 = this.readElementValue(param1, v5, null, param4);
            }
        }
        if (param1 == null) return v5;
        param1.visitEnd();
        return v5;
    }

    /*
     * Exception decompiling
     */
    private final int readElementValue(AnnotationVisitor param1, int param2, String param3, char[] param4) {
        int v0 = param2;
        if (param1 == null) {
            switch (this.classFileBuffer[v0] & 0xFF) {
                case 101:
                    return v0 + 5;
                case 64:
                    return this.readElementValues(null, v0 + 3, true, param4);
                case 91:
                    return this.readElementValues(null, v0 + 1, false, param4);
                default:
                    return v0 + 3;
            }
        }
        switch (this.classFileBuffer[v0++] & 0xFF) {
            case 66:
                param1.visit(param3, (byte)this.readInt(this.constantPoolOffsets[this.readUnsignedShort(v0)]));
                v0 += 2;
                break;
            case 67:
                param1.visit(param3, Character.valueOf((char)this.readInt(this.constantPoolOffsets[this.readUnsignedShort(v0)])));
                v0 += 2;
                break;
            case 68:
            case 70:
            case 73:
            case 74:
                param1.visit(param3, this.readConst(this.readUnsignedShort(v0), param4));
                v0 += 2;
                break;
            case 83:
                param1.visit(param3, (short)this.readInt(this.constantPoolOffsets[this.readUnsignedShort(v0)]));
                v0 += 2;
                break;
            case 90:
                param1.visit(param3, this.readInt(this.constantPoolOffsets[this.readUnsignedShort(v0)]) == 0 ? Boolean.FALSE : Boolean.TRUE);
                v0 += 2;
                break;
            case 115:
                param1.visit(param3, this.readUTF8(v0, param4));
                v0 += 2;
                break;
            case 101:
                param1.visitEnum(param3, this.readUTF8(v0, param4), this.readUTF8(v0 + 2, param4));
                v0 += 4;
                break;
            case 99:
                param1.visit(param3, Type.getType(this.readUTF8(v0, param4)));
                v0 += 2;
                break;
            case 64:
                v0 = this.readElementValues(param1.visitAnnotation(param3, this.readUTF8(v0, param4)), v0 + 2, true, param4);
                break;
            case 91: {
                int v1 = this.readUnsignedShort(v0);
                v0 += 2;
                if (v1 == 0) {
                    return this.readElementValues(param1.visitArray(param3), v0 - 2, false, param4);
                }
                label0:
                switch (this.classFileBuffer[v0] & 0xFF) {
                    case 66: {
                        byte[] v2 = new byte[v1];
                        for (int v3 = 0; v3 < v1; ++v3) {
                            v2[v3] = (byte)this.readInt(this.constantPoolOffsets[this.readUnsignedShort(v0 + 1)]);
                            v0 += 3;
                        }
                        param1.visit(param3, v2);
                        break label0;
                    }
                    case 90: {
                        boolean[] v2 = new boolean[v1];
                        for (int v3 = 0; v3 < v1; ++v3) {
                            v2[v3] = this.readInt(this.constantPoolOffsets[this.readUnsignedShort(v0 + 1)]) != 0;
                            v0 += 3;
                        }
                        param1.visit(param3, v2);
                        break label0;
                    }
                    case 83: {
                        short[] v2 = new short[v1];
                        for (int v3 = 0; v3 < v1; ++v3) {
                            v2[v3] = (short)this.readInt(this.constantPoolOffsets[this.readUnsignedShort(v0 + 1)]);
                            v0 += 3;
                        }
                        param1.visit(param3, v2);
                        break label0;
                    }
                    case 67: {
                        char[] v2 = new char[v1];
                        for (int v3 = 0; v3 < v1; ++v3) {
                            v2[v3] = (char)this.readInt(this.constantPoolOffsets[this.readUnsignedShort(v0 + 1)]);
                            v0 += 3;
                        }
                        param1.visit(param3, v2);
                        break label0;
                    }
                    case 73: {
                        int[] v2 = new int[v1];
                        for (int v3 = 0; v3 < v1; ++v3) {
                            v2[v3] = this.readInt(this.constantPoolOffsets[this.readUnsignedShort(v0 + 1)]);
                            v0 += 3;
                        }
                        param1.visit(param3, v2);
                        break label0;
                    }
                    case 74: {
                        long[] v2 = new long[v1];
                        for (int v3 = 0; v3 < v1; ++v3) {
                            v2[v3] = this.readLong(this.constantPoolOffsets[this.readUnsignedShort(v0 + 1)]);
                            v0 += 3;
                        }
                        param1.visit(param3, v2);
                        break label0;
                    }
                    case 70: {
                        float[] v2 = new float[v1];
                        for (int v3 = 0; v3 < v1; ++v3) {
                            v2[v3] = Float.intBitsToFloat(this.readInt(this.constantPoolOffsets[this.readUnsignedShort(v0 + 1)]));
                            v0 += 3;
                        }
                        param1.visit(param3, v2);
                        break label0;
                    }
                    case 68: {
                        double[] v2 = new double[v1];
                        for (int v3 = 0; v3 < v1; ++v3) {
                            v2[v3] = Double.longBitsToDouble(this.readLong(this.constantPoolOffsets[this.readUnsignedShort(v0 + 1)]));
                            v0 += 3;
                        }
                        param1.visit(param3, v2);
                        break label0;
                    }
                    default:
                        break;
                }
                v0 = this.readElementValues(param1.visitArray(param3), v0 - 2, false, param4);
                break;
            }
            default:
                throw new IllegalArgumentException();
        }
        return v0;
    }

   private final void computeInitialLocals(MethodVisitorState param1) {
      var v2 = param1.descriptor;
      var v3 = param1.constantPool;
      int v4 = 0;
      if ((param1.maxLocals & 8) == 0) {
         if ("<init>".equals(param1.name)) {
            v4 = 1;
            v3[0] = null;
         } else {
            v4 = 1;
            v3[0] = this.readClass(this.header + 2, param1.buffer);
         }
      }

      int v5 = 1;

      while (true) {
         int v6 = v5;
         switch (v2.charAt(v5++)) {
            case 'B':
            case 'C':
            case 'I':
            case 'S':
            case 'Z':
               v3[v4++] = null;
               break;
            case 'D':
               v3[v4++] = null;
               break;
            case 'E':
            case 'G':
            case 'H':
            case 'K':
            case 'M':
            case 'N':
            case 'O':
            case 'P':
            case 'Q':
            case 'R':
            case 'T':
            case 'U':
            case 'V':
            case 'W':
            case 'X':
            case 'Y':
            default:
               param1.codeStart = v4;
               return;
            case 'F':
               v3[v4++] = null;
               break;
            case 'J':
               v3[v4++] = null;
               break;
            case 'L':
               while (v2.charAt(v5) != ';') {
                  v5++;
               }

               v3[v4++] = v2.substring(v6 + 1, v5++);
               break;
            case '[':
               while (v2.charAt(v5) == '[') {
                  v5++;
               }

               if (v2.charAt(v5) == 'L') {
                  v5++;

                  while (v2.charAt(v5) != ';') {
                     v5++;
                  }
               }

               v3[v4++] = v2.substring(v6, ++v5);
         }
      }
   }

        private final int readStackMapFrame(int param1, boolean param2, boolean param3, MethodVisitorState param4) {
        int v5 = param1;
        char[] v6 = param4.buffer;
        Label[] v7 = param4.localVariables;
        int v8;
        if (param2) {
            v5 = param1 + 1;
            v8 = this.classFileBuffer[param1] & 255;
      } else {
            v8 = 255;
            param4.classVersion = -1;
        }
        param4.codeLength = 0;
        int v9;
        if (v8 < 64) {
            v9 = v8;
            param4.constantPoolCount = 3;
            param4.constantPoolStrings = 0;
        } else if (v8 < 128) {
            v9 = v8 - 64;
            v5 = this.readVerificationTypeInfo(v5, param4.bootstrapMethods, 0, v6, v7);
            param4.constantPoolCount = 4;
            param4.constantPoolStrings = 1;
        } else {
            if (v8 < 247) {
                throw new IllegalArgumentException();
            }
            v9 = this.readUnsignedShort(v5);
            v5 += 2;
            if (v8 == 247) {
                v5 = this.readVerificationTypeInfo(v5, param4.bootstrapMethods, 0, v6, v7);
                param4.constantPoolCount = 4;
                param4.constantPoolStrings = 1;
            } else if (v8 >= 248 && v8 < 251) {
                param4.constantPoolCount = 2;
                param4.codeLength = 251 - v8;
                param4.codeStart -= param4.codeLength;
                param4.constantPoolStrings = 0;
            } else if (v8 == 251) {
                param4.constantPoolCount = 3;
                param4.constantPoolStrings = 0;
            } else if (v8 < 255) {
                int v10 = param3 ? param4.codeStart : 0;
                for (int v11 = v8 - 251; v11 > 0; v11 += -1) {
                    v5 = this.readVerificationTypeInfo(v5, param4.constantPool, v10++, v6, v7);
                }
                param4.constantPoolCount = 1;
                param4.codeLength = v8 - 251;
                param4.codeStart += param4.codeLength;
                param4.constantPoolStrings = 0;
            } else {
                int var14 = this.readUnsignedShort(v5);
                v5 += 2;
                param4.constantPoolCount = 0;
                param4.codeLength = var14;
                param4.codeStart = var14;
                for (int var15 = 0; var15 < var14; var15++) {
                    v5 = this.readVerificationTypeInfo(v5, param4.constantPool, var15, v6, v7);
                }
                int var16 = this.readUnsignedShort(v5);
                v5 += 2;
                param4.constantPoolStrings = var16;
                for (int v12 = 0; v12 < var16; v12++) {
                    v5 = this.readVerificationTypeInfo(v5, param4.bootstrapMethods, v12, v6, v7);
                }
            }
        }
        param4.classVersion += v9 + 1;
        this.readLabelClearingFlag(param4.classVersion, v7);
        return v5;
    }

    private final int readVerificationTypeInfo(int param1, Object[] param2, int param3, char[] param4, Label[] param5) {
        int v6 = param1 + 1;
        int v7 = this.classFileBuffer[param1] & 0xFF;
        switch (v7) {
            case 6: {
                param2[param3] = null;
                break;
            }
            case 2: {
                param2[param3] = null;
                break;
            }
            case 1: {
                param2[param3] = null;
                break;
            }
            case 8: {
                param2[param3] = this.readLabelClearingFlag(this.readUnsignedShort(v6), param5);
                v6 += 2;
                break;
            }
            case 7: {
                param2[param3] = this.readClass(v6, param4);
                v6 += 2;
                break;
            }
            case 5: {
                param2[param3] = null;
                break;
            }
            case 0: {
                param2[param3] = null;
                break;
            }
            case 3: {
                param2[param3] = null;
                break;
            }
            default: {
                throw new IllegalArgumentException();
            }
            case 4: {
                param2[param3] = null;
            }
        }
        return v6;
    }

        public final int getFirstAttributeOffset() {
        int v1 = this.header + 8 + (this.readUnsignedShort(this.header + 6) << 1);
        int v2 = this.readUnsignedShort(v1);
        v1 += 2;
        while (true) {
            int var10000 = v2;
            v2 += -1;
            if (var10000 <= 0) {
                int var7 = this.readUnsignedShort(v1);
                v1 += 2;
                while (true) {
                    var10000 = var7;
                    var7 += -1;
                    if (var10000 <= 0) {
                        return v1 + 2;
                    }
                    int v4 = this.readUnsignedShort(v1 + 6);
                    v1 += 8;
                    while (true) {
                        var10000 = v4;
                        v4 += -1;
                        if (var10000 <= 0) {
                            break;
                        }
                        v1 += 6 + this.readInt(v1 + 2);
                    }
                }
            }
            int v3 = this.readUnsignedShort(v1 + 6);
            v1 += 8;
            while (true) {
                var10000 = v3;
                v3 += -1;
                if (var10000 <= 0) {
                    break;
                }
                v1 += 6 + this.readInt(v1 + 2);
            }
        }
    }

   private final int[] readBootstrapMethods(int param1) {
      var v2 = new char[param1];
      int v3 = this.getFirstAttributeOffset();

      for (int v4 = this.readUnsignedShort(v3 - 2); v4 > 0; v4 += -1) {
         var v5 = this.readUTF8(v3, v2);
         int v6 = this.readInt(v3 + 2);
         v3 += 6;
         if ("BootstrapMethods".equals(v5)) {
            var v7 = new int[this.readUnsignedShort(v3)];
            int v8 = v3 + 2;

            for (int v9 = 0; v9 < v7.length; v9++) {
               v7[v9] = v8;
               v8 += 4 + (this.readUnsignedShort(v8 + 2) << 1);
            }

            return v7;
         }

         v3 += v6;
      }

      throw new IllegalArgumentException();
   }

    private final Attribute readAttribute(Attribute[] param1, String param2, int param3, int param4, char[] param5, int param6, Label[] param7) {
        int v8 = param1.length;
        int v9 = 0;
        while (v9 < v8) {
            Attribute v10 = param1[v9];
            if (v10.type.equals(param2)) {
                return v10.read(this, param3, param4, param5, param6, param7);
            }
            ++v9;
        }
        return new Attribute(param2).read(this, param3, param4, null, -1, null);
    }

    public int getItemCount() {
        return this.constantPoolOffsets.length;
    }

    public int getItem(int param1) {
        return this.constantPoolOffsets[param1];
    }

    public int getMaxStringLength() {
        return this.maxStringLength;
    }

    public int readByte(int param1) {
        return this.classFileBuffer[param1] & 0xFF;
    }

    public byte[] readBytes(int param1, int param2) {
        byte[] v3 = new byte[param2];
        System.arraycopy(this.classFileBuffer, param1, v3, 0, param2);
        return v3;
    }

    public int readUnsignedShort(int param1) {
        byte[] v2 = this.classFileBuffer;
        return (v2[param1] & 0xFF) << 8 | v2[param1 + 1] & 0xFF;
    }

    public short readShort(int param1) {
        byte[] v2 = this.classFileBuffer;
        return (short)((v2[param1] & 0xFF) << 8 | v2[param1 + 1] & 0xFF);
    }

    public int readInt(int param1) {
        byte[] v2 = this.classFileBuffer;
        return (v2[param1] & 0xFF) << 24 | (v2[param1 + 1] & 0xFF) << 16 | (v2[param1 + 2] & 0xFF) << 8 | v2[param1 + 3] & 0xFF;
    }

    public long readLong(int param1) {
        long v2 = this.readInt(param1);
        long v4 = (long)this.readInt(param1 + 4) & 0xFFFFFFFFL;
        return v2 << 32 | v4;
    }

    public String readUTF8(int param1, char[] param2) {
        int v3 = this.readUnsignedShort(param1);
        if (param1 == 0 || v3 == 0) {
            return null;
        }
        return this.readUtf(v3, param2);
    }

    public final String readUtf(int param1, char[] param2) {
        String v3 = this.constantUtf8Values[param1];
        if (v3 != null) {
            return v3;
        }
        int v4 = this.constantPoolOffsets[param1];
        this.constantUtf8Values[param1] = this.decodeModifiedUtf8(v4 + 2, this.readUnsignedShort(v4), param2);
        return this.constantUtf8Values[param1];
    }

   private final String decodeModifiedUtf8(int param1, int param2, char[] param3) {
      int v4 = param1;
      int v5 = param1 + param2;
      int v6 = 0;
      var v7 = this.classFileBuffer;

      while (v4 < v5) {
         int v8 = v7[v4++];
         if ((v8 & 128) == 0) {
            param3[v6++] = (char)(v8 & 127);
         } else if ((v8 & 224) == 192) {
            param3[v6++] = (char)(((v8 & 31) << 6) + (v7[v4++] & 63));
         } else {
            param3[v6++] = (char)(((v8 & 15) << 12) + ((v7[v4++] & 63) << 6) + (v7[v4++] & 63));
         }
      }

      return new String(param3, 0, v6);
   }

    private final String readNameByIndex(int param1, char[] param2) {
        return this.readUTF8(this.constantPoolOffsets[this.readUnsignedShort(param1)], param2);
    }

    public String readClass(int param1, char[] param2) {
        return this.readNameByIndex(param1, param2);
    }

    public String readModuleName(int param1, char[] param2) {
        return this.readNameByIndex(param1, param2);
    }

    public String readPackageName(int param1, char[] param2) {
        return this.readNameByIndex(param1, param2);
    }

    private final InvokeDynamicEntry readInvokeDynamic(int param1, char[] param2) {
        InvokeDynamicEntry v3 = this.invokeDynamicCache[param1];
        if (v3 != null) {
            return v3;
        }
        int v4 = this.constantPoolOffsets[param1];
        int v5 = this.constantPoolOffsets[this.readUnsignedShort(v4 + 2)];
        String v6 = this.readUTF8(v5, param2);
        String v7 = this.readUTF8(v5 + 2, param2);
        int v8 = this.bootstrapMethodOffsets[this.readUnsignedShort(v4)];
        ClassReader classReader = this;
        Handle v9 = (Handle)classReader.readConst(classReader.readUnsignedShort(v8), param2);
        Object[] v10 = new Object[this.readUnsignedShort(v8 + 2)];
        v8 += 4;
        for (int v11 = 0; v11 < v10.length; ++v11) {
            v10[v11] = this.readConst(this.readUnsignedShort(v8), param2);
            v8 += 2;
        }
        this.invokeDynamicCache[param1] = new InvokeDynamicEntry(v6, v7, v9, v10);
        return this.invokeDynamicCache[param1];
    }

        public Object readConst(int param1, char[] param2) {
        int v3 = this.constantPoolOffsets[param1];
        switch (this.classFileBuffer[v3 - 1]) {
            case 3: {
                return this.readInt(v3);
            }
            case 4: {
                return Float.valueOf(Float.intBitsToFloat(this.readInt(v3)));
            }
            case 5: {
                return this.readLong(v3);
            }
            case 6: {
                return Double.longBitsToDouble(this.readLong(v3));
            }
            case 7: {
                return Type.getObjectType(this.readUTF8(v3, param2));
            }
            case 8: {
                return this.readUTF8(v3, param2);
            }
            case 15: {
                int v4 = this.readByte(v3);
                int v5 = this.constantPoolOffsets[this.readUnsignedShort(v3 + 1)];
                int v6 = this.constantPoolOffsets[this.readUnsignedShort(v5 + 2)];
                String v7 = this.readClass(v5, param2);
                String v8 = this.readUTF8(v6, param2);
                String v9 = this.readUTF8(v6 + 2, param2);
                boolean v10 = this.classFileBuffer[v5 - 1] == 11;
                return new Handle(v4, v7, v8, v9, v10);
            }
            case 16: {
                return Type.getMethodType(this.readUTF8(v3, param2));
            }
            case 17: {
                return this.readInvokeDynamic(param1, param2);
            }
            default: {
                throw new IllegalArgumentException();
            }
        }
    }
}

