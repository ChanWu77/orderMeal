package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/***
 * 下訂回應
 */
@Data
@Builder
@AllArgsConstructor
public class PlaceOrderResponse {

    private Long orderId;
    private String status;
    private Long remainingStock;
}
