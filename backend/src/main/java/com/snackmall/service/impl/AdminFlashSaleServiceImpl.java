package com.snackmall.service.impl;

import com.snackmall.dto.FlashSaleProductVO;
import com.snackmall.entity.FlashSaleProduct;
import com.snackmall.entity.Product;
import com.snackmall.mapper.FlashSaleProductMapper;
import com.snackmall.mapper.ProductMapper;
import com.snackmall.service.AdminFlashSaleService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminFlashSaleServiceImpl implements AdminFlashSaleService {

    private final FlashSaleProductMapper flashSaleProductMapper;
    private final ProductMapper productMapper;

    public AdminFlashSaleServiceImpl(FlashSaleProductMapper flashSaleProductMapper,
                                     ProductMapper productMapper) {
        this.flashSaleProductMapper = flashSaleProductMapper;
        this.productMapper = productMapper;
    }

    @Override
    public List<FlashSaleProductVO> getAllFlashSales() {
        System.out.println("Service: 开始查询所有秒杀商品");
        List<FlashSaleProduct> flashSales = flashSaleProductMapper.findAll();
        System.out.println("Service: 从数据库查询到 " + flashSales.size() + " 条秒杀记录");
        
        List<FlashSaleProductVO> result = new ArrayList<>();
        
        for (FlashSaleProduct fs : flashSales) {
            Product product = productMapper.findById(fs.getProductId());
            if (product != null) {
                FlashSaleProductVO vo = new FlashSaleProductVO();
                vo.setFlashSaleId(fs.getId());
                vo.setProductId(product.getId());
                vo.setProductName(product.getName());
                vo.setOriginalPrice(product.getPrice());
                vo.setSalePrice(fs.getSalePrice());
                vo.setImageUrl(product.getImageUrl());
                vo.setDescription(product.getDescription());
                vo.setStock(fs.getStock());
                vo.setStartTime(fs.getStartTime());
                vo.setEndTime(fs.getEndTime());
                vo.setStatus(fs.getStatus());
                result.add(vo);
                System.out.println("Service: 处理商品 - " + product.getName());
            } else {
                System.out.println("Service: 警告 - 秒杀商品ID " + fs.getProductId() + " 对应的商品不存在");
            }
        }
        
        System.out.println("Service: 最终返回 " + result.size() + " 个秒杀商品VO");
        return result;
    }

    @Override
    public void createFlashSale(FlashSaleProduct flashSaleProduct) {
        flashSaleProductMapper.insert(flashSaleProduct);
    }

    @Override
    public void enableFlashSale(Long id) {
        flashSaleProductMapper.updateStatus(id, 1); // 1-进行中
    }

    @Override
    public void disableFlashSale(Long id) {
        flashSaleProductMapper.updateStatus(id, 2); // 2-已结束（下架）
    }

    @Override
    public void deleteFlashSale(Long id) {
        flashSaleProductMapper.deleteById(id);
    }
}
