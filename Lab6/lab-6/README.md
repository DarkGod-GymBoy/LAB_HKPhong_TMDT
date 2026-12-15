# LAB 6 – An toàn mạng và giám sát hệ thống

## 1. Thông tin

- **Học phần:** Thực hành Bảo mật thông tin nâng cao
- **Sinh viên:** Huỳnh Khánh Phong
- **MSSV:** 1150070034
- **Môi trường:** Tài liệu Lab ghi Windows 10/11 và Python 3.12; môi trường người thực hiện báo đã dùng Python 3.15, Visual Studio Code và Npcap. Thư viện gồm Scapy, Requests, psutil và python-telegram-bot.
- **Phạm vi:** Web server, ARP, bắt gói TCP loopback, kiểm tra cổng, xử lý bản sao ICMP và giám sát tài nguyên.

## 2. Cài đặt và chạy

Giải nén ZIP, mở PowerShell tại thư mục `Lab6_1150070034`, sau đó tạo môi trường và cài thư viện:

```powershell
py -m venv .venv
./.venv/Scripts/python.exe -m pip install -r requirements.txt
```

Chạy từng bài bằng Python trong `.venv`, ví dụ:

```powershell
./.venv/Scripts/python.exe ./netscanner/network_scanner.py
```

Một số bài cần quyền bắt gói phù hợp và Npcap. Chỉ chạy ARP trên mạng riêng được phép quản lý. Các gói ICMP đã sửa chỉ được lưu để phân tích ngoại tuyến.

## 3. Kết quả thực hiện

| Bài | Nội dung và kết quả | Tình trạng |
|---|---|---|
| 1 | Tạo các phiên bản web server trả văn bản/HTML, xử lý đường dẫn và mã HTTP 200/404. Người thực hiện xác nhận đã hoàn thành. | Hoàn thành |
| 2 | Dùng ARP xác định gateway; lần chạy được cung cấp có ARP reply và thông tin thiết bị trên mạng cục bộ. | Hoàn thành |
| 3 | Có mã bắt TCP trên loopback và in thông tin hai đầu kết nối/cờ TCP. Chưa có kết quả bắt tay hoặc ảnh chạy được cung cấp để xác nhận thực nghiệm. | Mã đã chuẩn bị; cần bổ sung minh chứng chạy |
| 4 | Có mã kiểm tra cổng trên localhost và phân loại OPEN/CLOSED/UNKNOWN. Chưa có kết quả trước/sau khi dừng web server được cung cấp. | Mã đã chuẩn bị; cần bổ sung minh chứng chạy |
| 5 | Có mã lưu Echo Request và sửa payload trên bản sao ngoại tuyến, tính lại checksum rồi ghi PCAP. Hai PCAP đã được kiểm tra ngoại tuyến; chương trình không gửi gói đã sửa lên mạng. | Hoàn thành phần xử lý ngoại tuyến |
| 6 | Có chương trình thu thập CPU, RAM, ổ đĩa, bộ đếm mạng và tiến trình; nhật ký có ba mẫu. Có bản tạo thông báo CPU/RAM ngoại tuyến. | Hoàn thành theo phương án ngoại tuyến |
| Mở rộng | Giao diện Tkinter kiểm tra cổng chưa được triển khai. Bản tin ngoại tuyến hiện chưa bổ sung thông tin ổ đĩa. | Chưa hoàn thành |

### Những việc chưa được xác nhận hoặc chưa làm

- Chưa có minh chứng chạy thực tế cho Bài 3 và Bài 4 trong tài liệu hiện có.
- Chưa kiểm chứng gửi và nhận thông báo Telegram thật; bản ngoại tuyến chỉ tạo/hiển thị nội dung thông báo.
- Chưa hoàn thành giao diện Tkinter và phần mở rộng thêm ổ đĩa vào bản tin.
- Ảnh báo cáo, PCAP và log cần lưu riêng làm minh chứng. ZIP mã nguồn trong thư mục này đã loại PCAP, log, môi trường ảo và tệp tạm theo yêu cầu nộp bài.

## 4. Trả lời câu hỏi Lab 6

### 1. Vì sao mở `http://127.0.0.1` lại truy cập được web server trên máy?

`127.0.0.1` là địa chỉ loopback, trỏ về chính máy đang chạy trình duyệt. Khi web server lắng nghe trên loopback và đúng cổng, trình duyệt kết nối nội bộ đến tiến trình đó; lưu lượng không đi ra mạng LAN. Nếu server chưa chạy hoặc dùng cổng khác, cần mở đúng địa chỉ, chẳng hạn `http://127.0.0.1:8080`.

### 2. Header `Content-Type` ảnh hưởng thế nào đến nội dung trình duyệt hiển thị?

`Content-Type` cho trình duyệt biết kiểu dữ liệu của phần thân phản hồi. `text/html` được diễn giải và hiển thị thành trang HTML; `text/plain` hiển thị như văn bản. Tham số `charset=utf-8` cho biết cách giải mã ký tự để tiếng Việt không bị lỗi mã hóa.

### 3. ARP Request/Reply hoạt động thế nào khi tìm MAC của gateway?

Máy gửi ARP Request dạng quảng bá trong mạng LAN để hỏi địa chỉ MAC tương ứng với IPv4 của gateway. Thiết bị sở hữu địa chỉ IP đó trả ARP Reply chứa MAC của nó. Có thể đối chiếu kết quả với bảng ARP của hệ điều hành bằng `arp -a`. ARP chỉ phân giải địa chỉ trong phân đoạn mạng cục bộ.

### 4. Vì sao cần phân biệt trạng thái `CLOSED` và `UNKNOWN` khi kiểm tra cổng?

`CLOSED` nghĩa là đã nhận phản hồi từ đích cho biết cổng không nhận kết nối, thường là TCP RST. `UNKNOWN` nghĩa là chưa đủ dữ liệu để kết luận, ví dụ timeout, lỗi quyền hoặc lỗi mạng. `OPEN` nghĩa là kết nối TCP đến cổng thành công. Phân biệt này tránh coi một lần timeout là bằng chứng cổng đã đóng.

### 5. Vì sao phải tính lại checksum sau khi sửa payload ICMP?

Checksum ICMP được tính trên header ICMP và payload. Khi payload đổi, checksum cũ không còn khớp nên phải tính lại. Nếu gói có header IPv4, checksum IP cũng cần đúng sau khi tạo lại gói; checksum IP bảo vệ riêng header IP. Trong bài này gói sửa chỉ được lưu ngoại tuyến để quan sát.

### 6. Giám sát CPU/RAM có ích gì và điều kiện nào để gửi cảnh báo Telegram?

Theo dõi CPU và RAM giúp nhận biết tải tăng cao, phát hiện nguy cơ thiếu tài nguyên và tạo cảnh báo khi vượt ngưỡng. Để gửi Telegram thật cần cấu hình bot token và chat ID hợp lệ, có kết nối Internet và gọi API thành công. Phần đã làm ở đây chạy ngoại tuyến, nên chỉ xác nhận việc tạo/hiển thị nội dung, chưa xác nhận gửi/nhận tin thật.

## 5. Cấu trúc gói mã nguồn

ZIP `Lab6_1150070034.zip` chứa mã Python, các trang HTML và `requirements.txt`. Các PCAP, log, thông tin đăng nhập, `.venv`, `.git`, `__pycache__` và tệp `.pyc` không được đưa vào ZIP. Token và Chat ID không được lưu trong mã nguồn.
