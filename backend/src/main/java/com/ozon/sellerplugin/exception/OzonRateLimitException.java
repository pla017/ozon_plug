package com.ozon.sellerplugin.exception;

/**
 * Ozon API速率限制异常
 */
public class OzonRateLimitException extends OzonApiException {
    
    private final long retryAfterSeconds;
    
    public OzonRateLimitException(String message, long retryAfterSeconds) {
        super(message, "RATE_LIMIT_EXCEEDED", 429);
        this.retryAfterSeconds = retryAfterSeconds;
    }
    
    public OzonRateLimitException(String message, long retryAfterSeconds, Throwable cause) {
        super(message, "RATE_LIMIT_EXCEEDED", 429, cause);
        this.retryAfterSeconds = retryAfterSeconds;
    }
    
    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}