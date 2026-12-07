package org.example.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.PositiveOrZero;

/***
 * 重設庫存請求(壓測前使用)
 */
@Data
public class ResetStockRequest {

    @NotNull(message = "dishId不可為空")
    private Long dishId;

    @NotNull(message="stock不可為空")
    @PositiveOrZero(message="stock不可為負數")
    private Integer stock;

}
