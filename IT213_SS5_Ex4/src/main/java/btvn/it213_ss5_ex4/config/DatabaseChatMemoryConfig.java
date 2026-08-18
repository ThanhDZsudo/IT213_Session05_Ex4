package btvn.it213_ss5_ex4.config;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.jdbc.JdbcChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class DatabaseChatMemoryConfig {

    // Khởi tạo ChatMemory sử dụng JdbcTemplate kết nối tới MySQL
    @Bean
    public ChatMemory chatMemory(JdbcTemplate jdbcTemplate) {
        // JdbcChatMemory sẽ tự động tạo bảng (nếu cấu hình) và quản lý CRUD tin nhắn
        return new JdbcChatMemory(jdbcTemplate);
    }
}