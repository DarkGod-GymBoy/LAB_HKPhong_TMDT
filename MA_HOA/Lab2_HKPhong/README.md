# BÁO CÁO THỰC HÀNH AN TOÀN VÀ BẢO MẬT THÔNG TIN

## LAB 2 – Mã hóa đối xứng hiện đại

## 1. Thông tin sinh viên

- **Họ tên:** Huỳnh Khánh Phong
- **MSSV:** 1150070034
- **Tên bài lab:** LAB 2 – Mã hóa đối xứng hiện đại
- **Ngôn ngữ và giao diện:** Java 17+, Swing; Python 3, Tkinter cho bài AES-CBC
- **Công cụ và thư viện:** Maven, SQL Server JDBC, Bouncy Castle, Python `cryptography`

## 2. Mục tiêu và nội dung thực hiện

Xây dựng ứng dụng minh họa các thuật toán mã hóa đối xứng, hỗ trợ mã hóa/giải mã văn bản, lưu bản mã và kết nối SQL Server cho chức năng tài khoản, lịch sử.

- **DES-CBC:** khóa 8 byte, IV ngẫu nhiên 8 byte, đệm PKCS5.
- **TripleDES-CBC:** khóa 24 byte, IV ngẫu nhiên 8 byte, đệm PKCS5.
- **AES-GCM:** tạo khóa AES-256 từ mật khẩu bằng PBKDF2-HMAC-SHA256; dùng salt và nonce ngẫu nhiên.
- **RC4:** mã hóa byte UTF-8 và hiển thị bản mã dạng HEX.
- **Twofish-CBC:** dùng thư viện Bouncy Castle, IV 16 byte.
- **AES-CTR:** khóa 32 byte và nonce 12 byte; hỗ trợ tạo khóa/nonce và lưu nonce cùng bản mã.
- **AES-256-CBC bằng Python:** giao diện Tkinter, đệm PKCS7 và lưu IV cùng bản mã.

## 3. Chức năng đã xây dựng

- Menu chính mở các form riêng cho DES, TripleDES, AES-GCM, RC4, Twofish và AES-CTR.
- Các form mã hóa hỗ trợ Encrypt, Decrypt và mở/lưu dữ liệu dạng văn bản.
- Form AES-GCM hỗ trợ Register/Login qua SQL Server. Mật khẩu tài khoản được lưu bằng salt và PBKDF2-HMAC-SHA256; sau khi đăng nhập có thể mã hóa/giải mã AES.
- Form kết nối SQL Server và form xem lịch sử thao tác. Lịch sử ghi thuật toán, thao tác, username nếu có và độ dài đầu vào/đầu ra; không lưu bản rõ hoặc khóa.
- Ứng dụng Python AES-CBC hỗ trợ tạo khóa/IV, mã hóa/giải mã và lưu/mở tệp.

Mã Java nằm trong package `week_02`; `frm_Menu` là điểm khởi chạy. Các script SQL nằm trong `src/main/resources/03_SQL_SERVER/`.

## 4. Kết quả mẫu và định dạng dữ liệu

| Thuật toán | Khóa và IV/nonce | Định dạng bản mã |
|---|---|---|
| DES-CBC | Khóa 8 byte, IV 8 byte | Base64 chứa IV và ciphertext |
| TripleDES-CBC | Khóa 24 byte, IV 8 byte | Base64 chứa IV và ciphertext |
| AES-GCM | Mật khẩu tạo khóa AES-256; salt 16 byte, nonce 12 byte | Base64 chứa salt, nonce và ciphertext kèm tag xác thực |
| RC4 | Khóa từ 1 đến 256 byte | HEX |
| Twofish-CBC | IV 16 byte | Base64; tệp lưu có dòng `IV=` |
| AES-CTR | Khóa 32 byte, nonce 12 byte | Base64; tệp lưu có dòng `NONCE=` |
| AES-256-CBC Python | Khóa 32 byte, IV 16 byte | Base64; tệp lưu có dòng `IV=` |

Ví dụ RC4 theo hướng dẫn: plaintext `Plaintext`, key `Key` cho ciphertext HEX `BBF316E8D940AF0AD3`.

## 5. Cách chạy

Yêu cầu JDK 17 trở lên. Từ terminal mở tại thư mục `Lab2_HKPhong`, chạy:

```powershell
mvn compile exec:java
```

Nếu Maven chưa có trong `PATH` ở workspace hiện tại, dùng Maven đi kèm workspace:

```powershell
..\apache-maven-3.10.3-bin\apache-maven-3.10.3\bin\mvn.cmd '-Dmaven.repo.local=..\maven-local-repo' compile exec:java
```

Bài AES-CBC Python cần cài thư viện và chạy riêng:

```powershell
py -m pip install cryptography
py aes_cbc_gui.py
```

## 6. SQL Server

Cấu hình kết nối đã dùng:

- **Server/instance:** `LAPTOP-PV3DT046\DATT`
- **Server và port trong form:** `127.0.0.1`, `1433`
- **Database:** `LAB2_MaHoaHienDai`
- **SQL login:** `lab2_user`

Ba script trong `src/main/resources/03_SQL_SERVER/` lần lượt tạo database/bảng, tạo login và quyền truy cập, rồi truy vấn kiểm tra dữ liệu. Form SQL dùng mật khẩu của login đã cấu hình trên SQL Server.

## 7. Kiểm tra kết nối và chạy chương trình

Đã kết nối bằng JDBC tới database `LAB2_MaHoaHienDai` trên cổng `1433`; xác nhận có hai bảng `dbo.app_users` và `dbo.crypto_history`. Ứng dụng Java đã được khởi chạy bằng Maven với JDK 21.

DES, TripleDES và RC4 được giữ trong bài để phục vụ mục tiêu học tập của LAB2.