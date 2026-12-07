package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/***
 * 菜色(菜單)回應dto，供快取與前端使用
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DishDto {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer totalStock;
    private Integer availableStock;
}
