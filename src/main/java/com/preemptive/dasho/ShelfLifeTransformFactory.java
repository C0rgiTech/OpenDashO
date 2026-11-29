package com.preemptive.dasho;

import com.preemptive.dasho.InsnRewriteState;
import com.preemptive.dasho.ShelfLifeTarget;

public interface ShelfLifeTransformFactory {
    public InsnRewriteState[] createTransforms(ShelfLifeTarget var1);
}

