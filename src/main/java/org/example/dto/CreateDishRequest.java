package org.example.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;

/***
 * 新增菜色請求(管理用)
 */

@Data
public class CreateDishRequest {

    @NotBlank(message = "name不可為空")
    private String name;

    private String description;

    @NotNull(message="price不可為空")
    @Positive(message="price必須為正數")
    private BigDecimal price;

    @NotNull(message="stock不可為空")
    @Positive(message="stock必須為正數")
    private Integer stock;

}
