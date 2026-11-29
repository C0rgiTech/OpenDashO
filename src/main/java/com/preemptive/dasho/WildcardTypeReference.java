package com.preemptive.dasho;

import com.preemptive.dasho.AsmType;
import com.preemptive.dasho.CharNode;

public class WildcardTypeReference
extends CharNode {
    public static final WildcardTypeReference ANY = new WildcardTypeReference("?", true){

        @Override
        public AsmType copy() {
            return this;
        }
    };
    public static final WildcardTypeReference IMMUTABLE_ANY = new WildcardTypeReference("?", false){

        @Override
        public void makeConcrete() {
            throw new RuntimeException(); // no message in bytecode
        }

        @Override
        public AsmType copy() {
            return this;
        }
    };
    private final String descriptor;
    private boolean concrete;

    public WildcardTypeReference(String param1, boolean param2) {
        this.descriptor = param1;
        this.concrete = param2;
    }

    @Override
    public AsmType copy() {
        return new WildcardTypeReference(this.descriptor, this.concrete);
    }

    public boolean isConcrete() {
        return this.concrete;
    }

    public void makeConcrete() {
        this.concrete = true;
    }

    public String toString() {
        return (this.concrete ? "L" : "*L") + this.descriptor + ";";
    }

    @Override
    public char getTypeChar() {
        if (!this.concrete) return '*';
        return 'L';
    }
}

