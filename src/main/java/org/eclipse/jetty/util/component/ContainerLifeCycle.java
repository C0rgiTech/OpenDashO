package org.eclipse.jetty.util.component;

import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MultipleExceptionsException;
import com.preemptive.dasho.ResourceLoader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.annotation.ManagedOperation;
import org.eclipse.jetty.util.component.AbstractLifeCycle;
import org.eclipse.jetty.util.component.Bean;
import org.eclipse.jetty.util.component.Container;
import org.eclipse.jetty.util.component.Destroyable;
import org.eclipse.jetty.util.component.Dumpable;
import org.eclipse.jetty.util.component.InheritedListener;
import org.eclipse.jetty.util.component.LifeCycle;
import org.eclipse.jetty.util.component.Listener;
import org.eclipse.jetty.util.component.ManagedState;

@ManagedObject(value="Implementation of Container and LifeCycle")
public class ContainerLifeCycle
extends AbstractLifeCycle
implements Container,
Destroyable,
Dumpable.DumpableContainer {
    private static final Logger LOG = ResourceLoader.getLogger(ContainerLifeCycle.class);
    private final List<Bean> _beans = new CopyOnWriteArrayList<Bean>();
    private final List<org.eclipse.jetty.util.component.Listener> _listeners = new CopyOnWriteArrayList<org.eclipse.jetty.util.component.Listener>();
    private boolean _doStarted;
    private boolean _destroyed;

    @Override
   public void doStart() throws Exception {
      if (this._destroyed) {
         throw new IllegalStateException("Destroyed container cannot be restarted");
      } else {
         this._doStarted = true;

         try {
            for (Bean var10 : this._beans) {
               if (Bean.access$000(var10) instanceof LifeCycle) {
                  var var11 = (LifeCycle)Bean.access$000(var10);
                  switch (Bean.access$100(var10)) {
                     case MANAGED:
                        if (var11.isStopped() || var11.isFailed()) {
                           this.addManagedLifeCycle(var11);
                        }
                        break;
                     case AUTO:
                        if (var11.isStopped()) {
                           this.manageBean(var10);
                           this.addManagedLifeCycle(var11);
                        } else {
                           this.unmanageBean(var10);
                        }
                  }
               }
            }

            super.doStart();
         } catch (Throwable var8) {
            var v1 = var8;
            var v2 = new ArrayList<>(this._beans);
            Collections.reverse(v2);

            for (Bean v4 : v2) {
               if (Bean.access$000(v4) instanceof LifeCycle && Bean.access$100(v4) == ManagedState.MANAGED) {
                  var v5 = (LifeCycle)Bean.access$000(v4);
                  if (v5.isRunning()) {
                     try {
                        this.removeManagedLifeCycle(v5);
                     } catch (Throwable var7) {
                        if (var7 != v1) {
                           v1.addSuppressed(var7);
                        }
                     }
                  }
               }
            }

            if (v1 instanceof Error) {
               throw (Error)v1;
            }
            throw (Exception)v1;
         }
      }
   }

    public void addManagedLifeCycle(LifeCycle param1) throws Exception {
        param1.start();
    }

    public void removeManagedLifeCycle(LifeCycle param1) throws Exception {
        param1.stop();
    }

    @Override
    public void doStop22() throws Exception {
        this._doStarted = false;
        super.doStop22();
        ArrayList<Bean> v1 = new ArrayList<Bean>(this._beans);
        Collections.reverse(v1);
        MultipleExceptionsException v2 = new MultipleExceptionsException();
        Iterator v3 = v1.iterator();
        while (true) {
            if (!v3.hasNext()) {
                v2.printAll();
                return;
            }
            Bean v4 = (Bean)v3.next();
            if (Bean.access$100(v4) != ManagedState.MANAGED || !(Bean.access$000(v4) instanceof LifeCycle)) continue;
            LifeCycle v5 = (LifeCycle)Bean.access$000(v4);
            try {
                this.removeManagedLifeCycle(v5);
            }
            catch (Throwable v6) {
                v2.addCause(v6);
                continue;
            }
            break;
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void destroy() {
        this._destroyed = true;
        ArrayList<Bean> v1 = new ArrayList<Bean>(this._beans);
        Collections.reverse(v1);
        for (Bean v3 : v1) {
            if (!(Bean.access$000(v3) instanceof Destroyable) || Bean.access$100(v3) != ManagedState.MANAGED && Bean.access$100(v3) != ManagedState.POJO) continue;
            Destroyable v4 = (Destroyable)Bean.access$000(v3);
            v4.destroy();
        }
        this._beans.clear();
    }

    public boolean containsBean(Object param1) {
        Bean v3;
        Iterator<Bean> v2 = this._beans.iterator();
        do {
            if (v2.hasNext()) continue;
            return false;
        } while (Bean.access$000(v3 = v2.next()) != param1);
        return true;
    }

    @Override
    public boolean isManaged(Object param1) {
        Bean v3;
        Iterator<Bean> v2 = this._beans.iterator();
        do {
            if (v2.hasNext()) continue;
            return false;
        } while (Bean.access$000(v3 = v2.next()) != param1);
        return v3.isManaged();
    }

    public boolean isAuto(Object param1) {
        Bean v3;
        Iterator<Bean> v2 = this._beans.iterator();
        do {
            if (!v2.hasNext()) return false;
        } while (Bean.access$000(v3 = v2.next()) != param1);
        if (Bean.access$100(v3) != ManagedState.AUTO) return false;
        return true;
    }

    public boolean isUnmanaged(Object param1) {
        Bean v3;
        Iterator<Bean> v2 = this._beans.iterator();
        do {
            if (!v2.hasNext()) return false;
        } while (Bean.access$000(v3 = v2.next()) != param1);
        if (Bean.access$100(v3) != ManagedState.UNMANAGED) return false;
        return true;
    }

    @Override
    public boolean addBean(Object param1) {
        if (!(param1 instanceof LifeCycle)) {
            return this.addBeanWithState(param1, ManagedState.POJO);
        }
        LifeCycle v2 = (LifeCycle)param1;
        return this.addBeanWithState(param1, v2.isRunning() ? ManagedState.UNMANAGED : ManagedState.AUTO);
    }

    public boolean addBean(Object param1, boolean param2) {
        ManagedState managedState;
        if (param1 instanceof LifeCycle) {
            ManagedState managedState2;
            if (param2) {
                managedState2 = ManagedState.MANAGED;
                return this.addBeanWithState(param1, managedState2);
            }
            managedState2 = ManagedState.UNMANAGED;
            return this.addBeanWithState(param1, managedState2);
        }
        if (!param2) {
            managedState = ManagedState.UNMANAGED;
            return this.addBeanWithState(param1, managedState);
        }
        managedState = ManagedState.POJO;
        return this.addBeanWithState(param1, managedState);
    }

   private final boolean addBeanWithState(Object param1, ManagedState param2) {
      if (param1 != null && !this.containsBean(param1)) {
         var v3 = new Bean(param1);
         if (param1 instanceof org.eclipse.jetty.util.component.Listener) {
            this.addEventListener((org.eclipse.jetty.util.component.Listener)param1);
         }

         this._beans.add(v3);

         for (org.eclipse.jetty.util.component.Listener v5 : this._listeners) {
            v5.beanAdded(this, param1);
         }

         try {
            switch (param2) {
               case MANAGED:
                  this.manageBean(v3);
                  if (this.isStarting() && this._doStarted) {
                     var var9 = (LifeCycle)param1;
                     if (!var9.isRunning()) {
                        this.addManagedLifeCycle(var9);
                     }
                  }
                  break;
               case AUTO:
                  if (param1 instanceof LifeCycle) {
                     var var8 = (LifeCycle)param1;
                     if (this.isStarting()) {
                        if (var8.isRunning()) {
                           this.unmanageBean(v3);
                        } else if (this._doStarted) {
                           this.manageBean(v3);
                           this.addManagedLifeCycle(var8);
                        } else {
                           Bean.access$200(v3, ManagedState.AUTO);
                        }
                     } else if (this.isStarted()) {
                        this.unmanageBean(v3);
                     } else {
                        Bean.access$200(v3, ManagedState.AUTO);
                     }
                  } else {
                     Bean.access$200(v3, ManagedState.POJO);
                  }
                  break;
               case UNMANAGED:
                  this.unmanageBean(v3);
                  break;
               case POJO:
                  Bean.access$200(v3, ManagedState.POJO);
            }
         } catch (Error | RuntimeException var6) {
            throw var6;
         } catch (Exception var7) {
            throw new RuntimeException(var7);
         }

         if (LOG.isDebugEnabled()) {
            LOG.debug("{} added {}", this, v3);
         }

         return true;
      } else {
         return false;
      }
   }
    public void addManaged(LifeCycle param1) {
        this.addBean(param1, true);
        try {
            if (!this.isRunning()) return;
            if (param1.isRunning()) return;
            this.addManagedLifeCycle(param1);
            return;
        }
        catch (Error | RuntimeException v2) {
            throw v2;
        }
        catch (Exception v2) {
            throw new RuntimeException(v2);
        }
    }

    public void addEventListener(org.eclipse.jetty.util.component.Listener param1) {
        if (this._listeners.contains(param1)) {
            return;
        }
        this._listeners.add(param1);
        for (Bean v3 : this._beans) {
            param1.beanAdded(this, Bean.access$000(v3));
            if (!(param1 instanceof InheritedListener) || !v3.isManaged() || !(Bean.access$000(v3) instanceof Container)) continue;
            if (Bean.access$000(v3) instanceof ContainerLifeCycle) {
                ((ContainerLifeCycle)Bean.access$000(v3)).addBean(param1, false);
                continue;
            }
            ((Container)Bean.access$000(v3)).addBean(param1);
        }
    }

    public void manage(Object param1) {
        Bean v3;
        Iterator<Bean> v2 = this._beans.iterator();
        do {
            if (v2.hasNext()) continue;
            throw new IllegalArgumentException("Unknown bean " + param1);
        } while (Bean.access$000(v3 = v2.next()) != param1);
        this.manageBean(v3);
    }

   private final void manageBean(Bean param1) {
      if (Bean.access$100(param1) != ManagedState.MANAGED) {
         Bean.access$200(param1, ManagedState.MANAGED);
         if (Bean.access$000(param1) instanceof Container) {
            for (Object v3 : this._listeners) {
               if (v3 instanceof InheritedListener) {
                  if (Bean.access$000(param1) instanceof ContainerLifeCycle) {
                     ((ContainerLifeCycle)Bean.access$000(param1)).addBean(v3, false);
                  } else {
                     ((Container)Bean.access$000(param1)).addBean(v3);
                  }
               }
            }
         }

         if (Bean.access$000(param1) instanceof AbstractLifeCycle) {
            ((AbstractLifeCycle)Bean.access$000(param1)).setStopTimeout(this.getStopTimeout());
         }
      }
   }

    public void unmanage(Object param1) {
        for (Bean v3 : this._beans) {
            if (Bean.access$000(v3) != param1) continue;
            this.unmanageBean(v3);
            return;
        }
        throw new IllegalArgumentException("Unknown bean " + param1);
    }

    private final void unmanageBean(Bean param1) {
        if (Bean.access$100(param1) == ManagedState.UNMANAGED) return;
        if (Bean.access$100(param1) == ManagedState.MANAGED && Bean.access$000(param1) instanceof Container) {
            for (org.eclipse.jetty.util.component.Listener v3 : this._listeners) {
                if (!(v3 instanceof InheritedListener)) continue;
                ((Container)Bean.access$000(param1)).removeBean(v3);
            }
        }
        Bean.access$200(param1, ManagedState.UNMANAGED);
    }

    @Override
    public Collection<Object> getBeans() {
        return this.getBeans(Object.class);
    }

    public <T> Collection<T> getBeans(Class<T> param1) {
        List list;
        ArrayList<T> v2 = null;
        for (Bean v4 : this._beans) {
            if (!param1.isInstance(Bean.access$000(v4))) continue;
            if (v2 == null) {
                v2 = new ArrayList<T>();
            }
            v2.add(param1.cast(Bean.access$000(v4)));
        }
        if (v2 != null) {
            list = v2;
            return list;
        }
        list = Collections.emptyList();
        return list;
    }

    @Override
    public <T> T getBean(Class<T> param1) {
        Bean v3;
        Iterator<Bean> v2 = this._beans.iterator();
        do {
            if (v2.hasNext()) continue;
            return null;
        } while (!param1.isInstance(Bean.access$000(v3 = v2.next())));
        return param1.cast(Bean.access$000(v3));
    }

    public void removeBeans() {
        ArrayList<Bean> v1 = new ArrayList<Bean>(this._beans);
        for (Bean v3 : v1) {
            this.doRemoveBean(v3);
        }
    }

    private final Bean findBean(Object param1) {
        Bean v3;
        Iterator<Bean> v2 = this._beans.iterator();
        do {
            if (v2.hasNext()) continue;
            return null;
        } while (Bean.access$000(v3 = v2.next()) != param1);
        return v3;
    }

    @Override
    public boolean removeBean(Object param1) {
        Bean v2 = this.findBean(param1);
        if (v2 == null) return false;
        if (!this.doRemoveBean(v2)) return false;
        return true;
    }

    private final boolean doRemoveBean(Bean param1) {
        if (!this._beans.remove(param1)) return false;
        boolean v2 = param1.isManaged();
        this.unmanageBean(param1);
        for (org.eclipse.jetty.util.component.Listener v4 : this._listeners) {
            v4.beanRemoved(this, Bean.access$000(param1));
        }
        if (Bean.access$000(param1) instanceof org.eclipse.jetty.util.component.Listener) {
            this.removeEventListener((org.eclipse.jetty.util.component.Listener)Bean.access$000(param1));
        }
        if (!v2) return true;
        if (!(Bean.access$000(param1) instanceof LifeCycle)) return true;
        try {
            this.removeManagedLifeCycle((LifeCycle)Bean.access$000(param1));
            return true;
        }
        catch (Error | RuntimeException v3) {
            throw v3;
        }
        catch (Exception v3) {
            throw new RuntimeException(v3);
        }
    }

    public void removeEventListener(org.eclipse.jetty.util.component.Listener param1) {
        if (this._listeners.remove(param1)) {
            for (Bean v3 : this._beans) {
                param1.beanRemoved(this, Bean.access$000(v3));
                if (!(param1 instanceof InheritedListener) || !v3.isManaged() || !(Bean.access$000(v3) instanceof Container)) continue;
                ((Container)Bean.access$000(v3)).removeBean(param1);
            }
        }
    }

    @Override
    public void setStopTimeout(long param1) {
        super.setStopTimeout(param1);
        Iterator<Bean> v3 = this._beans.iterator();
        while (v3.hasNext()) {
            Bean v4 = v3.next();
            if (!v4.isManaged() || !(Bean.access$000(v4) instanceof AbstractLifeCycle)) continue;
            ((AbstractLifeCycle)Bean.access$000(v4)).setStopTimeout(param1);
        }
        return;
    }

    @ManagedOperation(description="Dump the object to stderr")
    public void dump() {
        try {
            this.dump(System.err, "");
            System.err.println("key: +- bean, += managed, +~ unmanaged, +? auto, +: iterable, +] array, +@ map, +> undefined");
            return;
        }
        catch (IOException v1) {
            LOG.debug(v1);
            return;
        }
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        this.dumpObjects(param1, param2, new Object[0]);
    }

    public void dumpObjects(Appendable param1, String param2, Object ... param3) throws IOException {
        Dumpable.dump(param1, param2, this, param3);
    }

    public void updateBean(Object param1, Object param2) {
        if (param2 != param1) {
            if (param1 != null) {
                this.removeBean(param1);
            }
            if (param2 != null) {
                this.addBean(param2);
            }
        }
    }

    public void updateBean(Object param1, Object param2, boolean param3) {
        if (param2 != param1) {
            if (param1 != null) {
                this.removeBean(param1);
            }
            if (param2 != null) {
                this.addBean(param2, param3);
            }
        }
    }

   public void updateBeans(Object[] param1, Object[] param2) {
      if (param1 != null) {
         label59:
         for (Object v5 : param1) {
            if (param2 != null) {
               for (Object v8 : param2) {
                  if (v5 == v8) {
                     continue label59;
                  }
               }
            }

            this.removeBean(v5);
         }
      }

      if (param2 != null) {
         label41:
         for (Object var11 : param2) {
            if (param1 != null) {
               for (Object var14 : param1) {
                  if (var14 == var11) {
                     continue label41;
                  }
               }
            }

            this.addBean(var11);
         }
      }
   }
}

