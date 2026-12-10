package org.example.flowershop.service;

import java.util.List;
import org.example.flowershop.entity.*;
import org.example.flowershop.repository.*;
import org.springframework.stereotype.Service;

/** Nghiệp vụ về sản phẩm và danh mục. */
@Service
public class ProductService {
    private final ProductRepository products;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    public List<Category> findCategories() {
        return categories.findAll();
    }

    /** categoryId = null nghĩa là lấy tất cả. */
    public List<Product> findByCategory(Integer categoryId) {
        return categoryId == null ? products.findAll() : products.findByCategory_CategoryId(categoryId);
    }

    public List<Product> search(String keyword) {
        return products.findByProductNameContainingIgnoreCase(keyword.trim());
    }

    /** Trả về null nếu không tìm thấy. */
    public Product findById(Integer id) {
        return products.findById(id).orElse(null);
    }
}
