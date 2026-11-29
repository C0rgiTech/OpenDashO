package com.preemptive.dasho;

import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.eclipse.jetty.util.Decorator;

public class DecoratedObjectFactory
implements Iterable<Decorator> {
    private static final Logger logger = ResourceLoader.getLogger(DecoratedObjectFactory.class);
    public static final String CLASS_NAME = DecoratedObjectFactory.class.getName();
    private List<Decorator> decorators = new ArrayList<Decorator>();

    public void addDecorator(Decorator param1) {
        logger.debug("Adding Decorator: {}", param1);
        this.decorators.add(param1);
    }

    public void clear() {
        this.decorators.clear();
    }

    public <T> T decorate(T param1) {
        T v2 = param1;
        for (int v3 = this.decorators.size() - 1; v3 >= 0; v3 += -1) {
            v2 = this.decorators.get(v3).decorate(v2);
        }
        return v2;
    }

    public void destroy(Object param1) {
        Iterator<Decorator> v2 = this.decorators.iterator();
        while (v2.hasNext()) {
            Decorator v3 = v2.next();
            v3.reportDeprecation(param1);
        }
        return;
    }

    @Override
    public Iterator<Decorator> iterator() {
        return this.decorators.iterator();
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append(this.getClass().getName()).append("[decorators=");
        v1.append(this.decorators.size());
        v1.append("]");
        return v1.toString();
    }
}

