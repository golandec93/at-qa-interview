package com.test.m2m;

import com.test.utils.KeycloakTokenSource;
import com.test.utils.KubernetesTokenSource;
import com.test.utils.TokenSource;
import okhttp3.OkHttpClient;

public final class M2MRestClientBuilder {

    public static TokenSource keycloakTokenSource = new KeycloakTokenSource();
    public static TokenSource kubernetesTokenSource = new KubernetesTokenSource();

    private M2MRestClientBuilder() {
    }

    public static OkHttpClient build() {
        final OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder();
        final M2MInterceptor m2mInterceptor = new M2MInterceptor(keycloakTokenSource, kubernetesTokenSource);
        clientBuilder.addInterceptor(m2mInterceptor);
        return clientBuilder.build();
    }
}
