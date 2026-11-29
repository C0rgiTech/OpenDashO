package org.eclipse.jetty.io;

import java.nio.channels.Selector;

import com.preemptive.dasho.support.http.NetworkConnection;
import com.preemptive.dasho.support.concurrent.ShutdownRegistry;
import com.preemptive.dasho.support.io.StreamRedirector;
import java.io.Closeable;
import java.nio.channels.CancelledKeyException;
import java.nio.channels.SelectionKey;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;

public class SelectorRunner implements ShutdownRegistry.ShutdownTask {
    private final ManagedSelector this$0;
   private Set<SelectionKey> selectedKeys;
   private Iterator<SelectionKey> selectedKeyIterator;

   SelectorRunner(ManagedSelector param1) {
      this.this$0 = param1;
      this.selectedKeys = Collections.emptySet();
      this.selectedKeyIterator = Collections.emptyIterator();
   }

   @Override
   public Runnable getHook() {
      do {
         var v1 = this.processSelectedKeys();
         if (v1 != null) {
            return v1;
         }

         this.runUpdates();
         this.checkKeyStates();
      } while (this.select());

      return null;
   }

   private final void runUpdates() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.NullPointerException: Cannot read field "id" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.flow.FlattenStatementsHelper.getDirectNode(org.jetbrains.java.decompiler.modules.decompiler.stats.Statement)" is null
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:179)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.collectCatchVars(ExprProcessor.java:184)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:112)
      //   at org.jetbrains.java.decompiler.modules.decompiler.FinallyProcessor.getFinallyInformation(FinallyProcessor.java:135)
      //   at org.jetbrains.java.decompiler.modules.decompiler.FinallyProcessor.iterateGraph(FinallyProcessor.java:84)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:178)
      //
      // Bytecode:
      // 000: aload 0
      // 001: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 004: dup
      // 005: astore 1
      // 006: monitorenter
      // 007: goto 08c
      // 00a: goto 12b
      // 00d: aload 0
      // 00e: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 011: goto 01c
      // 014: bipush 0
      // 015: goto 02c
      // 018: aconst_null
      // 019: goto 040
      // 01c: goto 049
      // 01f: aload 0
      // 020: goto 023
      // 023: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 026: invokestatic org/eclipse/jetty/io/ManagedSelector.getSelector (Lorg/eclipse/jetty/io/ManagedSelector;)Ljava/nio/channels/Selector;
      // 029: goto 040
      // 02c: invokestatic org/eclipse/jetty/io/ManagedSelector.setSelecting (Lorg/eclipse/jetty/io/ManagedSelector;Z)Z
      // 02f: goto 032
      // 032: pop
      // 033: aload 0
      // 034: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 037: invokestatic org/eclipse/jetty/io/ManagedSelector.isSelecting (Lorg/eclipse/jetty/io/ManagedSelector;)Z
      // 03a: ifeq 01f
      // 03d: goto 018
      // 040: astore 1
      // 041: goto 044
      // 044: aload 3
      // 045: monitorexit
      // 046: goto 1ac
      // 049: invokestatic org/eclipse/jetty/io/ManagedSelector.getUpdates (Lorg/eclipse/jetty/io/ManagedSelector;)Ljava/util/Deque;
      // 04c: goto 04f
      // 04f: invokeinterface java/util/Deque.size ()I 1
      // 054: istore 2
      // 055: aload 0
      // 056: goto 05d
      // 059: bipush 1
      // 05a: goto 02c
      // 05d: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 060: iload 2
      // 061: ifne 014
      // 064: goto 059
      // 067: invokestatic org/eclipse/jetty/io/ManagedSelector.getLogger ()Lcom/preemptive/dasho/support/logging/Logger;
      // 06a: invokeinterface com/preemptive/dasho/support/logging/Logger.isDebugEnabled ()Z 1
      // 06f: ifeq 0f9
      // 072: invokestatic org/eclipse/jetty/io/ManagedSelector.getLogger ()Lcom/preemptive/dasho/support/logging/Logger;
      // 075: ldc "updateable {}"
      // 077: aload 0
      // 078: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 07b: invokestatic org/eclipse/jetty/io/ManagedSelector.getUpdateable (Lorg/eclipse/jetty/io/ManagedSelector;)Ljava/util/Deque;
      // 07e: invokeinterface java/util/Deque.size ()I 1
      // 083: i2l
      // 084: invokeinterface com/preemptive/dasho/support/logging/Logger.debugElapsed (Ljava/lang/String;J)V 4
      // 089: goto 0f9
      // 08c: aload 0
      // 08d: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 090: goto 0a0
      // 093: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 096: goto 099
      // 099: dup
      // 09a: invokestatic org/eclipse/jetty/io/ManagedSelector.getUpdateable (Lorg/eclipse/jetty/io/ManagedSelector;)Ljava/util/Deque;
      // 09d: goto 0a6
      // 0a0: goto 0a3
      // 0a3: goto 0b1
      // 0a6: invokestatic org/eclipse/jetty/io/ManagedSelector.setUpdates (Lorg/eclipse/jetty/io/ManagedSelector;Ljava/util/Deque;)Ljava/util/Deque;
      // 0a9: goto 0ac
      // 0ac: pop
      // 0ad: aload 0
      // 0ae: goto 0bc
      // 0b1: invokestatic org/eclipse/jetty/io/ManagedSelector.getUpdates (Lorg/eclipse/jetty/io/ManagedSelector;)Ljava/util/Deque;
      // 0b4: goto 0b7
      // 0b7: astore 2
      // 0b8: aload 0
      // 0b9: goto 093
      // 0bc: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 0bf: goto 0c2
      // 0c2: aload 2
      // 0c3: invokestatic org/eclipse/jetty/io/ManagedSelector.setUpdateable (Lorg/eclipse/jetty/io/ManagedSelector;Ljava/util/Deque;)Ljava/util/Deque;
      // 0c6: pop
      // 0c7: aload 1
      // 0c8: monitorexit
      // 0c9: goto 14b
      // 0cc: monitorenter
      // 0cd: goto 00d
      // 0d0: aload 1
      // 0d1: ifnull 15a
      // 0d4: invokestatic org/eclipse/jetty/io/ManagedSelector.getLogger ()Lcom/preemptive/dasho/support/logging/Logger;
      // 0d7: invokeinterface com/preemptive/dasho/support/logging/Logger.isDebugEnabled ()Z 1
      // 0dc: ifeq 0f1
      // 0df: invokestatic org/eclipse/jetty/io/ManagedSelector.getLogger ()Lcom/preemptive/dasho/support/logging/Logger;
      // 0e2: ldc "wakeup on updates {}"
      // 0e4: bipush 1
      // 0e5: anewarray 4
      // 0e8: dup
      // 0e9: bipush 0
      // 0ea: aload 0
      // 0eb: aastore
      // 0ec: invokeinterface com/preemptive/dasho/support/logging/Logger.debug (Ljava/lang/String;[Ljava/lang/Object;)V 3
      // 0f1: aload 1
      // 0f2: invokevirtual java/nio/channels/Selector.wakeup ()Ljava/nio/channels/Selector;
      // 0f5: pop
      // 0f6: goto 15a
      // 0f9: aload 0
      // 0fa: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 0fd: invokestatic org/eclipse/jetty/io/ManagedSelector.getUpdateable (Lorg/eclipse/jetty/io/ManagedSelector;)Ljava/util/Deque;
      // 100: invokeinterface java/util/Deque.iterator ()Ljava/util/Iterator; 1
      // 105: astore 1
      // 106: goto 12b
      // 109: goto 00a
      // 10c: astore 4
      // 10e: goto 111
      // 111: aload 3
      // 112: monitorexit
      // 113: goto 157
      // 116: aload 0
      // 117: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 11a: invokestatic org/eclipse/jetty/io/ManagedSelector.getUpdateable (Lorg/eclipse/jetty/io/ManagedSelector;)Ljava/util/Deque;
      // 11d: invokeinterface java/util/Deque.clear ()V 1
      // 122: aload 0
      // 123: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 126: dup
      // 127: astore 3
      // 128: goto 0cc
      // 12b: aload 1
      // 12c: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 131: ifeq 116
      // 134: aload 1
      // 135: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 13a: checkcast org/eclipse/jetty/io/SelectorUpdate
      // 13d: astore 2
      // 13e: aload 0
      // 13f: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 142: invokestatic org/eclipse/jetty/io/ManagedSelector.getSelector (Lorg/eclipse/jetty/io/ManagedSelector;)Ljava/nio/channels/Selector;
      // 145: ifnonnull 16a
      // 148: goto 116
      // 14b: goto 067
      // 14e: astore 3
      // 14f: goto 152
      // 152: aload 1
      // 153: monitorexit
      // 154: goto 168
      // 157: aload 4
      // 159: athrow
      // 15a: return
      // 15b: astore 3
      // 15c: invokestatic org/eclipse/jetty/io/ManagedSelector.getLogger ()Lcom/preemptive/dasho/support/logging/Logger;
      // 15f: aload 3
      // 160: invokeinterface com/preemptive/dasho/support/logging/Logger.debug (Ljava/lang/Throwable;)V 2
      // 165: goto 00a
      // 168: aload 3
      // 169: athrow
      // 16a: invokestatic org/eclipse/jetty/io/ManagedSelector.getLogger ()Lcom/preemptive/dasho/support/logging/Logger;
      // 16d: invokeinterface com/preemptive/dasho/support/logging/Logger.isDebugEnabled ()Z 1
      // 172: ifeq 17e
      // 175: goto 191
      // 178: goto 17b
      // 17b: goto 199
      // 17e: aload 2
      // 17f: goto 182
      // 182: aload 0
      // 183: getfield org/eclipse/jetty/io/SelectorRunner.this$0 Lorg/eclipse/jetty/io/ManagedSelector;
      // 186: invokestatic org/eclipse/jetty/io/ManagedSelector.getSelector (Lorg/eclipse/jetty/io/ManagedSelector;)Ljava/nio/channels/Selector;
      // 189: invokeinterface org/eclipse/jetty/io/SelectorUpdate.update (Ljava/nio/channels/Selector;)V 2
      // 18e: goto 109
      // 191: invokestatic org/eclipse/jetty/io/ManagedSelector.getLogger ()Lcom/preemptive/dasho/support/logging/Logger;
      // 194: ldc "update {}"
      // 196: goto 178
      // 199: bipush 1
      // 19a: anewarray 4
      // 19d: dup
      // 19e: bipush 0
      // 19f: goto 1a2
      // 1a2: aload 2
      // 1a3: aastore
      // 1a4: invokeinterface com/preemptive/dasho/support/logging/Logger.debug (Ljava/lang/String;[Ljava/lang/Object;)V 3
      // 1a9: goto 17e
      // 1ac: invokestatic org/eclipse/jetty/io/ManagedSelector.getLogger ()Lcom/preemptive/dasho/support/logging/Logger;
      // 1af: invokeinterface com/preemptive/dasho/support/logging/Logger.isDebugEnabled ()Z 1
      // 1b4: ifeq 0d0
      // 1b7: invokestatic org/eclipse/jetty/io/ManagedSelector.getLogger ()Lcom/preemptive/dasho/support/logging/Logger;
      // 1ba: ldc "updates {}"
      // 1bc: iload 2
      // 1bd: i2l
      // 1be: invokeinterface com/preemptive/dasho/support/logging/Logger.debugElapsed (Ljava/lang/String;J)V 4
      // 1c3: goto 0d0
   }

   private final boolean select() {
      Selector v1 = ManagedSelector.getSelector(this.this$0);
      if (v1 == null) {
         return false;
      }
      if (ManagedSelector.getLogger().isDebugEnabled()) {
         ManagedSelector.getLogger().debug("Selector {} waiting with {} keys", v1, v1.keys().size());
      }
      int v2;
      try {
         v2 = this.this$0.doSelect(v1);
      }
      catch (Throwable v5) {
         if (ManagedSelector.getLogger().isDebugEnabled()) {
            ManagedSelector.getLogger().debug2(v5.toString(), new Object[0]);
            ManagedSelector.getLogger().debugThrowable(v5);
         }
         if (this.this$0.isRunning()) {
            ManagedSelector.getLogger().warnWithError("Fatal select() failure", v5);
            this.this$0.onFatalSelectFailure(v5);
         }
         StreamRedirector.closeQuietly(ManagedSelector.getSelector(this.this$0));
         ManagedSelector.setSelector(this.this$0, null);
         return false;
      }
      Set<SelectionKey> v3 = v1.selectedKeys();
      int v4 = v3.size();
      synchronized (ManagedSelector.getUpdates(this.this$0)) {
         ManagedSelector.setSelecting(this.this$0, false);
      }
      this.selectedKeys = v3;
      this.selectedKeyIterator = v4 > 0 ? v3.iterator() : Collections.<SelectionKey>emptyIterator();
      if (ManagedSelector.getLogger().isDebugEnabled()) {
         ManagedSelector.getLogger().debug("Selector {} woken up from select, {}/{}/{} selected", v1, v2, v4, v1.keys().size());
      }
      return true;
   }

   private final Runnable processSelectedKeys() {
      while (this.selectedKeyIterator.hasNext()) {
         var v1 = this.selectedKeyIterator.next();
         var v2 = v1.attachment();
         var v3 = v1.channel();
         if (!v1.isValid()) {
            if (ManagedSelector.getLogger().isDebugEnabled()) {
               ManagedSelector.getLogger().debug("Selector loop ignoring invalid key for channel {}", v3);
            }

            StreamRedirector.closeQuietly((Closeable)(v2 instanceof NetworkConnection ? (NetworkConnection)v2 : v3));
         } else {
            if (ManagedSelector.getLogger().isDebugEnabled()) {
               ManagedSelector.getLogger().debug("selected {} {} {} ", ManagedSelector.getReadyOps(v1), v1, v2);
            }

            try {
               if (v2 instanceof Selectable) {
                  var v4 = ((Selectable)v2).onSelected();
                  if (v4 != null) {
                     return v4;
                  }
               } else {
                  if (!v1.isConnectable()) {
                     throw new IllegalStateException(
                        "key=" + v1 + ", att=" + v2 + ", iOps=" + ManagedSelector.getInterestOps(v1) + ", rOps=" + ManagedSelector.getReadyOps(v1)
                     );
                  }

                  ManagedSelector.access$processConnect(this.this$0, v1, (ConnectUpdate)v2);
               }
            } catch (CancelledKeyException var5) {
               if (ManagedSelector.getLogger().isDebugEnabled()) {
                  ManagedSelector.getLogger().debug("Ignoring cancelled key for channel {}", v3);
               }

               StreamRedirector.closeQuietly((Closeable)(v2 instanceof NetworkConnection ? (NetworkConnection)v2 : v3));
            } catch (Throwable var6) {
               ManagedSelector.getLogger().debug2("Could not process key for channel {}", v3, var6);
               StreamRedirector.closeQuietly((Closeable)(v2 instanceof NetworkConnection ? (NetworkConnection)v2 : v3));
            }
         }
      }

      return null;
   }

   private final void checkKeyStates() {
      for (SelectionKey v2 : this.selectedKeys) {
         var v3 = v2.attachment();
         if (v3 instanceof Selectable) {
            ((Selectable)v3).checkKeyState();
         }
      }

      this.selectedKeys.clear();
   }

   @Override
   public String toString() {
      return String.format("%s@%x", this.getClass().getSimpleName(), this.hashCode());
   }
}
