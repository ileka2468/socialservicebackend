package com.bridgepointsocialservices.bps_backend.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerPortalSessionRequest {
    private String customerId;
    private String returnUrl;
}
