package com.redisdemo.service;

import com.redisdemo.entity.Product;
import com.redisdemo.repository.ProductRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.sql.SQLOutput;
import java.time.Duration;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    public ProductService(ProductRepository productRepository, RedisTemplate<String, Object> redisTemplate) {
        this.productRepository = productRepository;
        this.redisTemplate = redisTemplate;
    }
    public Product saveProduct(Product product){
        return productRepository.save(product);
    }
    public Product getproductById(Long id){
        String key = "product: "+id;
        Product cachedProduct = (Product) redisTemplate.opsForValue().get(key);

        if(cachedProduct != null){
            System.out.println("Product From REDIS");
            return  cachedProduct;
        }
        System.out.println("Cached Miss");
        System.out.println("Product From DATABASE");
        Product product = productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product Not Found"));
        redisTemplate.opsForValue().set(key, product, Duration.ofSeconds(60));
        return product;
    }
    public Product updateProduct(Long id, Product updateProduct){
        Product existingProduct = productRepository.findById(id).orElseThrow(()-> new RuntimeException("Product Not Found"));

        existingProduct.setName(updateProduct.getName());
        existingProduct.setPrice(updateProduct.getPrice());
        existingProduct.setCategory(updateProduct.getCategory());
        existingProduct.setDescription(updateProduct.getDescription());

        Product saveProduct = productRepository.save(existingProduct);
        redisTemplate.delete("product: "+id);
        System.out.println("Cache Evicted");

        return saveProduct;
    }
    public void deleteProduct(Long id){
        productRepository.deleteById(id);
        redisTemplate.delete("product:"+id);
    }
    public String testRedis(){
        redisTemplate.opsForValue().set("course", "Redis");
        return redisTemplate.opsForValue().get("course").toString();
    }
}
