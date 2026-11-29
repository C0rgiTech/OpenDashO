package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.project.rules.PropertyMap;
import com.preemptive.dasho.support.reflect.TypeNameHelper;
import java.io.IOException;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.servlet.DispatcherType;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.Dumpable;

@ManagedObject(value="Filter Mappings")
public class FilterMapping
implements Dumpable {
    private int dispatchers = 0;
    private String filterName;
    private transient FilterHolder filterHolder;
    private String[] pathSpecs;
    private String[] servletNames;

    public static int getDispatcherBit(DispatcherType param0) {
        switch (param0.ordinal()) {
            case 1: {
                return 1;
            }
            case 5: {
                return 8;
            }
            case 4: {
                return 4;
            }
            case 3: {
                return 2;
            }
            default: {
                throw new IllegalArgumentException(param0.toString());
            }
            case 2:
        }
        return 16;
    }

    public final boolean matchesPathSpec(String param1, int param2) {
        int v3 = 0;
        boolean bl = true;
        do {
            block3: {
                block4: {
                    block2: {
                        if (!bl || (bl = false)) break block2;
                        if (!this.hasDispatcher(param2)) break block3;
                        v3 = 0;
                        if (true) break block4;
                    }
                    ++v3;
                }
                if (v3 < this.pathSpecs.length) continue;
            }
            return false;
        } while (this.pathSpecs[v3] == null || !PropertyMap.matchesProperty(this.pathSpecs[v3], param1, true));
        return true;
    }

    public final boolean hasDispatcher(int param1) {
        boolean bl;
        block3: {
            block0: {
                block2: {
                    block1: {
                        if (this.dispatchers != 0) break block0;
                        if (param1 != 1 && (param1 != 16 || this.filterHolder == null || !this.filterHolder.isAsyncSupported())) break block1;
                        break block2;
                    }
                    bl = false;
                    break block3;
                }
                bl = true;
                break block3;
            }
            return (this.dispatchers & param1) != 0;
        }
        return bl;
    }

    public boolean appliesTo(DispatcherType param1) {
        return this.hasDispatcher(FilterMapping.getDispatcherBit(param1));
    }

    @ManagedAttribute(value="filter name", readonly=true)
    public String getFilterName() {
        return this.filterName;
    }

    public final FilterHolder getFilterHolder() {
        return this.filterHolder;
    }

    @ManagedAttribute(value="url patterns", readonly=true)
    public String[] getPathSpecs() {
        return this.pathSpecs;
    }

    public void setDispatchers(EnumSet<DispatcherType> param1) {
        block9: {
            block8: {
                this.dispatchers = 0;
                if (param1 == null) break block8;
                if (param1.contains((Object)DispatcherType.ERROR)) {
                    this.dispatchers |= 8;
                }
                if (param1.contains((Object)DispatcherType.FORWARD)) {
                    this.dispatchers |= 2;
                }
                if (param1.contains((Object)DispatcherType.INCLUDE)) {
                    this.dispatchers |= 4;
                }
                if (param1.contains((Object)DispatcherType.REQUEST)) {
                    this.dispatchers |= 1;
                }
                if (param1.contains((Object)DispatcherType.ASYNC)) break block9;
            }
            return;
        }
        this.dispatchers |= 0x10;
    }

    public void setFilterName(String param1) {
        this.filterName = Objects.requireNonNull(param1);
    }

    public final void setFilterHolder(FilterHolder param1) {
        this.filterHolder = Objects.requireNonNull(param1);
        this.setFilterName(param1.getName());
    }

    public void setPathSpecs(String[] param1) {
        this.pathSpecs = param1;
    }

    public void addServletName(String param1) {
        this.pathSpecs = new String[]{param1};
    }

    @ManagedAttribute(value="servlet names", readonly=true)
    public String[] getServletNames() {
        return this.servletNames;
    }

    public void setServletNames(String[] param1) {
        this.servletNames = param1;
    }

    public String toString() {
        return TypeNameHelper.arrayToList(this.pathSpecs) + "/" + TypeNameHelper.arrayToList(this.servletNames) + "/" + Arrays.stream(DispatcherType.values()).filter(this::appliesTo).collect(Collectors.toSet()) + "=>" + this.filterName;
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        param1.append(String.valueOf(this)).append("\n");
    }
}
