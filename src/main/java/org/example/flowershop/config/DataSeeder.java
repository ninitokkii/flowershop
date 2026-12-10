package org.example.flowershop.config;

import org.example.flowershop.entity.*;
import org.example.flowershop.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Thêm dữ liệu mẫu khi database còn trống. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final CategoryRepository categories;
    private final ProductRepository products;

    @org.springframework.beans.factory.annotation.Value("${admin.password}")
    private String adminPassword;
    private final AccountRepository accounts;

    public DataSeeder(CategoryRepository categories, ProductRepository products, AccountRepository accounts) {
        this.accounts = accounts;
        this.categories = categories;
        this.products = products;
    }

    @Override
    public void run(String... args) {
        if (!adminPassword.isBlank() && accounts.findByUsername("admin").isEmpty()) {
            Account a = new Account();
            a.setUsername("admin");
            a.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(adminPassword));
            a.setAdmin(true);
            accounts.save(a);
        }
        if (categories.count() > 0) {
            return;
        }
        Category birthday = categories.save(new Category("Hoa sinh nhật"));
        Category opening = categories.save(new Category("Hoa khai trương"));
        add("Bó hồng đỏ", 350000, 10, birthday);
        add("Giỏ hướng dương", 420000, 0, birthday);
        add("Kệ hoa chúc mừng", 900000, 15, opening);
    }

    private void add(String name, double price, int discount, Category category) {
        Product p = new Product();
        p.setProductName(name);
        p.setDescription(name + " được cắm từ hoa tươi trong ngày.");
        p.setPrice(price);
        p.setDiscount(discount);
        p.setStock(20);
        p.setSold(0);
        p.setCategory(category);
        products.save(p);
    }
}
