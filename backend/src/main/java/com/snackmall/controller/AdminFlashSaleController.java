package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.dto.FlashSaleProductVO;
import com.snackmall.entity.FlashSaleProduct;
import com.snackmall.service.AdminFlashSaleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/flash-sale")
public class AdminFlashSaleController {

    private final AdminFlashSaleService adminFlashSaleService;

    public AdminFlashSaleController(AdminFlashSaleService adminFlashSaleService) {
        this.adminFlashSaleService = adminFlashSaleService;
    }

    /**
     * 获取所有秒杀商品
     */
    @GetMapping
    public Result<List<FlashSaleProductVO>> getAllFlashSales() {
        System.out.println("========== 管理端：获取所有秒杀商品 ==========");
        List<FlashSaleProductVO> flashSales = adminFlashSaleService.getAllFlashSales();
        System.out.println("查询到的秒杀商品数量: " + flashSales.size());
        return Result.success(flashSales);
    }

    /**
     * 创建秒杀商品
     */
    @PostMapping
    public Result<Void> createFlashSale(@RequestBody FlashSaleProduct flashSaleProduct) {
        adminFlashSaleService.createFlashSale(flashSaleProduct);
        return Result.success(null);
    }

    /**
     * 上架秒杀商品
     */
    @PutMapping("/{id}/enable")
    public Result<Void> enableFlashSale(@PathVariable Long id) {
        adminFlashSaleService.enableFlashSale(id);
        return Result.success(null);
    }

    /**
     * 下架秒杀商品
     */
    @PutMapping("/{id}/disable")
    public Result<Void> disableFlashSale(@PathVariable Long id) {
        adminFlashSaleService.disableFlashSale(id);
        return Result.success(null);
    }

    /**
     * 删除秒杀商品
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteFlashSale(@PathVariable Long id) {
        adminFlashSaleService.deleteFlashSale(id);
        return Result.success(null);
    }
}
