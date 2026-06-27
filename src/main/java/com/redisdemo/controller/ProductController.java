package com.redisdemo.controller;

import com.redisdemo.entity.Product;
import com.redisdemo.service.ProductService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService){
        this.productService = productService;
    }
    @PostMapping
    public Product saveProduct(@RequestBody Product product){
        return productService.saveProduct(product);
    }

    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id){
        return productService.getproductById(id);
    }
    @GetMapping("/test")
    public String testRedis(){
        return productService.testRedis();
    }
}
