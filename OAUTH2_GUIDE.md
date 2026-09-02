# Hướng Dẫn Lấy Access Token (OAuth2 Authorization Code Grant)

Tài liệu này hướng dẫn chi tiết các bước xác thực người dùng và lấy OAuth2 / OIDC Access Token từ **Identity Service** (`http://localhost:8001`).

---

## 1. Thông Tin Cấu Hình Xác Thực

### 🔹 Client Credentials (Ứng dụng Client):
- **Client ID**: `oidc-client`
- **Client Secret**: `secret`
- **Authentication Method**: HTTP Basic Auth (`--user 'oidc-client:secret'`)
- **Redirect URI**: `http://127.0.0.1:8080/login/oauth2/code/oidc-client`
- **Scopes**: `openid profile`

### 🔹 User Credentials (Người dùng đăng nhập trên trình duyệt):
- **Username**: `user`
- **Password**: `password`
- **Role**: `ROLE_USER`

---

## 2. Quy Trình 2 Bước

```mermaid
sequenceDiagram
    autonumber
    participant User as Người dùng [Browser]
    participant AuthServer as Identity Service [Port 8001]
    participant Client as Client [cURL / Postman]

    Note over User,AuthServer: Bước 1: Xin cấp Authorization Code
    User->>AuthServer: Mở URL /oauth2/authorize
    AuthServer-->>User: Hiển thị form Login (/login)
    User->>AuthServer: Nhập user/password & Submit
    AuthServer-->>User: Hiển thị màn hình xác nhận quyền (Consent)
    User->>AuthServer: Đồng ý cấp quyền (Approve)
    AuthServer-->>User: 302 Redirect về redirect_uri?code={AUTHORIZATION_CODE}

    Note over Client,AuthServer: Bước 2: Đổi Code lấy Access Token
    Client->>AuthServer: POST /oauth2/token (kèm Basic Auth & code)
    AuthServer-->>Client: Trả về JSON (access_token, id_token, refresh_token)
```

---

### Bước 1: Lấy Authorization Code từ Trình Duyệt

1. Mở trình duyệt web (Chrome, Firefox, Edge, ...) và dán URL sau vào thanh địa chỉ:
   ```text
   http://localhost:8001/oauth2/authorize?response_type=code&client_id=oidc-client&redirect_uri=http://127.0.0.1:8080/login/oauth2/code/oidc-client&scope=openid%20profile
   ```

2. **Đăng nhập**:
   - Giao diện đăng nhập mặc định của Spring Security sẽ xuất hiện.
   - Nhập:
     - **Username**: `user`
     - **Password**: `password`
   - Bấm **Sign in**.

3. **Cấp quyền (Consent Screen)**:
   - Nếu màn hình yêu cầu cấp quyền hiển thị, tích chọn các scope (`openid`, `profile`) và bấm **Submit Consent**.

4. **Lấy mã `code` từ URL redirect**:
   - Trình duyệt sẽ chuyển hướng (redirect) về địa chỉ có dạng:
     ```text
     http://127.0.0.1:8080/login/oauth2/code/oidc-client?code=LoQhA10BkrLvTle2K342fNTDPrHgxhdD-2EX0RankotRyTUFXyLltKuJkLoDnpZ9cAFg2YBq48awPZGg88DybwBVlELMSYpGXGkwyvdufzuz8mRpT8KbxQVpN3Sp3WPv
     ```
   - *(Lưu ý: Nếu port `8080` chưa chạy ứng dụng thì trình duyệt có thể báo "Unable to connect", điều này hoàn toàn bình thường)*.
   - Sao chép toàn bộ giá trị sau tham số `code=` trên thanh địa chỉ của trình duyệt.

---

### Bước 2: Đổi Code Lấy Access Token

Mở Terminal và chạy lệnh cURL bên dưới (thay thế chuỗi `<YOUR_AUTHORIZATION_CODE>` bằng giá trị `code` vừa lấy được ở **Bước 1**):

```bash
curl --location 'http://localhost:8001/oauth2/token' \
--user 'oidc-client:secret' \
--data-urlencode 'grant_type=authorization_code' \
--data-urlencode 'code=<YOUR_AUTHORIZATION_CODE>' \
--data-urlencode 'redirect_uri=http://127.0.0.1:8080/login/oauth2/code/oidc-client'
```

#### Ví dụ với code thực tế:
```bash
curl --location 'http://localhost:8001/oauth2/token' \
--user 'oidc-client:secret' \
--data-urlencode 'grant_type=authorization_code' \
--data-urlencode 'code=LoQhA10BkrLvTle2K342fNTDPrHgxhdD-2EX0RankotRyTUFXyLltKuJkLoDnpZ9cAFg2YBq48awPZGg88DybwBVlELMSYpGXGkwyvdufzuz8mRpT8KbxQVpN3Sp3WPv' \
--data-urlencode 'redirect_uri=http://127.0.0.1:8080/login/oauth2/code/oidc-client'
```

---

## 3. Kết Quả Trả Về (Sample Response)

Nếu thành công, server sẽ trả về mã `200 OK` kèm dữ liệu JSON:

```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIs...",
  "refresh_token": "gV3r3c...",
  "scope": "openid profile",
  "id_token": "eyJhbGciOiJSUzI1NiIs...",
  "token_type": "Bearer",
  "expires_in": 299
}
```

---

## 4. Các Lưu Ý Quan Trọng

1. **Mã `code` chỉ sử dụng 1 lần (Single-use)**: Mỗi Authorization Code chỉ có thể dùng để đổi token đúng 1 lần. Nếu gọi lại lệnh cURL lần 2 với cùng code cũ, server sẽ báo lỗi `[invalid_grant]`.
2. **Thời hạn của `code` (TTL)**: Mã `code` hết hạn sau thời gian rất ngắn (khoảng 5 phút). Cần thực hiện Bước 2 ngay sau khi có code từ Bước 1.
3. **Khớp `redirect_uri`**: `redirect_uri` ở Bước 2 bắt buộc phải giống chính xác 100% với `redirect_uri` đã khai báo ở Bước 1.
4. **Client Authentication**: Tham số `--user 'oidc-client:secret'` gửi Client ID & Client Secret qua HTTP Basic Auth Header (`Authorization: Basic b2lkYy1jbGllbnQ6c2VjcmV0`), là bắt buộc theo cấu hình `CLIENT_SECRET_BASIC`.
