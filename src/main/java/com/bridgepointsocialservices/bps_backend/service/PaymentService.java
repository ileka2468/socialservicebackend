package com.bridgepointsocialservices.bps_backend.service;

import com.bridgepointsocialservices.bps_backend.domain.service.ServiceTier;
import com.bridgepointsocialservices.bps_backend.domain.service.UserSubscription;
import com.bridgepointsocialservices.bps_backend.domain.user.User;
import com.bridgepointsocialservices.bps_backend.exception.ResourceNotFoundException;
import com.bridgepointsocialservices.bps_backend.payment.PaymentRequest.CreateCheckoutSessionRequest;
import com.bridgepointsocialservices.bps_backend.payment.PaymentRequest.CreatePaymentIntentRequest;
import com.bridgepointsocialservices.bps_backend.payment.PaymentRequest.CreateSubscriptionRequest;
import com.bridgepointsocialservices.bps_backend.payment.PaymentRequest.UpdateSubscriptionRequest;
import com.bridgepointsocialservices.bps_backend.payment.PaymentResponse;
import com.bridgepointsocialservices.bps_backend.payment.dto.CustomerPortalSessionRequest;
import com.bridgepointsocialservices.bps_backend.payment.dto.SubscriptionDto;
import com.bridgepointsocialservices.bps_backend.repository.ServiceTierRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserRepository;
import com.bridgepointsocialservices.bps_backend.repository.UserSubscriptionRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.*;
import com.stripe.net.Webhook;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.CustomerUpdateParams;
import com.stripe.param.PaymentMethodAttachParams;
import com.stripe.param.SubscriptionCreateParams;
import com.stripe.param.SubscriptionUpdateParams;
import com.stripe.param.billingportal.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentService {
    
    private final ServiceTierRepository serviceTierRepository;
    private final UserRepository userRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;
    
    @Value("${stripe.api.key}")
    private String stripeApiKey;
    
    @Value("${stripe.webhook.secret}")
    private String webhookSecret;
    
    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }
    
    /**
     * Create a payment intent for a one-time payment
     */
    public PaymentResponse createPaymentIntent(CreatePaymentIntentRequest request) throws StripeException {
        ServiceTier serviceTier = null;
        if (request.getServiceId() != null) {
            serviceTier = serviceTierRepository.findById(request.getServiceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Service tier not found"));
        }
        
        // Use the price from service tier or the amount from request
        Long amount = (serviceTier != null) ? 
                serviceTier.getPrice().multiply(BigDecimal.valueOf(100)).longValue() :
                request.getAmount();
        
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("description", request.getDescription());
        if (serviceTier != null) {
            metadata.put("serviceTierId", serviceTier.getId().toString());
        }
          Map<String, Object> paymentIntentParams = new HashMap<>();
        paymentIntentParams.put("amount", amount);
        paymentIntentParams.put("currency", request.getCurrency() != null ? request.getCurrency() : "usd");
        paymentIntentParams.put("description", request.getDescription());
        paymentIntentParams.put("metadata", metadata);
        
        Map<String, Object> automaticPaymentMethods = new HashMap<>();
        automaticPaymentMethods.put("enabled", true);
        paymentIntentParams.put("automatic_payment_methods", automaticPaymentMethods);
          PaymentIntent paymentIntent = PaymentIntent.create(paymentIntentParams);
        
        return PaymentResponse.paymentIntent(
                paymentIntent.getClientSecret(),
                paymentIntent.getId(), 
                paymentIntent.getStatus());
    }
    
    /**
     * Create a subscription with Stripe
     */
    @Transactional
    public PaymentResponse createSubscription(CreateSubscriptionRequest request) throws StripeException {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        ServiceTier tier = serviceTierRepository.findById(request.getTierId())
                .orElseThrow(() -> new ResourceNotFoundException("Service tier not found"));
        
        // Check if customer exists, otherwise create a new one
        String customerId = request.getCustomerId();
        if (customerId == null) {
            CustomerCreateParams params = CustomerCreateParams.builder()
                .setEmail(user.getUsername())
                .setName(user.getFirstName() + " " + user.getLastName())
                .putMetadata("userId", user.getId().toString())
                .build();
                
            Customer customer = Customer.create(params);
            customerId = customer.getId();
        }
        
        // Attach payment method to customer if provided
        if (request.getPaymentMethodId() != null) {
            PaymentMethod paymentMethod = PaymentMethod.retrieve(request.getPaymentMethodId());
            PaymentMethodAttachParams attachParams = PaymentMethodAttachParams.builder()
                .setCustomer(customerId)
                .build();
            paymentMethod.attach(attachParams);
            
            CustomerUpdateParams updateParams = CustomerUpdateParams.builder()
                .setInvoiceSettings(
                    CustomerUpdateParams.InvoiceSettings.builder()
                        .setDefaultPaymentMethod(request.getPaymentMethodId())
                        .build()
                )
                .build();
                
            Customer.retrieve(customerId).update(updateParams);
        }
        
        // Create a price for the service tier if it doesn't exist
        Map<String, Object> priceParams = new HashMap<>();
        priceParams.put("unit_amount", tier.getPrice().multiply(BigDecimal.valueOf(100)).longValue());
        priceParams.put("currency", "usd");
        priceParams.put("product_data", Map.of(
                "name", tier.getName(),
                "description", tier.getDescription(),
                "metadata", Map.of("tierId", tier.getId().toString())
        ));
        
        Price price = Price.create(priceParams);
          // Create the subscription
        SubscriptionCreateParams.Item item = SubscriptionCreateParams.Item.builder()
            .setPrice(price.getId())
            .build();
            
        SubscriptionCreateParams subParams = SubscriptionCreateParams.builder()
            .setCustomer(customerId)
            .addItem(item)
            .putMetadata("userId", user.getId().toString())
            .putMetadata("tierId", tier.getId().toString())
            .build();
            
        Subscription subscription = Subscription.create(subParams);
        
        // Create subscription in our database
        LocalDateTime expiresAt = LocalDateTime.now().plusMonths(1); // Default to monthly
        
        UserSubscription userSubscription = UserSubscription.builder()
                .user(user)
                .tier(tier)
                .hoursUsed(BigDecimal.ZERO)
                .active(true)
                .createdAt(LocalDateTime.now())
                .expiresAt(expiresAt)
                .stripeSubscriptionId(subscription.getId())
                .stripeCustomerId(customerId)
                .build();
        
        userSubscriptionRepository.save(userSubscription);
        
        return PaymentResponse.subscription(
                subscription.getId(),
                subscription.getStatus(),
                customerId
        ).withMetadata(Map.of(
                "subscriptionId", userSubscription.getId().toString()
        ));
    }
    
    /**
     * Update an existing subscription (upgrade/downgrade tier)
     */
    @Transactional
    public PaymentResponse updateSubscription(UpdateSubscriptionRequest request) throws StripeException {
        UserSubscription userSubscription = userSubscriptionRepository.findById(request.getSubscriptionId())
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        
        if (request.getNewTierId() != null) {
            // Upgrade or downgrade the subscription tier
            ServiceTier newTier = serviceTierRepository.findById(request.getNewTierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Service tier not found"));
            
            // Create a price for the new tier
            Map<String, Object> priceParams = new HashMap<>();
            priceParams.put("unit_amount", newTier.getPrice().multiply(BigDecimal.valueOf(100)).longValue());
            priceParams.put("currency", "usd");
            priceParams.put("product_data", Map.of(
                    "name", newTier.getName(),
                    "description", newTier.getDescription(),
                    "metadata", Map.of("tierId", newTier.getId().toString())
            ));
            
            Price price = Price.create(priceParams);
            
            // Update the subscription in Stripe
            String stripeSubId = userSubscription.getStripeSubscriptionId();
            if (stripeSubId != null) {
                Subscription subscription = Subscription.retrieve(stripeSubId);
                
                Map<String, Object> item = new HashMap<>();
                item.put("id", subscription.getItems().getData().get(0).getId());
                item.put("price", price.getId());
                
                SubscriptionUpdateParams params = SubscriptionUpdateParams.builder()
                    .addItem(SubscriptionUpdateParams.Item.builder()
                        .setId(subscription.getItems().getData().get(0).getId())
                        .setPrice(price.getId())
                        .build())
                    .putMetadata("tierId", newTier.getId().toString())
                    .build();
                    
                subscription = subscription.update(params);
            }
            
            // Update the subscription in our database
            userSubscription.setTier(newTier);
            userSubscriptionRepository.save(userSubscription);
        }
        
        // Update payment method if provided
        if (request.getPaymentMethodId() != null && userSubscription.getStripeCustomerId() != null) {
            PaymentMethod paymentMethod = PaymentMethod.retrieve(request.getPaymentMethodId());
            paymentMethod.attach(Map.of("customer", userSubscription.getStripeCustomerId()));
            
            Customer customer = Customer.retrieve(userSubscription.getStripeCustomerId());
            customer.update(Map.of("invoice_settings", 
                    Map.of("default_payment_method", request.getPaymentMethodId())));
        }
        
        // Cancel subscription at period end if requested
        if (request.getCancelAtPeriodEnd() != null && userSubscription.getStripeSubscriptionId() != null) {
            Subscription subscription = Subscription.retrieve(userSubscription.getStripeSubscriptionId());
            subscription.update(Map.of("cancel_at_period_end", request.getCancelAtPeriodEnd()));
            
            if (request.getCancelAtPeriodEnd()) {
                userSubscription.setRenewalScheduled(false);
                userSubscriptionRepository.save(userSubscription);
            }
        }
        
        return PaymentResponse.subscription(
                userSubscription.getStripeSubscriptionId(),
                "updated",
                userSubscription.getStripeCustomerId()
        ).withMetadata(Map.of(
                "subscriptionId", userSubscription.getId().toString(),
                "tierId", userSubscription.getTier().getId().toString()
        ));
    }
    
    /**
     * Create a checkout session for a service tier
     */
    public PaymentResponse createCheckoutSession(CreateCheckoutSessionRequest request) throws StripeException {
        ServiceTier serviceTier = serviceTierRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service tier not found"));
        
        // Create a price for the service tier if it doesn't exist
        Map<String, Object> priceParams = new HashMap<>();
        priceParams.put("unit_amount", serviceTier.getPrice().multiply(BigDecimal.valueOf(100)).longValue());
        priceParams.put("currency", "usd");
        priceParams.put("product_data", Map.of(
                "name", serviceTier.getName(),
                "description", serviceTier.getDescription(),
                "metadata", Map.of("tierId", serviceTier.getId().toString())
        ));
        
        Price price = Price.create(priceParams);
          // Create the checkout session
        Map<String, Object> params = new HashMap<>();
        params.put("mode", "payment");
        params.put("success_url", request.getSuccessUrl());
        params.put("cancel_url", request.getCancelUrl());
        
        Map<String, Object> lineItem = new HashMap<>();
        lineItem.put("price", price.getId());
        lineItem.put("quantity", 1);
        
        List<Map<String, Object>> lineItems = new ArrayList<>();
        lineItems.add(lineItem);
        params.put("line_items", lineItems);
        
        Map<String, String> metadata = new HashMap<>();
        metadata.put("serviceId", request.getServiceId().toString());
        params.put("metadata", metadata);
        
        com.stripe.model.checkout.Session session = com.stripe.model.checkout.Session.create(params);
        
        return PaymentResponse.checkoutSession(
                session.getId(),
                session.getUrl()
        );
    }
    
    /**
     * Create a customer portal session for managing subscriptions
     */
    public PaymentResponse createCustomerPortalSession(CustomerPortalSessionRequest request) throws StripeException {
        SessionCreateParams params = SessionCreateParams.builder()
            .setCustomer(request.getCustomerId())
            .setReturnUrl(request.getReturnUrl())
            .build();
            
        com.stripe.model.billingportal.Session session = 
            com.stripe.model.billingportal.Session.create(params);
            
        return PaymentResponse.builder()
            .sessionUrl(session.getUrl())
            .build();
    }
    
    /**
     * Handle webhook events from Stripe
     */
    public String handleWebhookEvent(String payload, String sigHeader) throws StripeException {        Event event = null;
        
        try {
            event = Webhook.constructEvent(
                    payload, sigHeader, webhookSecret
            );
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid webhook signature: " + e.getMessage());
        }
        
        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        StripeObject stripeObject = null;
        
        if (dataObjectDeserializer.getObject().isPresent()) {
            stripeObject = dataObjectDeserializer.getObject().get();
        } else {
            throw new IllegalArgumentException("Unable to deserialize webhook event data");
        }
        
        switch (event.getType()) {
            case "payment_intent.succeeded":
                PaymentIntent paymentIntent = (PaymentIntent) stripeObject;
                handlePaymentIntentSucceeded(paymentIntent);
                break;
            case "invoice.payment_succeeded":
                Invoice invoice = (Invoice) stripeObject;
                handleInvoicePaymentSucceeded(invoice);
                break;
            case "customer.subscription.deleted":
                Subscription subscription = (Subscription) stripeObject;
                handleSubscriptionDeleted(subscription);
                break;
            case "invoice.payment_failed":
                Invoice failedInvoice = (Invoice) stripeObject;
                handleInvoicePaymentFailed(failedInvoice);
                break;
            // Add other cases as needed
            default:
                break;
        }
        
        return "Webhook processed successfully";
    }
    
    private void handlePaymentIntentSucceeded(PaymentIntent paymentIntent) {
        // Process successful payment (e.g., update payment status in our system)
        Map<String, String> metadata = paymentIntent.getMetadata();
        if (metadata.containsKey("serviceTierId")) {            String serviceTierIdStr = metadata.get("serviceTierId");
            if (serviceTierIdStr != null) {
                UUID serviceTierId = UUID.fromString(serviceTierIdStr);
                // Process payment for service tier
                // This would typically update payment status in our database
                // For now, we'll just log it
                System.out.println("Processing payment for service tier: " + serviceTierId);
            }
        }
    }
    
    private void handleInvoicePaymentSucceeded(Invoice invoice) {
        // Handle successful subscription payment
        if (invoice.getSubscription() != null) {
            try {
                Subscription subscription = Subscription.retrieve(invoice.getSubscription());
                Map<String, String> metadata = subscription.getMetadata();
                  if (metadata.containsKey("userId") && metadata.containsKey("tierId")) {
                    UUID userId = UUID.fromString(metadata.get("userId"));
                    String tierIdStr = metadata.get("tierId");
                    
                    if (tierIdStr != null) {
                        UUID tierId = UUID.fromString(tierIdStr);
                        System.out.println("Processing subscription payment for user: " + userId + " and tier: " + tierId);
                    }
                    
                    // Update subscription expiration in our system
                    // This is a simplified example - you might want to check the billing period
                    updateSubscriptionExpiration(userId);
                }
            } catch (StripeException e) {
                // Handle error
                System.err.println("Error handling invoice payment succeeded: " + e.getMessage());
            }
        }
    }
    
    private void handleSubscriptionDeleted(Subscription subscription) {
        Map<String, String> metadata = subscription.getMetadata();
        if (metadata.containsKey("userId")) {
            UUID userId = UUID.fromString(metadata.get("userId"));
            cancelActiveSubscription(userId);
        }
    }
    
    private void handleInvoicePaymentFailed(Invoice invoice) {
        if (invoice.getSubscription() != null) {
            try {
                Subscription subscription = Subscription.retrieve(invoice.getSubscription());
                Map<String, String> metadata = subscription.getMetadata();
                
                if (metadata.containsKey("userId")) {
                    UUID userId = UUID.fromString(metadata.get("userId"));
                    
                    // Mark subscription as payment failed in our system
                    userSubscriptionRepository.findByUserIdAndActive(userId, true)
                            .ifPresent(userSubscription -> {
                                userSubscription.setPaymentFailed(true);
                                userSubscriptionRepository.save(userSubscription);
                            });
                }
            } catch (StripeException e) {
                System.err.println("Error handling invoice payment failed: " + e.getMessage());
            }
        }
    }
    
    private void updateSubscriptionExpiration(UUID userId) {
        userSubscriptionRepository.findByUserIdAndActive(userId, true)
                .ifPresent(subscription -> {
                    // Extend subscription by a month
                    subscription.setExpiresAt(subscription.getExpiresAt().plusMonths(1));
                    subscription.setPaymentFailed(false);  // Reset payment failed flag if it was set
                    userSubscriptionRepository.save(subscription);
                });
    }
    
    private void cancelActiveSubscription(UUID userId) {
        userSubscriptionRepository.findByUserIdAndActive(userId, true)
                .ifPresent(subscription -> {
                    subscription.setActive(false);
                    userSubscriptionRepository.save(subscription);
                });
    }
    
    /**
     * Get the active subscription for a user
     */
    public Optional<SubscriptionDto> getActiveSubscription(UUID userId) {
        return userSubscriptionRepository.findByUserIdAndActive(userId, true)
                .map(this::mapToSubscriptionDto);
    }
    
    /**
     * Get all subscriptions for a user (active and inactive)
     */
    public List<SubscriptionDto> getUserSubscriptions(UUID userId) {
        return userSubscriptionRepository.findByUserId(userId).stream()
                .map(this::mapToSubscriptionDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Get a specific subscription by ID
     */
    public SubscriptionDto getSubscription(UUID subscriptionId) {
        return userSubscriptionRepository.findById(subscriptionId)
                .map(this::mapToSubscriptionDto)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
    }
    
    /**
     * Helper method to map UserSubscription to SubscriptionDto
     */
    private SubscriptionDto mapToSubscriptionDto(UserSubscription subscription) {
        return SubscriptionDto.builder()
                .id(subscription.getId())
                .userId(subscription.getUser().getId())
                .tierId(subscription.getTier().getId())
                .tierName(subscription.getTier().getName())
                .tierDescription(subscription.getTier().getDescription())
                .hoursLimit(subscription.getTier().getHoursLimit())
                .hoursUsed(subscription.getHoursUsed())
                .price(subscription.getTier().getPrice())
                .active(subscription.getActive())
                .createdAt(subscription.getCreatedAt())
                .expiresAt(subscription.getExpiresAt())
                .stripeSubscriptionId(subscription.getStripeSubscriptionId())
                .stripeCustomerId(subscription.getStripeCustomerId())
                .build();
    }
}
