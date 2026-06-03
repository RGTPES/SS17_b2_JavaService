# Phần 1 - Phân tích logic JwtAuthenticationFilter

Trong đoạn mã ban đầu, `JwtAuthenticationFilter` đã lấy JWT từ header
`Authorization` theo định dạng `Bearer Token`. Tuy nhiên, filter lại gọi
`tokenProvider.validateToken(jwt, null)` ngay sau khi lấy được token.

Theo cách cài đặt `JwtTokenProvider` trong bài học, phương thức
`validateToken` cần nhận cả JWT và một đối tượng `UserDetails`. Đối tượng
`UserDetails` được dùng để so sánh username trong token với username của
người dùng đã được tải từ hệ thống, ví dụ:

```java
username.equals(userDetails.getUsername())
```

Vì filter truyền `null` thay cho `UserDetails`, phương thức `validateToken`
không có đủ dữ liệu để kiểm tra username. Khi đó, phương thức có thể trả về
`false` hoặc phát sinh lỗi `NullPointerException` nếu gọi
`userDetails.getUsername()`. Lỗi này làm cho đoạn tải thông tin người dùng
không được thực hiện và người dùng không được xác thực dù JWT gửi lên là hợp
lệ.

Ngoài ra, mã ban đầu chỉ tải `UserDetails` nhưng chưa tạo đối tượng
`UsernamePasswordAuthenticationToken` và chưa lưu đối tượng xác thực vào
`SecurityContextHolder`. Vì vậy Spring Security vẫn xem request là chưa đăng
nhập và có thể trả về lỗi `403 Forbidden` khi truy cập API được bảo vệ.

Luồng xử lý đúng là lấy JWT, lấy username từ JWT, dùng username để tải
`UserDetails`, sau đó gọi `validateToken(jwt, userDetails)`. Nếu token hợp lệ,
filter cần tạo `Authentication` với các quyền của người dùng và đặt
`Authentication` vào `SecurityContextHolder` trước khi request đi tiếp qua
chuỗi filter.
