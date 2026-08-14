package com.jianweihub.openapi;

import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Map;

public final class RsaUtil {
    private RsaUtil() {}
    public static final String SIGNATURE_ALGORITHM = "SHA1WithRSA";

    public static Map<String, String> generateKeyPair() throws Exception {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(2048);
        KeyPair pair = gen.generateKeyPair();
        Map<String, String> m = new HashMap<>();
        m.put("publicKey", Base64Util.encode(pair.getPublic().getEncoded()));
        m.put("privateKey", Base64Util.encode(pair.getPrivate().getEncoded()));
        return m;
    }

    private static PrivateKey getPrivateKey(String base64) throws Exception {
        return KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(Base64Util.decode(Base64Util.normalizeKey(base64))));
    }
    private static PublicKey getPublicKey(String base64) throws Exception {
        return KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(Base64Util.decode(Base64Util.normalizeKey(base64))));
    }

    public static String sign(String data, String privateKey) throws Exception {
        Signature sig = Signature.getInstance(SIGNATURE_ALGORITHM);
        sig.initSign(getPrivateKey(privateKey));
        sig.update(data.getBytes("UTF-8"));
        return Base64Util.encode(sig.sign());
    }

    public static boolean verify(String data, String publicKey, String sign) throws Exception {
        Signature sig = Signature.getInstance(SIGNATURE_ALGORITHM);
        sig.initVerify(getPublicKey(publicKey));
        sig.update(data.getBytes("UTF-8"));
        return sig.verify(Base64Util.decode(sign));
    }
}
