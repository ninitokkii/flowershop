package org.example.flowershop.controller;
import java.util.*;
import org.example.flowershop.entity.*;
import org.example.flowershop.repository.*;
import org.example.flowershop.service.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.*;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.transaction.annotation.Transactional;
/** Quản trị sản phẩm, danh mục, đơn, khách hàng, mã giảm giá. */
@Controller
@RequestMapping("/Admin")
public class AdminController {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ShopOrderRepository orders;
    private final AccountRepository accounts;
    private final CouponRepository coupons;
    private final OrderService service;

    public AdminController(ProductRepository products, CategoryRepository categories, ShopOrderRepository orders,
            AccountRepository accounts, CouponRepository coupons, OrderService service) {
        this.products = products;
        this.categories = categories;
        this.orders = orders;
        this.accounts = accounts;
        this.coupons = coupons;
        this.service = service;
    }

    @GetMapping
    public String dashboard(@RequestParam(required = false) Integer edit, Model model) {
        model.addAttribute("p", edit == null ? new Product() : products.findById(edit).orElse(new Product()));
        model.addAttribute("products", products.findAll());
        model.addAttribute("orders", orders.findAll());
        model.addAttribute("accounts", accounts.findAll());
        model.addAttribute("coupons", coupons.findAll());
        return "view/admin";
    }

    @PostMapping("/SaveProduct")
    public String save(@RequestParam(required = false) Integer id, @RequestParam String name,
            @RequestParam String description, @RequestParam double price, @RequestParam int stock,
            @RequestParam int discount, @RequestParam Integer categoryId, RedirectAttributes ra) {
        if (name.isBlank() || price < 0 || stock < 0 || discount < 0 || discount > 100) {
            ra.addFlashAttribute("msg", "Dữ liệu sản phẩm không hợp lệ");
            return "redirect:/Admin";
        }
        Product p = id == null ? new Product() : products.findById(id).orElseThrow();
        if (p.getSold() == null) p.setSold(0);
        p.setProductName(name);
        p.setDescription(description);
        p.setPrice(price);
        p.setStock(stock);
        p.setDiscount(discount);
        p.setCategory(categories.findById(categoryId).orElseThrow());
        products.save(p);
        return "redirect:/Admin";
    }

    @PostMapping("/DeleteProduct")
    public String delete(@RequestParam Integer id) {
        products.deleteById(id);
        return "redirect:/Admin";
    }

    @PostMapping("/Category")
    public String category(@RequestParam String name) {
        if (!name.isBlank()) categories.save(new Category(name.trim()));
        return "redirect:/Admin";
    }

    @PostMapping("/Order")
    public String order(@RequestParam Integer id, @RequestParam String action) {
        if ("cancel".equals(action)) orders.findById(id).ifPresent(service::cancel);
        else service.advance(id);
        return "redirect:/Admin";
    }

    @PostMapping("/Coupon")
    public String coupon(@RequestParam String code, @RequestParam int percent, @RequestParam int quantity) {
        if (!code.isBlank() && percent > 0 && percent <= 100 && quantity >= 0) {
            Coupon c = new Coupon();
            c.setCode(code.trim().toUpperCase());
            c.setPercent(percent);
            c.setQuantity(quantity);
            coupons.save(c);
        }
        return "redirect:/Admin";
    }
}
