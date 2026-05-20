package org.example.b1.controller;

import jakarta.validation.Valid;
import org.example.b1.entity.Product;
import org.example.b1.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    // GET all
    @GetMapping
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    // GET by id
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().<Product>build());
    }

    // POST
    @PostMapping
    public ResponseEntity<Product> createProduct(
            @Valid @RequestBody Product product) {

        Product saved = repository.save(product);

        return ResponseEntity.status(201).body(saved);
    }

    // PUT - update toàn bộ
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody Product newProduct) {

        return repository.findById(id)
                .map(product -> {

                    product.setName(newProduct.getName());
                    product.setPrice(newProduct.getPrice());

                    Product updated = repository.save(product);

                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().<Product>build());
    }

    // PATCH - update một phần
    @PatchMapping("/{id}")
    public ResponseEntity<Product> patchProduct(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {

        return repository.findById(id)
                .map(product -> {

                    // update name
                    if (updates.containsKey("name")) {

                        String name = updates.get("name").toString();

                        if (name.isBlank()) {
                            return ResponseEntity.badRequest()
                                    .<Product>build();
                        }

                        product.setName(name);
                    }

                    // update price
                    if (updates.containsKey("price")) {

                        double price = Double.parseDouble(
                                updates.get("price").toString());

                        if (price <= 0) {
                            return ResponseEntity.badRequest()
                                    .<Product>build();
                        }

                        product.setPrice(price);
                    }

                    Product updated = repository.save(product);

                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().<Product>build());
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {

        return repository.findById(id)
                .map(product -> {

                    repository.delete(product);

                    return ResponseEntity.noContent()
                            .<Void>build();
                })
                .orElse(ResponseEntity.notFound().<Void>build());
    }
}