package com.jianweihub.openapi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SignUtil {
    private SignUtil() {}

    /** 与服务端一致：合并 timestamp 后排序、空值跳过、k=v 拼接、去尾 */
    public static String buildSignString(Map<String, String> params, long timestamp) {
        Map<String, String> all = new HashMap<>(params);
        all.put("timestamp", String.valueOf(timestamp));
        List<String> keys = new ArrayList<>();
        for (String k : all.keySet()) {
            if (k != null) keys.add(k);
        }
        Collections.sort(keys);
        StringBuilder sb = new StringBuilder();
        for (String k : keys) {
            String v = all.get(k);
            if (v == null || v.trim().isEmpty()) continue;
            sb.append(k).append("=").append(v.trim()).append("&");
        }
        if (sb.length() > 0) sb.setLength(sb.length() - 1);
        return sb.toString();
    }
}
