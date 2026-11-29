package com.preemptive.dasho.engine.strings;

import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.model.BytecodeMethodModel;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.engine.ClassResolver;
import com.preemptive.dasho.bytecode.constantpool.ConstantFactory;
import com.preemptive.dasho.bytecode.model.FieldItem;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import com.preemptive.dasho.bytecode.constantpool.JvmNameConstants;
import com.preemptive.dasho.support.text.LabeledText;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.bytecode.model.MethodSignatureRef;
import com.preemptive.dasho.bytecode.constantpool.MethodrefConstant;
import com.preemptive.dasho.bytecode.constantpool.NameAndTypeConstant;
import com.preemptive.dasho.bytecode.model.ParsedClass;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.CustomEncryptionException;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import com.preemptive.exception.DashOUnsupportedClassVersionError;
import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.List;

public class InstrumentedClassLoader
implements StringEncryptor {
    private static URLClassLoader classLoader = null;
    private static File classDirectory = null;
    private boolean instrumented;
    private boolean loading;
    private final File archive;
    private final String className;
    private final String descriptor;
    private final String superName;
    private final String sourceFile;
    private Method defineMethod;
    private ClassInfo classModel;
    private BytecodeMethodModel memberModel;
    private MethodrefConstant classPool;

    public InstrumentedClassLoader(boolean param1, File param2, String param3, String param4, String param5, String param6) {
        this.instrumented = param1;
        this.archive = param2;
        this.className = param3;
        this.descriptor = param4;
        this.superName = param5;
        this.sourceFile = param6;
        this.loading = false;
    }

    public void loadClassFile(ClassResolver param1) throws CustomEncryptionException {
      if (!this.instrumented) {
         return;
      }
      try {
         this.reset();
         this.defineMethod = this.getDefineMethod();
         this.loadInstrumentedClass(param1);
      }
      catch (CustomEncryptionException | DashOError v2) {
         this.instrumented = false;
         throw v2;
      }
      catch (Exception v2) {
         this.instrumented = false;
         throw new CustomEncryptionException("Issue validating custom encryption configuration.", v2);
      }
   }


   private final void reset() throws CustomEncryptionException {
      if (this.archive == null) {
         throw new CustomEncryptionException("Encryption jar is blank.");
      } else if (StringUtils.isNumeric(this.className)) {
         throw new CustomEncryptionException("Encryption class is blank.");
      } else if (StringUtils.isNumeric(this.descriptor)) {
         throw new CustomEncryptionException("Encryption method is blank.");
      } else if (StringUtils.isNumeric(this.superName)) {
         throw new CustomEncryptionException("Decryption class is blank.");
      } else if (StringUtils.isNumeric(this.sourceFile)) {
         throw new CustomEncryptionException("Decryption method is blank.");
      }
   }


   private final Method getDefineMethod() throws CustomEncryptionException {
      try {
         if (!this.archive.canRead()) {
            throw new CustomEncryptionException("Unable to read jar file :" + this.archive);
         } else {
            URLClassLoader v1 = createClassLoader(this.archive);

            Class<?> v2;
            try {
               v2 = v1.loadClass(this.className);
            } catch (UnsupportedClassVersionError var6) {
               byte var10004 = 10;
               var10004 = 10;
               byte var10003 = 20;
               throw new DashOUnsupportedClassVersionError(this.className, "for custom string encryption", var6);
            }

            Method v3 = v2.getMethod(this.descriptor, String.class);
            int v4 = v3.getModifiers();
            if (!Modifier.isStatic(v4)) {
               throw new CustomEncryptionException("Encryption method " + this.className + "." + this.descriptor + "() is not static.");
            } else if (v3.getExceptionTypes().length > 0) {
               throw new CustomEncryptionException("Encryption method " + this.className + "." + this.descriptor + "() is declared to throw exceptions.");
            } else {
               Class<?> v5 = v3.getReturnType();
               if (v5 != null) {
                  String var10000 = v5.getName();
                  byte var10002 = 1;
                  byte var10001 = 3;
                  var10002 = 11;
                  var10001 = 11;
                  byte var16 = 22;
                  var10002 = 22;
                  var10002 = 7;
                  var10001 = 7;
                  if (var10000.equals("[Ljava.lang.String;")) {
                     return v3;
                  }
               }

               StringBuilder var15 = new StringBuilder().append("Encryption method ").append(this.className).append(".").append(this.descriptor);
               byte var19 = 10;
               var19 = 10;
               byte var17 = 20;
               throw new CustomEncryptionException(var15.append("() does not return String[].").toString());
            }
         }
      } catch (ClassNotFoundException var7) {
         throw new CustomEncryptionException("Error finding encryption class " + this.className + ":", var7);
      } catch (CustomEncryptionException | DashOError var8) {
         throw var8;
      } catch (Exception var9) {
         throw new CustomEncryptionException("Error finding encryption method", var9);
      }
   }


   private final void loadInstrumentedClass(ClassResolver param1) throws CustomEncryptionException {
      try {
         ParsedClass v2 = param1.resolveClassName(this.superName);
         if (v2 == null) {
            throw new CustomEncryptionException("Error finding decryption class " + this.superName + ".");
         }
         List<MethodSignatureRef> v3 = v2.getMethods();
         MethodSignatureRef v4 = null;
         for (MethodSignatureRef v6 : v3) {
            if (!this.sourceFile.equals(v6.getMethodName())) {
               continue;
            }
            if (!"Ljava/lang/String;Ljava/lang/String;".equals(v6.getDescriptor())) {
               continue;
            }
            v4 = v6;
            break;
         }
         if (v4 == null) {
            throw new CustomEncryptionException("Error finding decryption method " + this.sourceFile + " in " + this.superName);
         }
         if (!JvmNameConstants.JAVA_LANG_STRING_DESCRIPTOR.equals(v4.getDescriptor())) {
            throw new CustomEncryptionException("Decryption method " + this.superName + "." + this.sourceFile + "() does not return String.");
         }
         return;
      }
      catch (com.preemptive.exception.DashOException var7) {
         throw new CustomEncryptionException("Error finding decryption class " + this.superName + ".", var7);
      }
      catch (CustomEncryptionException | DashOError var8) {
         throw var8;
      }
      catch (Exception var9) {
         throw new CustomEncryptionException("Error finding decryption method: ", var9);
      }
   }

   public LabeledText defineClass(String param1) throws InvocationTargetException, IllegalAccessException, DashOException {
        if (this.defineMethod == null) {
            throw new DashOException("Custom encryption method was not found.");
        }
        String[] v2 = (String[])this.defineMethod.invoke(null, param1);
        if (v2 == null) throw new DashOException("Custom encryption must return an array of 2 Strings [key, ciphertext].");
        if (v2.length == 2) return new LabeledText(v2[0], v2[1]);
        throw new DashOException("Custom encryption must return an array of 2 Strings [key, ciphertext].");
    }

    public boolean isInstrumented() {
        return this.instrumented;
    }

    public boolean isLoading() {
        return this.loading;
    }

    public void close() {
        this.instrumented = false;
    }

    @Override
    public int processStringConstants(InstructionBlockList param1, int param2, LogPrintStream param3) throws CustomEncryptionException {
        String v8;
        String v7;
        BytecodeInstruction v4 = param1.getEntry(param2);
        String v5 = v4.getStringConstant();
        try {
            LabeledText v6 = this.defineClass(v5);
            v7 = v6.getLabel();
            v8 = v6.getText();
        }
        catch (InvocationTargetException v6) {
            throw new CustomEncryptionException("Exception executing custom method", v6);
        }
        catch (DashOException v6) {
            throw new CustomEncryptionException("Unable to encrypt", v6);
        }
        catch (UnsatisfiedLinkError v6) {
            throw new CustomEncryptionException("Unable to find native library used by encryption method.", v6);
        }
        catch (IllegalAccessException v6) {
            throw new CustomEncryptionException("Unable to access encryption method.", v6);
        }
        if (v8 == null) {
            throw new CustomEncryptionException("The custom encryption method returned a null ciphertext when encrypting: '" + v5 + "'");
        }
        if (v8.isEmpty()) {
            this.logWarning(param3, "The custom encryption method returned a blank ciphertext when encrypting: '" + v5 + "'");
        }
        if (v7 == null) {
            throw new CustomEncryptionException("The custom encryption method returned a null key when encrypting: '" + v5 + "'");
        }
        if (v7.isEmpty()) {
            this.logWarning(param3, "The custom encryption method returned a blank key when encrypting: '" + v5 + "'");
        }
        param1.setEntry(param2++, BytecodeInstruction.create(19).withConstant(ConstantFactory.createTypeConstant(v7)));
        v4.setStringConstant(v8);
        int n = ++param2;
        param1.setEntry(n, BytecodeInstruction.create(184).withConstant(this.getPool()));
        this.loading = true;
        return ++param2;
    }

    public void setPool(ClassRepository param1) throws CustomEncryptionException {
        if (!this.instrumented) return;
        try {
            this.classModel = param1.findClass(this.superName);
            this.memberModel = this.classModel.findField(this.sourceFile, "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;");
            return;
        }
        catch (DashOException v2) {
            throw new CustomEncryptionException("Could not find decryption class.", v2);
        }
    }

    public BytecodeMethodModel getMember() {
        return this.memberModel;
    }

    public ClassInfo getClassModel() {
        return this.classModel;
    }

    public FieldItem getClassFile() {
        FieldItem v1 = new FieldItem(this.sourceFile, 5, -1, -1, -1, null);
        v1.setTypeName(new ClassName(this.superName));
        if (this.classModel != null && this.memberModel != null) {
            v1.setName(this.classModel.getPackageName() + "." + this.memberModel.getRenamedName());
            return v1;
        }
        v1.setName(this.superName + "." + this.sourceFile);
        return v1;
    }

    public boolean defineAndVerify(FieldItem param1, LogPrintStream param2) {
        block5: {
            block4: {
                if (param1 == null || param1.getAccessFlags() != 5) break block4;
                if (!this.isInstrumented()) {
                    param2.printMessage(new UnsupportedFormatException("The input map file uses a custom encryption which is no longer configured to be used."));
                    return false;
                }
                if (!param1.getTypeName().equals(this.superName) || !param1.getName().equals(this.sourceFile)) break block5;
            }
            return true;
        }
        param2.printMessage(new UnsupportedFormatException("The input map defines different custom encryption than what is currently configured."));
        return false;
    }

    private final void logWarning(LogPrintStream param1, String param2) {
        param1.printMessage(new UnsupportedFormatException("Custom Encryption: " + param2));
    }

    private final MethodrefConstant getPool() {
        if (this.classPool == null) {
            NameAndTypeConstant v1 = (NameAndTypeConstant)new NameAndTypeConstant(this.memberModel.getReturnType(), this.memberModel.getDescriptor()).canonicalize();
            this.classPool = (MethodrefConstant)new MethodrefConstant(this.classModel.getConstantPool(), v1).canonicalize();
        }
        return this.classPool;
    }

    private static URLClassLoader createClassLoader(File param0) throws MalformedURLException {
        if (classDirectory != null && classDirectory.equals(param0)) {
            return classLoader;
        }
        classLoader = new URLClassLoader(new URL[]{param0.toURI().toURL()}, ClassLoader.getSystemClassLoader());
        classDirectory = param0;
        return classLoader;
    }
}
