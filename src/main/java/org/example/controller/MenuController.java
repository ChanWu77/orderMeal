package org.example.controller;

import org.example.dto.DishDto;
import org.example.service.StockService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/***
 * 菜單查詢(讀路徑走redis快取)
 */
@RestController
@RequestMapping("/api")
public class MenuController {

    private final StockService stockService;

    public MenuController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping("/menu")
    public List<DishDto> menu(){
        return stockService.getMenu();
    }

    @GetMapping("/dishes/{id}")
    public DishDto dish(@PathVariable Long id){
        return stockService.getDish(id);
    }


}
