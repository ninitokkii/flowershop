package org.example.flowershop.websocket;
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
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
/** Chat realtime. Quản trị gửi "mãKhách|nội dung", khách chỉ gửi nội dung. */
@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final ChatMessageRepository messages;
    public ChatWebSocketHandler(ChatMessageRepository messages) { this.messages = messages; }

    @Override
    public void afterConnectionEstablished(WebSocketSession s) throws Exception {
        if (s.getAttributes().get("uid") == null) s.close();
        else sessions.add(s);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession s, CloseStatus status) { sessions.remove(s); }

    @Override
    protected synchronized void handleTextMessage(WebSocketSession s, TextMessage msg) throws Exception {
        boolean admin = Boolean.TRUE.equals(s.getAttributes().get("admin"));
        Integer customer = (Integer) s.getAttributes().get("uid");
        String text = msg.getPayload();
        if (admin) {
            String[] part = text.split("\\|", 2);
            if (part.length < 2 || !part[0].matches("\\d{1,9}")) return;
            customer = Integer.valueOf(part[0]);
            text = part[1];
        }
        if (text.isBlank() || text.length() > 500) return;
        ChatMessage m = new ChatMessage();
        m.setCustomerId(customer);
        m.setFromAdmin(admin);
        m.setContent(text);
        messages.save(m);
        TextMessage out = new TextMessage((admin ? "Shop" : "Khách " + customer) + ": " + text);
        for (WebSocketSession target : sessions) {
            if (Boolean.TRUE.equals(target.getAttributes().get("admin"))
                    || customer.equals(target.getAttributes().get("uid"))) {
                target.sendMessage(out);
            }
        }
    }
}
