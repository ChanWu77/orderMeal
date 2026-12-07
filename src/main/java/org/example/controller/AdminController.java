package org.example.controller;

import org.example.dto.CreateDishRequest;
import org.example.dto.ResetStockRequest;
import org.example.dto.VerifyResponse;
import org.example.entity.Dish;
import org.example.service.AdminService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/***
 * 管理/壓測準備端點。-建立菜色-重設庫存(壓測前，對應50/200/500/1000情境)-超賣情境(壓測後)
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/dish")
    public Dish createDish(@Valid @RequestBody CreateDishRequest request){
        return adminService.createDish(request);
    }

    @PostMapping("/reset")
    public Dish reset(@Valid @RequestBody ResetStockRequest request){
        return adminService.resetStock(request.getDishId(),request.getStock());
    }

    @GetMapping("/verify")
    public VerifyResponse verify(@RequestParam Long dishId){
        return adminService.verify(dishId);
    }
}
