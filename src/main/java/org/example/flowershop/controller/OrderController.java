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
/** Lịch sử đơn, hủy đơn, đánh giá. */
@Controller
public class OrderController {
    private final ShopOrderRepository orders;
    private final ReviewRepository reviews;
    private final OrderService service;

    public OrderController(ShopOrderRepository orders, ReviewRepository reviews, OrderService service) {
        this.orders = orders;
        this.reviews = reviews;
        this.service = service;
    }

    @GetMapping("/orders")
    public String list(HttpSession s, Model model) {
        model.addAttribute("orders", orders.findByAccountIdOrderByIdDesc((Integer) s.getAttribute("uid")));
        return "view/orders";
    }

    @PostMapping("/CancelOrder")
    public String cancel(@RequestParam Integer id, HttpSession s) {
        orders.findById(id).filter(o -> o.getAccountId().equals(s.getAttribute("uid"))).ifPresent(service::cancel);
        return "redirect:/orders";
    }

    @PostMapping("/SubmitReview")
    public String review(@RequestParam Integer productId, @RequestParam int rating,
            @RequestParam String comment, HttpSession s, RedirectAttributes ra) {
        Integer uid = (Integer) s.getAttribute("uid");
        if (rating >= 1 && rating <= 5 && comment.length() <= 500
                && orders.existsByAccountIdAndStatusAndItems_ProductId(uid, "DONE", productId)) {
            Review r = new Review();
            r.setProductId(productId);
            r.setAuthor((String) s.getAttribute("name"));
            r.setRating(rating);
            r.setComment(comment);
            reviews.save(r);
        } else {
            ra.addFlashAttribute("msg", "Chỉ đánh giá được hoa bạn đã nhận");
        }
        return "redirect:/ProductDetail?id=" + productId;
    }
}
