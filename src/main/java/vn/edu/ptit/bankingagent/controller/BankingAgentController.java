package vn.edu.ptit.bankingagent.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/agent")
public class BankingAgentController {

    private final ChatClient chatClient;

    public BankingAgentController(ChatClient.Builder chatClientBuilder) {
        // Cấu hình Chat Memory lưu trữ trong RAM
        ChatMemory chatMemory = new vn.edu.ptit.bankingagent.controller.InMemoryChatMemory();

        // Cấu hình Tool an toàn không bị lỗi IDE
        OpenAiChatOptions options = new OpenAiChatOptions();
        options.setFunctions(Set.of("bankTransferTool"));

        // Thiết kế System Prompt cho quy trình Slot Filling
        String systemPrompt = "Bạn là một giao dịch viên ngân hàng cẩn trọng và lịch sự. " +
                "Nhiệm vụ của bạn là hỗ trợ khách hàng chuyển tiền. " +
                "Để thực hiện chuyển tiền, BẠN BẮT BUỘC PHẢI THU THẬP ĐỦ 4 THÔNG TIN: " +
                "1. senderAccountId (Tài khoản nguồn) " +
                "2. receiverAccountNumber (Số tài khoản nhận) " +
                "3. bankCode (Tên ngân hàng nhận) " +
                "4. amount (Số tiền cần chuyển). " +
                "QUY TẮC NGHIÊM NGẶT: " +
                "- Mặc định gán senderAccountId là 'ACC-USER-123' nếu người dùng không cung cấp. " +
                "- NẾU THIẾU bất kỳ thông tin nào trong 3 thông tin còn lại, TUYỆT ĐỐI KHÔNG ĐƯỢC GỌI TOOL. Hãy trả lời để hỏi xin thông tin còn thiếu. " +
                "- CHỈ GỌI TOOL bankTransferTool khi đã nắm chắc chắn và đầy đủ toàn bộ thông tin.";

        this.chatClient = chatClientBuilder
                .defaultSystem(systemPrompt)
                .defaultOptions(options)
                .defaultAdvisors(new MessageChatMemoryAdvisor(chatMemory)) // Kích hoạt bộ nhớ hội thoại
                .build();
    }

    @GetMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(
            @RequestParam(defaultValue = "user-session-1") String chatId,
            @RequestParam String prompt) {

        String agentResponse = chatClient.prompt()
                .user(prompt)
                // Truyền chatId để AI nhớ đúng ngữ cảnh của đoạn chat hiện tại
                .advisors(a -> a.param(MessageChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY, chatId))
                .call()
                .content();

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("prompt", prompt);
        response.put("data", agentResponse);

        return ResponseEntity.ok(response);
    }
}