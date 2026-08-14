# JianWeiHub SDK (Java)

商户接入 JianWeiHub 数据验证 API 的 Java SDK（`/api/v1/verify`）。

## 安装
坐标：`com.jianweihub:jianweihub-sdk:1.0.0`
（发布到 GitHub Packages / Maven Central / 私有仓库后，在 pom 中声明）

## 快速开始
```java
JianWeiHubClient client = new JianWeiHubClient.Builder()
        .appId("A1234567890")                 // 注册后获得的 appId
        .privateKey("-----BASE64 私钥-----")  // 注册时一次性返回的 RSA 私钥
        .baseUrl("https://api.jianweihub.com")   // 服务端地址
        .build();

VerifyRequest req = new VerifyRequest();
req.setProductType("BVN");
req.putParam("bvn", "12345678901");          // 或 mobile 等任意产品参数

VerifyResponse resp = client.verify(req);
System.out.println(resp.getStatus());        // SUCCESS / REJECTED
```

## 签名规则（与服务端一致）
1. Body JSON 顶层参数（productType + 任意字段），空值跳过
2. 追加 `timestamp=<毫秒>`，按 key 字母升序排序
3. 拼接 `key1=value1&key2=value2&...`（去尾 &）
4. `MD5(拼接串).toUpperCase()` → `SHA1withRSA(私钥)` → Base64
5. 通过 Header `X-App-Id / X-Timestamp / X-Sign-Type(RSA) / X-Sign` 发送

## 异常
签名/业务失败抛 `JianWeiHubApiException(code, message)`，code 见服务端错误码（400/401/403/409/429/500）。
