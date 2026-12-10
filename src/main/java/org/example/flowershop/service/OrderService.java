package org.example.flowershop.service;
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
/** Đặt, hủy và chuyển trạng thái đơn. Lỗi sẽ rollback toàn bộ. */
@Service
@Transactional
public class OrderService {
    private final ProductRepository products;
    private final ShopOrderRepository orders;
    private final CouponRepository coupons;

    public OrderService(ProductRepository products, ShopOrderRepository orders, CouponRepository coupons) {
        this.products = products;
        this.orders = orders;
        this.coupons = coupons;
    }

    public ShopOrder place(Integer accountId, Map<Integer, Integer> cart, String address,
            String phone, String payment, String code) {
        if (cart.isEmpty()) throw new IllegalStateException("Giỏ hàng đang trống");
        ShopOrder order = new ShopOrder();
        order.setAccountId(accountId);
        order.setAddress(address);
        order.setPhone(phone);
        order.setPayment(payment);
        double total = 0;
        for (var line : cart.entrySet()) {
            Product p = products.findById(line.getKey())
                    .orElseThrow(() -> new IllegalStateException("Sản phẩm không còn bán"));
            OrderDetail d = new OrderDetail();
            d.setProductId(p.getProductId());
            d.setProductName(p.getProductName());
            d.setQuantity(line.getValue());
            d.setPrice(p.getFinalPrice());
            order.getItems().add(d);
            total += d.getPrice() * d.getQuantity();
            if (products.take(p.getProductId(), line.getValue()) == 0) {
                throw new IllegalStateException("Không đủ hàng: " + d.getProductName());
            }
        }
        if (!code.isBlank()) {
            String key = code.trim().toUpperCase();
            Coupon c = coupons.findById(key).orElseThrow(() -> new IllegalStateException("Mã giảm giá không đúng"));
            int percent = c.getPercent();
            if (coupons.use(key) == 0) throw new IllegalStateException("Mã giảm giá đã hết lượt");
            total = total * (100 - percent) / 100;
        }
        order.setTotal(total);
        return orders.save(order);
    }

    /** Chỉ hủy được đơn đang chờ; hủy xong hoàn lại kho. */
    public void cancel(ShopOrder order) {
        if (orders.move(order.getId(), "PENDING", "CANCELLED") == 1) {
            order.getItems().forEach(d -> products.take(d.getProductId(), -d.getQuantity()));
        }
    }

    /** PENDING -> SHIPPING -> DONE */
    public void advance(Integer id) {
        if (orders.move(id, "PENDING", "SHIPPING") == 0) orders.move(id, "SHIPPING", "DONE");
    }
}
