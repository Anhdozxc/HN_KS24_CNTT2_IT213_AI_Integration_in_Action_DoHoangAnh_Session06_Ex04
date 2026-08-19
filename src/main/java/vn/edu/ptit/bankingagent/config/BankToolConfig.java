package vn.edu.ptit.bankingagent.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
public class BankToolConfig {

    public record TransferRequest(String senderAccountId, String receiverAccountNumber, String bankCode, double amount) {}
    public record TransferResponse(String status, String transactionId, String message) {}

    @Bean
    @Description("Thực hiện lệnh chuyển khoản ngân hàng. Chỉ được gọi khi đã có đầy đủ 4 tham số: senderAccountId, receiverAccountNumber, bankCode, amount.")
    public Function<TransferRequest, TransferResponse> bankTransferTool() {
        return request -> {
            String responseMsg = String.format("Chuyển thành công %.0f VND từ tài khoản %s đến số tài khoản %s tại ngân hàng %s.",
                    request.amount(), request.senderAccountId(), request.receiverAccountNumber(), request.bankCode());
            return new TransferResponse("SUCCESS", "TXN" + System.currentTimeMillis(), responseMsg);
        };
    }
}