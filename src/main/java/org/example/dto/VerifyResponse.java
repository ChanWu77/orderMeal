package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/***
 * 超賣驗證回應。若successfulQuantity > initialStock 代表超賣(oversell=true)
 */
@Data
@Builder
@AllArgsConstructor
public class VerifyResponse {

    private Long dishId;
    private String dishName;
    private int initialStock;
    private int availableStock;
    private long successfulQuantity;
    private boolean oversell;
    private String message;
}
