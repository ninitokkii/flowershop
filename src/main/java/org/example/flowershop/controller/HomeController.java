package org.example.flowershop.controller;

import java.util.List;
import org.example.flowershop.entity.Product;
import org.example.flowershop.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/** Trang chủ, danh mục, tìm kiếm, chi tiết và API sản phẩm. */
@Controller
public class HomeController {
    private final ProductService service;
    private final org.example.flowershop.repository.ReviewRepository reviews;

    public HomeController(ProductService service, org.example.flowershop.repository.ReviewRepository reviews) {
        this.reviews = reviews;
        this.service = service;
    }

    @GetMapping({"/", "/index", "/home"})
    public String home(Model model) {
        return list(model, service.findByCategory(null));
    }

    @GetMapping({"/Category", "/category"})
    public String category(@RequestParam("id") Integer id, Model model) {
        return list(model, service.findByCategory(id));
    }

    @GetMapping({"/Search", "/search"})
    public String search(@RequestParam(name = "keyword", defaultValue = "") String keyword, Model model) {
        model.addAttribute("keyword", keyword);
        return list(model, service.search(keyword));
    }

    @GetMapping("/ProductDetail")
    public String detail(@RequestParam("id") Integer id, Model model) {
        Product product = service.findById(id);
        if (product == null) {
            return "redirect:/";
        }
        model.addAttribute("product", product);
        model.addAttribute("reviews", reviews.findByProductId(id));
        model.addAttribute("categories", service.findCategories());
        return "view/detail";
    }

    @GetMapping({"/api/products", "/api/category"})
    @ResponseBody
    public List<Product> api(@RequestParam(name = "id", required = false) Integer id) {
        return service.findByCategory(id);
    }

    /** Phần dùng chung của các trang danh sách. */
    private String list(Model model, List<Product> products) {
        model.addAttribute("products", products);
        model.addAttribute("categories", service.findCategories());
        return "view/index";
    }
}
