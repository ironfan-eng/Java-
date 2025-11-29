package com.snackmall.controller;

import com.snackmall.common.Result;
import com.snackmall.entity.IntegralMallProduct;
import com.snackmall.service.AdminPointsService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/points")
public class AdminPointsController {

    private final AdminPointsService adminPointsService;

    public AdminPointsController(AdminPointsService adminPointsService) {
        this.adminPointsService = adminPointsService;
    }

    /**
     * 获取所有积分商品
     */
    @GetMapping
    public Result<List<IntegralMallProduct>> getAllProducts() {
        List<IntegralMallProduct> products = adminPointsService.getAllProducts();
        return Result.success(products);
    }

    /**
     * 根据ID获取积分商品
     */
    @GetMapping("/{id}")
    public Result<IntegralMallProduct> getProductById(@PathVariable Long id) {
        IntegralMallProduct product = adminPointsService.getProductById(id);
        return Result.success(product);
    }

    /**
     * 创建积分商品
     */
    @PostMapping
    public Result<Void> createProduct(@RequestBody IntegralMallProduct product) {
        adminPointsService.createProduct(product);
        return Result.success(null);
    }

    /**
     * 更新积分商品
     */
    @PutMapping("/{id}")
    public Result<Void> updateProduct(@PathVariable Long id, @RequestBody IntegralMallProduct product) {
        product.setId(id);
        adminPointsService.updateProduct(product);
        return Result.success(null);
    }

    /**
     * 删除积分商品
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        adminPointsService.deleteProduct(id);
        return Result.success(null);
    }

    /**
     * 上传图片
     */
    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        try {
            // 获取文件扩展名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // 生成唯一文件名
            String filename = UUID.randomUUID().toString() + extension;

            // 创建上传目录（使用绝对路径）
            Path uploadPath = Paths.get("uploads").toAbsolutePath();
            File uploadDir = uploadPath.toFile();
            if (!uploadDir.exists()) {
                boolean created = uploadDir.mkdirs(); // 创建目录及其父目录
                System.out.println("创建上传目录: " + uploadDir.getAbsolutePath() + " - " + (created ? "成功" : "失败"));
            }

            // 保存文件
            File destFile = new File(uploadDir, filename);
            file.transferTo(destFile);
            System.out.println("文件已保存到: " + destFile.getAbsolutePath());

            // 动态获取服务器基础URL
            String scheme = request.getScheme();             // http
            String serverName = request.getServerName();     // localhost
            int serverPort = request.getServerPort();        // 8080
            String contextPath = request.getContextPath();   // 项目路径
            
            String baseUrl = scheme + "://" + serverName + ":" + serverPort + contextPath;
            String imageUrl = baseUrl + "/images/" + filename;
            
            System.out.println("返回图片URL: " + imageUrl);
            return Result.success(imageUrl);

        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
}
