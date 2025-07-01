package com.bridgepointsocialservices.bps_backend.payment;

import com.bridgepointsocialservices.bps_backend.payment.dto.CustomerPortalSessionRequest;
import com.bridgepointsocialservices.bps_backend.payment.dto.SubscriptionDto;
import com.bridgepointsocialservices.bps_backend.service.PaymentService;
import com.stripe.exception.StripeException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/payments-alternate")
@RequiredArgsConstructor
public class PaymentControllerAlternate {

    private final PaymentService paymentService;

    @PostMapping("/create-payment-intent")
    public ResponseEntity<PaymentResponse> createPaymentIntent(
            @RequestBody PaymentRequest.CreatePaymentIntentRequest request) throws StripeException {
        PaymentResponse response = paymentService.createPaymentIntent(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/create-subscription")
    public ResponseEntity<PaymentResponse> createSubscription(
            @RequestBody PaymentRequest.CreateSubscriptionRequest request) throws StripeException {
        PaymentResponse response = paymentService.createSubscription(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update-subscription")
    public ResponseEntity<PaymentResponse> updateSubscription(
            @RequestBody PaymentRequest.UpdateSubscriptionRequest request) throws StripeException {
        PaymentResponse response = paymentService.updateSubscription(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/create-checkout-session")
    public ResponseEntity<PaymentResponse> createCheckoutSession(
            @RequestBody PaymentRequest.CreateCheckoutSessionRequest request) throws StripeException {
        PaymentResponse response = paymentService.createCheckoutSession(request);
        return ResponseEntity.ok(response);
    }    @PostMapping("/customer-portal")
    public ResponseEntity<Map<String, String>> createCustomerPortalSession(
            @RequestBody CustomerPortalSessionRequest request) throws StripeException {
        PaymentResponse response = paymentService.createCustomerPortalSession(request);
        Map<String, String> result = new HashMap<>();
        result.put("url", response.getSessionUrl());
        return ResponseEntity.ok(result);
    }    @PostMapping("/webhook")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String sigHeader) {
        try {
            String result = paymentService.handleWebhookEvent(payload, sigHeader);
            return ResponseEntity.ok(result);
        } catch (StripeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Webhook error: " + e.getMessage());
        }
    }    @GetMapping("/subscription/{userId}")
    public ResponseEntity<SubscriptionDto> getSubscriptionDetails(@PathVariable UUID userId) {
        return paymentService.getActiveSubscription(userId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/subscription/current")
    public ResponseEntity<SubscriptionDto> getCurrentUserSubscription(
            @AuthenticationPrincipal UserDetails userDetails) {
        // Assuming the username is the user's ID string representation
        UUID userId;
        try {
            userId = UUID.fromString(userDetails.getUsername());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
        
        return paymentService.getActiveSubscription(userId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.noContent().build());
    }
}
