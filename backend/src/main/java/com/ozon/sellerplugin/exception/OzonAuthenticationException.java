package com.ozon.sellerplugin.exception;

/**
 * Ozon API认证异常
 */
public class OzonAuthenticationException extends OzonApiException {
    
    public OzonAuthenticationException(String message) {
        super(message, "AUTHENTICATION_FAILED", 401);
    }
    
    public OzonAuthenticationException(String message, Throwable cause) {
        super(message, "AUTHENTICATION_FAILED", 401, cause);
    }
}