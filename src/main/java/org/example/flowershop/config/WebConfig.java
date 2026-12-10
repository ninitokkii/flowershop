package org.example.flowershop.config;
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
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;
/** Chặn trang cần đăng nhập và trang quản trị. */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(guard(false)).addPathPatterns("/checkout", "/PlaceOrder", "/orders",
                "/CancelOrder", "/SubmitReview", "/profilm", "/UpdateProfile", "/ChangePassword", "/chat");
        registry.addInterceptor(guard(true)).addPathPatterns("/Admin/**");
    }

    private HandlerInterceptor guard(boolean adminOnly) {
        return new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object h) throws Exception {
                HttpSession s = req.getSession();
                boolean ok = adminOnly ? Boolean.TRUE.equals(s.getAttribute("admin")) : s.getAttribute("uid") != null;
                if (!ok) res.sendRedirect(req.getContextPath() + "/Login");
                return ok;
            }
        };
    }
}
