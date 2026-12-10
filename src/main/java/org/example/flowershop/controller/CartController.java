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
/** Giỏ hàng (lưu trong session) và đặt hàng. */
@Controller
public class CartController {
    public record Line(Product product, int qty) { }
    private final ProductService service;
    private final OrderService orderService;

    public CartController(ProductService service, OrderService orderService) {
        this.service = service;
        this.orderService = orderService;
    }

    @GetMapping({"/cart", "/checkout"})
    public String view(HttpSession s, Model model) {
        List<Line> lines = new ArrayList<>();
        cart(s).entrySet().removeIf(e -> service.findById(e.getKey()) == null);
        cart(s).forEach((id, qty) -> lines.add(new Line(service.findById(id), qty)));
        model.addAttribute("lines", lines);
        model.addAttribute("total", lines.stream().mapToDouble(l -> l.product().getFinalPrice() * l.qty()).sum());
        return "view/cart";
    }

    @PostMapping("/AddToCart")
    public String add(@RequestParam Integer id, @RequestParam int qty, HttpSession s) {
        if (qty > 0 && qty <= 1000) cart(s).merge(id, qty, Integer::sum);
        return "redirect:/cart";
    }

    @PostMapping("/UpdateCart")
    public String update(@RequestParam Integer id, @RequestParam int qty, HttpSession s) {
        if (qty > 0) cart(s).put(id, qty);
        else cart(s).remove(id);
        return "redirect:/cart";
    }

    @PostMapping("/PlaceOrder")
    public String place(@RequestParam String address, @RequestParam String phone, @RequestParam String payment,
            @RequestParam(defaultValue = "") String code, HttpSession s, RedirectAttributes ra) {
        try {
            ShopOrder o = orderService.place((Integer) s.getAttribute("uid"), cart(s), address, phone, payment, code);
            cart(s).clear();
            ra.addFlashAttribute("msg", "Đặt hàng thành công"
                    + ("BANK".equals(payment) ? ". Nội dung chuyển khoản: DH" + o.getId() : ""));
            return "redirect:/orders";
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("msg", e.getMessage());
            return "redirect:/cart";
        }
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, Integer> cart(HttpSession s) {
        if (s.getAttribute("cart") == null) s.setAttribute("cart", new LinkedHashMap<Integer, Integer>());
        return (Map<Integer, Integer>) s.getAttribute("cart");
    }
}
