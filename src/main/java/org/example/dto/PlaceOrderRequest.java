package org.example.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/***
 * 下訂請求
 */
@Data
public class PlaceOrderRequest {

    @NotBlank(message="userId不可為空")
    private String userId;

    @NotBlank(message="dishId不可為空")
    private Long dishId;

    @NotNull(message = "quantity不可為空")
    @Min(value=1,message="quantity至少為1")
    private Integer quantity;

}
