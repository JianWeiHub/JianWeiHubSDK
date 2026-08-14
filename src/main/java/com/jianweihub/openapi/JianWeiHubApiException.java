package com.jianweihub.openapi;

public class JianWeiHubApiException extends RuntimeException {
    private final int code;

    public JianWeiHubApiException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() { return code; }
}
