package com.jianweihub.openapi;

import java.util.Base64;

public final class Base64Util {
    private Base64Util() {}

    /** Strip whitespace and PEM armor headers (-----BEGIN ...----- / -----END ...-----) */
    public static String normalizeKey(String key) {
        if (key == null) return null;
        return key.replaceAll("[\\r\\n\\t ]", "")
                  .replaceAll("-----BEGIN[^-]*-----", "")
                  .replaceAll("-----END[^-]*-----", "");
    }

    public static byte[] decode(String base64) { return Base64.getDecoder().decode(base64); }
    public static String encode(byte[] bytes) { return Base64.getEncoder().encodeToString(bytes); }
}
