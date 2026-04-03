package com.test.utils;

public class KeycloakTokenSource implements TokenSource {

    @Override
    public String getToken() {
        return "keycloak";
    }
}
