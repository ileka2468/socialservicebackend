package com.bridgepointsocialservices.bps_backend.payment;

import lombok.Data;

import java.util.UUID;

public class PaymentRequest {
    
    @Data
    public static class CreatePaymentIntentRequest {
        private Long amount;
        private String currency;
        private String description;
        private UUID serviceId;
        private String paymentMethodType;
    }
    
    @Data
    public static class CreateSubscriptionRequest {
        private UUID userId;
        private UUID tierId;
        private String customerId;
        private String paymentMethodId;
    }
    
    @Data
    public static class UpdateSubscriptionRequest {
        private UUID subscriptionId;
        private UUID newTierId;
        private String stripeSubscriptionId;
        private String paymentMethodId;
        private Boolean cancelAtPeriodEnd;
    }
    
    @Data
    public static class CreateCheckoutSessionRequest {
        private UUID serviceId;
        private String successUrl;
        private String cancelUrl;
    }
    
    @Data
    public static class PaymentMethodRequest {
        private String paymentMethodId;
    }
}
