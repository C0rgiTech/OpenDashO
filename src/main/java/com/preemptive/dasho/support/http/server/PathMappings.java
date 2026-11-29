package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.collections.DexConstantPool;
import com.preemptive.dasho.support.collections.HeaderMap;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.io.MappedResource2;
import com.preemptive.dasho.project.rules.PathMatchMode;
import com.preemptive.dasho.support.io.PathSpec;
import com.preemptive.dasho.support.io.PathSpec2;
import java.io.IOException;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.Dumpable;

@ManagedObject(value="Path Mappings")
public class PathMappings<E>
implements Iterable<MappedResource<E>>,
Dumpable {
    private static final Logger logger = ResourceLoader.getLogger(PathMappings.class);
    private final Set<MappedResource<E>> resourceMappings = new TreeSet<MappedResource<E>>(Comparator.comparing(MappedResource<E>::getPathSpec));
    private boolean sorted = true;
    private HeaderMap<MappedResource<E>> servletDefaults = new DexConstantPool<MappedResource<E>>(false);
    private boolean welcomeEnabled = true;
    private HeaderMap<MappedResource<E>> filterDefaults = new DexConstantPool<MappedResource<E>>(false);
    private boolean caseSensitive = true;
    private HeaderMap<MappedResource<E>> defaultServletHolder = new DexConstantPool<MappedResource<E>>(false);

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        Dumpable.dump(param1, param2, this.toString(), this.resourceMappings);
    }

    public int size() {
        return this.resourceMappings.size();
    }

    public void clear() {
        this.resourceMappings.clear();
        this.filterDefaults.clear();
        this.defaultServletHolder.clear();
    }

   public MappedResource2<E> getMatch(String param1) {
      PathMatchMode v2 = null;
      boolean v3 = false;

      for (MappedResource<E> v5 : this.resourceMappings) {
         var v6 = v5.getPathSpec().getGroup();
         if (v6 != v2 || !v3) {
            if (v6 != v2) {
               v3 = false;
               switch (v6) {
                  case EXACT:
                     if (!this.sorted) {
                        break;
                     }

                     int var11 = param1.length();

                     while (var11 >= 0) {
                        int var17 = var11;
                        var11 += -1;
                        var var13 = this.servletDefaults.getSubsequence(param1, 0, var17);
                        if (var13 != null) {
                           var var15 = var13.getPathSpec().match(param1);
                           if (var15 != null) {
                              return new MappedResource2<>((E)var13.getResource(), var13.getPathSpec(), var15);
                           }
                        }
                     }

                     v3 = true;
                     break;
                  case PREFIX_GLOB:
                     if (!this.welcomeEnabled) {
                        break;
                     }

                     int var10 = param1.length();

                     while (var10 >= 0) {
                        int var10003 = var10;
                        var10 += -1;
                        var var12 = this.filterDefaults.getSubsequence(param1, 0, var10003);
                        if (var12 != null) {
                           var var14 = var12.getPathSpec().match(param1);
                           if (var14 != null) {
                              return new MappedResource2<>((E)var12.getResource(), var12.getPathSpec(), var14);
                           }
                        }
                     }

                     v3 = true;
                     break;
                  case SUFFIX_GLOB:
                     if (this.caseSensitive) {
                        int v7 = 0;

                        while ((v7 = param1.indexOf(46, v7 + 1)) > 0) {
                           var v8 = this.defaultServletHolder.getSubstring(param1, v7 + 1, param1.length() - v7 - 1);
                           if (v8 != null) {
                              var v9 = v8.getPathSpec().match(param1);
                              if (v9 != null) {
                                 return new MappedResource2<>((E)v8.getResource(), v8.getPathSpec(), v9);
                              }
                           }
                        }

                        v3 = true;
                     }
               }
            }

            var var16 = v5.getPathSpec().match(param1);
            if (var16 != null) {
               return new MappedResource2<>((E)v5.getResource(), v5.getPathSpec(), var16);
            }

            v2 = v6;
         }
      }

      return null;
   }

    @Override
    public Iterator<MappedResource<E>> iterator() {
        return this.resourceMappings.iterator();
    }

   public boolean addMapping(PathSpec2 param1, E param2) {
      var v3 = new MappedResource<>(param1, param2);
      boolean v4 = this.resourceMappings.add(v3);
      if (logger.isDebugEnabled()) {
         logger.debug("{} {} to {}", v4 ? "Added" : "Ignored", v3, this);
      }

      if (v4) {
         switch (param1.getGroup()) {
            case EXACT:
               if (param1 instanceof PathSpec) {
                  var var7 = param1.getDeclaration();

                  while (var7 != null && !this.servletDefaults.put(var7, v3)) {
                     this.servletDefaults = new DexConstantPool<>((DexConstantPool<MappedResource<E>>)this.servletDefaults, 1.5);
                  }
               } else {
                  this.sorted = false;
               }
               break;
            case PREFIX_GLOB:
               if (param1 instanceof PathSpec) {
                  var var6 = param1.getPrefix();

                  while (var6 != null && !this.filterDefaults.put(var6, v3)) {
                     this.filterDefaults = new DexConstantPool<>((DexConstantPool<MappedResource<E>>)this.filterDefaults, 1.5);
                  }
               } else {
                  this.welcomeEnabled = false;
               }
               break;
            case SUFFIX_GLOB:
               if (param1 instanceof PathSpec) {
                  var v5 = param1.getSuffix();

                  while (v5 != null && !this.defaultServletHolder.put(v5, v3)) {
                     this.defaultServletHolder = new DexConstantPool<>((DexConstantPool<MappedResource<E>>)this.filterDefaults, 1.5);
                  }
               } else {
                  this.caseSensitive = false;
               }
         }
      }

      return v4;
   }

   public boolean removeMapping(PathSpec2 param1) {
      var v2 = this.resourceMappings.iterator();
      boolean v3 = false;

      while (v2.hasNext()) {
         if (((MappedResource)v2.next()).getPathSpec().equals(param1)) {
            v3 = true;
            v2.remove();
            break;
         }
      }

      if (logger.isDebugEnabled()) {
         logger.debug("{} {} to {}", v3 ? "Removed" : "Ignored", param1, this);
      }

      if (v3) {
         switch (param1.getGroup()) {
            case EXACT:
               var v4 = param1.getDeclaration();
               if (v4 != null) {
                  this.servletDefaults.getField(v4);
                  this.sorted = this.containsMapping(PathMatchMode.EXACT);
               }
               break;
            case PREFIX_GLOB:
               var v5 = param1.getPrefix();
               if (v5 != null) {
                  this.filterDefaults.getField(v5);
                  this.welcomeEnabled = this.containsMapping(PathMatchMode.PREFIX_GLOB);
               }
               break;
            case SUFFIX_GLOB:
               var v6 = param1.getSuffix();
               if (v6 != null) {
                  this.defaultServletHolder.getField(v6);
                  this.caseSensitive = this.containsMapping(PathMatchMode.SUFFIX_GLOB);
               }
         }
      }

      return v3;
   }

    private final boolean containsMapping(PathMatchMode param12) {
        return this.resourceMappings.stream().filter(param1 -> {
            if (param1.getPathSpec().getGroup() != param12) return false;
            return true;
        }).allMatch(param0 -> param0.getPathSpec() instanceof PathSpec);
    }

    public String toString() {
        return String.format("%s[size=%d]", this.getClass().getSimpleName(), this.resourceMappings.size());
    }
}
