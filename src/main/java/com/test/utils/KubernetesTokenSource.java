package com.test.utils;

public class KubernetesTokenSource implements TokenSource {

    @Override
    public String getToken() {
        return "kubernetes";
    }
}
