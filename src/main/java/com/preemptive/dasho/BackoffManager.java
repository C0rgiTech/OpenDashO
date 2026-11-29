package com.preemptive.dasho;

import com.preemptive.dasho.HttpRouteImpl;

public interface BackoffManager {
    public void backOff(HttpRouteImpl var1);

    public void upgrade(HttpRouteImpl var1);
}

