package com.jianweihub.openapi;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SignUtilTest {

    @Test
    void buildSignString_matchesBackendContract() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("productType", "BVN");
        params.put("bvn", "12345678901");
        params.put("empty", "   "); // 空值跳过
        long ts = 1620000000000L;
        String s = SignUtil.buildSignString(params, ts);
        assertEquals("bvn=12345678901&productType=BVN&timestamp=1620000000000", s);
    }

    @Test
    void signVerify_roundTrip() throws Exception {
        Map<String, String> kp = RsaUtil.generateKeyPair();
        String md5 = Md5Util.MD5("bvn=123&timestamp=1");
        String sign = RsaUtil.sign(md5, kp.get("privateKey"));
        assertTrue(RsaUtil.verify(md5, kp.get("publicKey"), sign));
        assertFalse(RsaUtil.verify(md5 + "X", kp.get("publicKey"), sign));
    }

    @Test
    void signVerify_roundTrip_withPemArmor() throws Exception {
        Map<String, String> kp = RsaUtil.generateKeyPair();
        String rawPrivate = kp.get("privateKey");
        String rawPublic = kp.get("publicKey");
        String pemPrivate = "-----BEGIN PRIVATE KEY-----\n" + rawPrivate + "\n-----END PRIVATE KEY-----";
        String pemPublic = "-----BEGIN PUBLIC KEY-----\n" + rawPublic + "\n-----END PUBLIC KEY-----";

        String md5 = Md5Util.MD5("bvn=123&timestamp=1");
        String sign = RsaUtil.sign(md5, pemPrivate);
        assertTrue(RsaUtil.verify(md5, pemPublic, sign));
        assertFalse(RsaUtil.verify(md5 + "X", pemPublic, sign));
    }

    @Test
    void signVerify_roundTrip_withWhitespaceInKey() throws Exception {
        Map<String, String> kp = RsaUtil.generateKeyPair();
        String rawPrivate = kp.get("privateKey");
        String rawPublic = kp.get("publicKey");
        String messyPrivate = "  " + rawPrivate.substring(0, 10) + "\r\n\t" + rawPrivate.substring(10) + "  ";
        String messyPublic = "\t" + rawPublic + "\r\n  ";

        String md5 = Md5Util.MD5("test=1&timestamp=2");
        String sign = RsaUtil.sign(md5, messyPrivate);
        assertTrue(RsaUtil.verify(md5, messyPublic, sign));
    }
}
