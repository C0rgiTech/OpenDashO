package com.preemptive.dasho.support.http;


public interface BackoffManager {
    public void backOff(HttpRouteImpl var1);

    public void upgrade(HttpRouteImpl var1);
}
