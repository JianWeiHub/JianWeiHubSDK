package com.jianweihub.openapi;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JianWeiHubClientTest {

    private MockWebServer server;
    private JianWeiHubClient client;
    private String privateKey;
    private String publicKey;

    @BeforeEach
    void setUp() throws Exception {
        server = new MockWebServer();
        server.start();
        Map<String, String> kp = RsaUtil.generateKeyPair();
        privateKey = kp.get("privateKey");
        publicKey = kp.get("publicKey");
        client = new JianWeiHubClient.Builder()
                .appId("A1234567890")
                .privateKey(privateKey)
                .baseUrl(server.url("/").toString())
                .build();
    }

    @AfterEach
    void tearDown() throws Exception {
        server.shutdown();
    }

    @Test
    void verify_success_returnsResponse_andSendsCorrectHeaders() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"code\":200,\"message\":\"Success\",\"data\":{\"requestId\":\"r1\",\"status\":\"SUCCESS\",\"message\":\"Success\",\"data\":{}}}"));

        VerifyRequest req = new VerifyRequest();
        req.setProductType("BVN");
        req.putParam("bvn", "12345678901");
        VerifyResponse resp = client.verify(req);

        assertEquals("SUCCESS", resp.getStatus());
        assertEquals("r1", resp.getRequestId());

        RecordedRequest rr = server.takeRequest();
        assertEquals("/api/v1/verify", rr.getPath());
        assertEquals("A1234567890", rr.getHeader("X-App-Id"));
        assertEquals("RSA", rr.getHeader("X-Sign-Type"));
        assertNotNull(rr.getHeader("X-Timestamp"));
        assertNotNull(rr.getHeader("X-Sign"));
        assertFalse(rr.getHeader("X-Sign").isEmpty());

        // server-side verification of client signature using public key
        String bodyStr = rr.getBody().readUtf8();
        com.fasterxml.jackson.databind.JsonNode bodyNode = new com.fasterxml.jackson.databind.ObjectMapper().readTree(bodyStr);
        Map<String, String> params = new java.util.HashMap<>();
        bodyNode.fields().forEachRemaining(e -> params.put(e.getKey(), e.getValue().asText()));
        long ts = Long.parseLong(rr.getHeader("X-Timestamp"));
        String signStr = SignUtil.buildSignString(params, ts);
        assertTrue(RsaUtil.verify(Md5Util.MD5(signStr), publicKey, rr.getHeader("X-Sign")),
                "server-side verification of client signature should pass");
    }

    @Test
    void verify_rejected() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"code\":200,\"message\":\"Success\",\"data\":{\"requestId\":\"r2\",\"status\":\"REJECTED\",\"message\":\"Record not found\",\"data\":null}}"));

        VerifyRequest req = new VerifyRequest();
        req.setProductType("BVN");
        req.putParam("bvn", "12340000");
        VerifyResponse resp = client.verify(req);

        assertEquals("REJECTED", resp.getStatus());
        assertEquals("Record not found", resp.getMessage());
    }

    @Test
    void verify_error_thrownAsApiException() throws Exception {
        server.enqueue(new MockResponse()
                .setResponseCode(401)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"code\":401,\"message\":\"Invalid signature\"}"));

        VerifyRequest req = new VerifyRequest();
        req.setProductType("BVN");
        req.putParam("bvn", "12345678901");

        JianWeiHubApiException ex = assertThrows(JianWeiHubApiException.class, () -> client.verify(req));
        assertEquals(401, ex.getCode());
        assertEquals("Invalid signature", ex.getMessage());
    }
}
