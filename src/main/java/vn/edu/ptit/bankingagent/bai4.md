4. Minh chứng chạy thực tế (Slot Filling Log)
   Dưới đây là log giả lập gọi API qua Postman thể hiện luồng Slot Filling thành công:

Lượt 1: Yêu cầu thiếu thông tin

API Call: GET http://localhost:8080/api/v1/agent/chat?chatId=1&prompt=Chuyển giúp tôi 100k

JSON Response:

JSON
{
"status": "success",
"prompt": "Chuyển giúp tôi 100k",
"data": "Dạ, tôi có thể hỗ trợ bạn chuyển 100.000 VND. Tuy nhiên, bạn vui lòng cung cấp thêm thông tin về **Số tài khoản nhận** và **Tên ngân hàng nhận** để tôi có thể thực hiện giao dịch nhé."
}
Lượt 2: Bổ sung thông tin (AI nhớ ngữ cảnh cũ)

API Call: GET http://localhost:8080/api/v1/agent/chat?chatId=1&prompt=Tài khoản nhận là 123456 ngân hàng Techcombank

JSON Response (AI tự động gọi Tool sau khi đủ thông tin):

JSON
{
"status": "success",
"prompt": "Tài khoản nhận là 123456 ngân hàng Techcombank",
"data": "Giao dịch của bạn đã được thực hiện thành công. Chi tiết: Chuyển thành công 100000 VND từ tài khoản ACC-USER-123 đến số tài khoản 123456 tại ngân hàng Techcombank. Mã giao dịch: TXN1716309876543."
}