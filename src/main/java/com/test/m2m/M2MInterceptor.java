package com.test.m2m;

import com.test.utils.TokenSource;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;

@Slf4j
public final class M2MInterceptor implements Interceptor {

    private static final String KUBERNETES_TOKEN_ACQUISITION_ERROR = "Error acquiring kubernetes token for m2m communication.";
    private static final String KUBERNETES_TOKEN_UNAUTHORIZED_ERROR = "Unauthorized access (http 401)";

    private final TokenSource keycloakTokenSource;
    private final TokenSource kubernetesTokenSource;

    public M2MInterceptor(final TokenSource keycloakTokenSource, final TokenSource kubernetesTokenSource) {
        this.keycloakTokenSource = keycloakTokenSource;
        this.kubernetesTokenSource = kubernetesTokenSource;
    }

    @NotNull
    @Override
    public Response intercept(final Chain chain) throws IOException {
        final Request originalRequest = chain.request();

        final Request m2mRequest;
        try {
            m2mRequest = applyAuthorization(originalRequest, kubernetesTokenSource.getToken());
        } catch (IllegalStateException ex) {
            final Request m2mFallbackRequest = applyAuthorization(originalRequest, keycloakTokenSource.getToken());
            return proceedFallback(m2mFallbackRequest, KUBERNETES_TOKEN_ACQUISITION_ERROR, chain);
        }
        final Response response = chain.proceed(m2mRequest);
        if (response.code() == HTTP_UNAUTHORIZED) {
            response.close();
            final Request m2mFallbackRequest = applyAuthorization(originalRequest, keycloakTokenSource.getToken());
            return proceedFallback(m2mFallbackRequest, KUBERNETES_TOKEN_UNAUTHORIZED_ERROR, chain);
        }
        return response;
    }

    private Response proceedFallback(final Request request,
                                     final String reason,
                                     final Interceptor.Chain chain) throws IOException {
        final Response response = chain.proceed(request);
        if (response.isSuccessful()) {
            log.warn("Failed to establish m2m connection to {}\n{}", request.url(), reason);
        }
        return response;
    }

    private Request applyAuthorization(final Request request,
                                       final String token) {
        if (StringUtils.isEmpty(token)) {
            throw new IllegalArgumentException("M2M token is empty.");
        }
        return request.newBuilder()
                .header("Authorization", "Bearer " + token)
                .build();
    }
}
