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
/** Trang chat và lịch sử tin nhắn. */
@Controller
public class ChatApiController {
    private final ChatMessageRepository messages;
    public ChatApiController(ChatMessageRepository messages) { this.messages = messages; }

    @GetMapping("/chat")
    public String page() { return "view/chat"; }

    @GetMapping("/ChatAPI")
    @ResponseBody
    public List<ChatMessage> history(@RequestParam(required = false) Integer customerId, HttpSession s) {
        Integer uid = (Integer) s.getAttribute("uid");
        if (uid == null) return List.of();
        boolean admin = Boolean.TRUE.equals(s.getAttribute("admin"));
        return messages.findByCustomerIdOrderById(admin ? customerId : uid); // khách chỉ xem của mình
    }
}
