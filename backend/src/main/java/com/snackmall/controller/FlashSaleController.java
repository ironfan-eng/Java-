package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.dto.FlashSaleProductVO;
import com.snackmall.service.FlashSaleService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flash-sale")
public class FlashSaleController {

    private final FlashSaleService flashSaleService;

    public FlashSaleController(FlashSaleService flashSaleService) {
        this.flashSaleService = flashSaleService;
    }

    /**
     * 获取当前进行中的秒杀商品列表
     */
    @GetMapping("/active")
    public Result<List<FlashSaleProductVO>> getActiveFlashSales() {
        List<FlashSaleProductVO> flashSales = flashSaleService.getActiveFlashSales();
        return Result.success(flashSales);
    }

    /**
     * 购买秒杀商品（生成待付款订单）
     * @return 订单ID
     */
    @PostMapping("/buy")
    public Result<Long> buyFlashSaleProduct(@RequestBody Map<String, Object> params, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        Long flashSaleId = Long.valueOf(params.get("flashSaleId").toString());
        Integer quantity = Integer.valueOf(params.get("quantity").toString());
        
        Long orderId = flashSaleService.buyFlashSaleProduct(userId, flashSaleId, quantity);
        return Result.success(orderId);
    }
}
