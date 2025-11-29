package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.dto.DailySalesDTO;
import com.snackmall.dto.UserGrowthDTO;
import com.snackmall.entity.Product;
import com.snackmall.service.AdminStatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/stat")
public class AdminStatController {

    private final AdminStatService adminStatService;

    public AdminStatController(AdminStatService adminStatService) {
        this.adminStatService = adminStatService;
    }

    /**
     * 日销售额：最近 days 天（默认 7 天），包含日期、总金额、订单数
     */
    @GetMapping("/sales/daily")
    public Result<List<DailySalesDTO>> dailySales(@RequestParam(defaultValue = "7") int days) {
        return Result.success(adminStatService.dailySales(days));
    }

    /**
     * 热销商品：按销量倒序取前 limit 个（默认 10 个）
     */
    @GetMapping("/product/hot")
    public Result<List<Product>> hotProducts(@RequestParam(defaultValue = "10") int limit) {
        return Result.success(adminStatService.hotProducts(limit));
    }

    /**
     * 用户增长趋势：最近 days 天每天新增用户数（默认 7 天）
     */
    @GetMapping("/user/growth")
    public Result<List<UserGrowthDTO>> userGrowth(@RequestParam(defaultValue = "7") int days) {
        return Result.success(adminStatService.userGrowth(days));
    }
}
