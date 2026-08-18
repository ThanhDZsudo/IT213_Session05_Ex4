package btvn.it213_ss5_ex4.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/booking")
public class BookingController {

    private final ChatClient chatClient;

    // Tiêm ChatMemory (là bean JdbcChatMemory từ Config) vào Controller
    public BookingController(ChatClient.Builder builder, ChatMemory chatMemory) {
        this.chatClient = builder
                .defaultSystem("Bạn là trợ lý đặt phòng chuyên nghiệp của R-Hotels.")
                // Gắn Advisor để tự động xử lý lưu/tải lịch sử chat từ Database
                .defaultAdvisors(new MessageChatMemoryAdvisor(chatMemory))
                .build();
    }

    @GetMapping("/chat")
    public ResponseEntity<Map<String, String>> chatWithAgent(
            @RequestParam String message,
            @RequestParam(required = false) String conversationId) {

        // Logic phòng thủ: Tự động khởi tạo UUID nếu lượt chat đầu tiên không có conversationId
        String activeConversationId = (conversationId == null || conversationId.trim().isEmpty())
                ? UUID.randomUUID().toString()
                : conversationId;

        // Gọi AI, gán conversationId vào Context để MessageChatMemoryAdvisor biết cần lưu cho user nào
        String response = this.chatClient.prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param(
                        MessageChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY,
                        activeConversationId
                ))
                .call()
                .content();

        // Trả về cả câu trả lời của AI và conversationId để Client lưu lại trạng thái
        return ResponseEntity.ok(Map.of(
                "conversationId", activeConversationId,
                "response", response
        ));
    }
}