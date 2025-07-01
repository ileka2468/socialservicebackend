package com.bridgepointsocialservices.bps_backend.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    
    private String clientSecret;
    private String status;
    private String customerId;
    private String paymentIntentId;
    private String subscriptionId;
    private String sessionId;
    private String sessionUrl;
    private Map<String, String> metadata;
    
    public static PaymentResponse paymentIntent(String clientSecret, String paymentIntentId, String status) {
        PaymentResponse response = new PaymentResponse();
        response.clientSecret = clientSecret;
        response.paymentIntentId = paymentIntentId;
        response.status = status;
        return response;
    }
    
    public static PaymentResponse subscription(String subscriptionId, String status, String customerId) {
        PaymentResponse response = new PaymentResponse();
        response.subscriptionId = subscriptionId;
        response.status = status;
        response.customerId = customerId;
        return response;
    }
    
    public static PaymentResponse checkoutSession(String sessionId, String sessionUrl) {
        PaymentResponse response = new PaymentResponse();
        response.sessionId = sessionId;
        response.sessionUrl = sessionUrl;
        return response;
    }
    
    public PaymentResponse withMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
        return this;
    }
}
