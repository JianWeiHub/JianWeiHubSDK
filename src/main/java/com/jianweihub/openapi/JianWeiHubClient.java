package com.jianweihub.openapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class JianWeiHubClient {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String appId;
    private final String privateKey;
    private final String baseUrl;
    private final OkHttpClient httpClient;

    private JianWeiHubClient(Builder b) {
        if (b.appId == null || b.appId.trim().isEmpty()) throw new IllegalArgumentException("appId is required");
        if (b.privateKey == null || b.privateKey.trim().isEmpty()) throw new IllegalArgumentException("privateKey is required");
        if (b.baseUrl == null || b.baseUrl.trim().isEmpty()) throw new IllegalArgumentException("baseUrl is required");
        this.appId = b.appId.trim();
        this.privateKey = b.privateKey.trim();
        this.baseUrl = b.baseUrl.trim().replaceAll("/+$", "");
        this.httpClient = b.httpClient != null
                ? b.httpClient
                : new OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS)
                                            .readTimeout(30, TimeUnit.SECONDS)
                                            .build();
    }

    /** 调 /api/v1/verify；签名失败/业务失败抛 JianWeiHubApiException */
    public VerifyResponse verify(VerifyRequest request) throws IOException {
        if (request == null) throw new IllegalArgumentException("request is required");

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("productType", request.getProductType());
        if (request.getParams() != null) body.putAll(request.getParams());

        long ts = System.currentTimeMillis();
        Map<String, String> params = new HashMap<>();
        for (Map.Entry<String, Object> e : body.entrySet()) {
            if (e.getValue() != null) params.put(e.getKey(), String.valueOf(e.getValue()));
        }
        String signStr = SignUtil.buildSignString(params, ts);
        String sign;
        try {
            sign = RsaUtil.sign(Md5Util.MD5(signStr), privateKey);
        } catch (Exception e) {
            throw new IllegalStateException("sign failed: " + e.getMessage(), e);
        }

        Request req = new Request.Builder()
                .url(baseUrl + "/api/v1/verify")
                .post(RequestBody.create(toJson(body), JSON))
                .header("X-App-Id", appId)
                .header("X-Timestamp", String.valueOf(ts))
                .header("X-Sign-Type", "RSA")
                .header("X-Sign", sign)
                .build();

        try (Response resp = httpClient.newCall(req).execute()) {
            String respBody = resp.body() != null ? resp.body().string() : "";
            JsonNode root;
            try {
                root = MAPPER.readTree(respBody);
            } catch (Exception e) {
                throw new JianWeiHubApiException(resp.code(), "invalid response body: " + respBody);
            }
            if (!resp.isSuccessful() || root.path("code").asInt() != 200) {
                int code = root.hasNonNull("code") ? root.get("code").asInt() : resp.code();
                String msg = root.hasNonNull("message") ? root.get("message").asText() : resp.message();
                throw new JianWeiHubApiException(code, msg);
            }
            JsonNode data = root.get("data");
            if (data == null || data.isNull()) {
                throw new JianWeiHubApiException(500, "response data missing");
            }
            try {
                return MAPPER.treeToValue(data, VerifyResponse.class);
            } catch (Exception e) {
                throw new JianWeiHubApiException(500, "response parse failed: " + e.getMessage());
            }
        }
    }

    private String toJson(Object o) {
        try { return MAPPER.writeValueAsString(o); } catch (Exception e) { throw new IllegalStateException(e); }
    }

    public static class Builder {
        private String appId;
        private String privateKey;
        private String baseUrl;
        private OkHttpClient httpClient;

        public Builder appId(String appId) { this.appId = appId; return this; }
        public Builder privateKey(String privateKey) { this.privateKey = privateKey; return this; }
        public Builder baseUrl(String baseUrl) { this.baseUrl = baseUrl; return this; }
        public Builder httpClient(OkHttpClient httpClient) { this.httpClient = httpClient; return this; }
        public JianWeiHubClient build() { return new JianWeiHubClient(this); }
    }
}
