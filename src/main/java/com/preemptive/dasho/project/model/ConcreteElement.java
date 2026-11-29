package com.preemptive.dasho.project.model;

import com.preemptive.dasho.project.rules.AbstractNamedElement;

public class ConcreteElement
extends AbstractNamedElement {
    private static final long serialVersionUID = 6027981323731768824L;

    public ConcreteElement() {
    }

    public ConcreteElement(String param1) {
        super(param1);
    }

    public ConcreteElement(String param1, Throwable param2) {
        super(param1, param2);
    }
}
