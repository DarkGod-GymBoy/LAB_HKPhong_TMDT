# BÁO CÁO THỰC HÀNH AN TOÀN VÀ BẢO MẬT THÔNG TIN

## LAB 1 – Mã hóa đối xứng cổ điển

## 1. Thông tin sinh viên

- **Họ tên:** Huỳnh Khánh Phong
- **MSSV:** 1150070034
- **Tên bài lab:** LAB 1 – Mã hóa đối xứng cổ điển
- **Ngôn ngữ và giao diện:** Java 17+, Swing
- **Công cụ quản lý dự án:** Maven

## 2. Mục tiêu và nội dung thực hiện

Xây dựng ứng dụng Java để tìm hiểu sáu thuật toán mã hóa cổ điển, thực hiện mã hóa/giải mã văn bản, lưu bản mã và khảo sát một số cách phân tích mật mã.

- **Caesar:** dịch chuyển chữ cái, giữ nguyên chữ hoa/chữ thường và ký tự ngoài A–Z.
- **Vigenère:** lặp khóa theo các chữ cái; khoảng trắng và dấu câu không làm tiến khóa.
- **Rail Fence:** sắp xếp ký tự theo đường zíc-zắc; khoảng trắng được xem là ký tự.
- **Playfair:** ma trận 5×5, gộp I/J và thêm ký tự đệm khi tạo cặp.
- **Transposition:** hoán vị thứ tự đọc cột; khóa phải là hoán vị hợp lệ.
- **Autokey:** nối khóa mồi với các chữ của bản rõ.

## 3. Chức năng đã xây dựng

- Menu chính mở form riêng cho sáu thuật toán.
- Mỗi form hỗ trợ Encrypt, Decrypt và mở/lưu bản mã dạng UTF-8.
- Form tổng hợp cho phép chọn thuật toán, hiển thị khóa mẫu và xử lý mã hóa/giải mã.
- Form phân tích hỗ trợ vét cạn Caesar, thống kê tần suất chữ cái và suy khóa Vigenère từ cặp bản rõ/bản mã đã biết.
- Form kết nối SQL Server và form xem lịch sử thao tác. Lịch sử được ghi vào `dbo.history` khi có kết nối.

Mã nguồn nằm trong package `week_01`. `frm_Menu` là điểm khởi chạy; `CipherTongHop` điều phối sáu thuật toán; `AttackDemos` chứa các chức năng phân tích.

## 4. Kết quả mẫu theo hướng dẫn

| Thuật toán | Bản rõ | Khóa | Bản mã |
|---|---|---|---|
| Caesar | `HELLO` | `3` | `KHOOR` |
| Vigenère | `HELLO` | `KEY` | `RIJVS` |
| Rail Fence | `HELLO WORLD` | `3` | `HOREL OLLWD` |
| Playfair | `HELLOWORLD` | `KEYWORD` | `GYIZSCOKCFBU` |
| Transposition | `BAOMAT` | `2,3,1` | `AAOTBM` |
| Autokey | `HELLO` | `KEY` | `RIJSS` |

## 5. Cách chạy

Yêu cầu JDK 17 trở lên và Maven. Mở terminal tại thư mục `Lab1_HKPhong`, sau đó chạy:

```powershell
mvn compile exec:java
```

Trong NetBeans, mở thư mục này dưới dạng Maven project và chạy `week_01.frm_Menu` bằng **Run Project (F6)**.

## 6. SQL Server

Form kết nối có các giá trị mặc định:

- **Server/instance:** `LAPTOP-PV3DT046\DATT`
- **Port:** `14333`
- **Database:** `LAB1_MaHoaCoDien`
- **User:** `lab1_user`

Tên `LAPTOP-PV3DT046\DATT` là máy chủ/instance. Trường Database dùng tên cơ sở dữ liệu `LAB1_MaHoaCoDien`. Cổng trong form cần khớp với cổng TCP đang cấu hình cho instance. Các thuật toán vẫn dùng được khi chưa kết nối SQL Server; khi đó lịch sử không được lưu.

## 7. Kiểm tra mã nguồn

Đã biên dịch thành công 23 tệp Java bằng JDK 21 với mức tương thích Java 17. Chưa xác nhận kết nối thực tế tới SQL Server trong README này.
