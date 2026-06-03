# Phân tích nguyên nhân JWT không hợp lệ trong hệ thống Đặt vé rạp phim

## Mô tả vấn đề

Khi chạy chương trình `MovieTicketJwtExample`, hệ thống hiển thị thông báo:

```text
Invalid JWT
```

Mặc dù JWT đã được tạo thành công, quá trình xác thực (verify) token lại thất bại. Nguyên nhân xuất phát từ việc sử dụng hai Secret Key khác nhau trong quá trình ký và xác thực JWT.

---

## Phân tích quy trình tạo JWT

Đầu tiên, chương trình tạo một Secret Key:

```java
Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
```

Key này được sử dụng để ký JWT:

```java
String jwtToken = Jwts.builder()
        .setClaims(claims)
        .setSubject("user@movieticket.com")
        .setIssuedAt(now)
        .setExpiration(expiration)
        .signWith(key, SignatureAlgorithm.HS256)
        .compact();
```

Trong bước này, thư viện JJWT tạo chữ ký số (Signature) dựa trên:

- Header
- Payload (Claims)
- Secret Key `key`

JWT được tạo ra có dạng:

```text
Header.Payload.Signature
```

---

## Phân tích quy trình xác thực JWT

Sau khi tạo token, chương trình lại sinh ra một Secret Key mới:

```java
Key differentKey = Keys.secretKeyFor(SignatureAlgorithm.HS256);
```

Đây là một key hoàn toàn khác với key đã dùng để ký token.

Tiếp theo, chương trình sử dụng key mới này để xác thực:

```java
Jwts.parserBuilder()
        .setSigningKey(differentKey)
        .build()
        .parseClaimsJws(jwtToken);
```

Do `differentKey` không phải là key đã dùng để tạo chữ ký ban đầu nên việc xác thực thất bại.

---

## Nguyên nhân JWT không hợp lệ

Mỗi lần gọi:

```java
Keys.secretKeyFor(SignatureAlgorithm.HS256);
```

thư viện sẽ sinh ra một Secret Key ngẫu nhiên mới.

Ví dụ:

| Chức năng | Secret Key |
|------------|------------|
| Ký JWT | ABC123 |
| Xác thực JWT | XYZ789 |

Khi parser kiểm tra chữ ký:

1. Lấy Header và Payload từ token.
2. Tính toán lại Signature bằng Secret Key dùng để xác thực.
3. So sánh Signature vừa tính với Signature trong token.

Trong trường hợp này:

```text
ABC123 ≠ XYZ789
```

nên Signature không khớp.

Kết quả là JWT bị xem là không hợp lệ và hệ thống phát sinh lỗi xác thực.

---

## Liên hệ với nguyên lý hoạt động của JWT

Đối với thuật toán HS256, chữ ký được tạo theo công thức:

```text
HMACSHA256(
    base64Url(Header) + "." + base64Url(Payload),
    SecretKey
)
```

Khi xác thực JWT, hệ thống phải sử dụng đúng Secret Key đã dùng để ký token. Nếu sử dụng một key khác, dù Header và Payload không thay đổi thì chữ ký tạo ra cũng sẽ khác hoàn toàn.

Do đó:

```text
Key ký JWT phải giống Key xác thực JWT
```

Nếu không, token sẽ bị từ chối vì không thể chứng minh được tính toàn vẹn và tính xác thực của dữ liệu.

---

## Kết luận

Nguyên nhân dẫn đến lỗi `Invalid JWT` là chương trình đã ký JWT bằng biến `key` nhưng lại xác thực bằng biến `differentKey`. Vì hai Secret Key này khác nhau nên chữ ký số không thể được xác minh thành công. Trong JWT sử dụng thuật toán HS256, Secret Key dùng để xác thực bắt buộc phải là chính Secret Key đã dùng để ký token. Đây là cơ chế giúp JWT đảm bảo tính toàn vẹn dữ liệu và ngăn chặn việc giả mạo token.