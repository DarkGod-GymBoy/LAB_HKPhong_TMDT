# THỰC HÀNH AN TOÀN HỆ THỐNG THÔNG TIN - BÁO CÁO LAB 7

## 1. Thông tin sinh viên
- **Họ tên:** Huỳnh Khánh Phong
- **MSSV:** 1150070034
- **Tên bài Lab:** Lab 7: Xây dựng chính sách Web Protection trên mô hình pfSense + Web Proxy.

---

## 2. Môi trường thực hành & Quá trình chuẩn bị
- **Môi trường ảo hóa:** VMware Workstation Pro.
- **Danh sách các máy ảo thành phần:**
  1. **HKPhong_FreeBSD (pfSense 2.7.2):** Đóng vai trò làm Firewall & Gateway trung tâm. Cấu hình 4 card mạng:
     - **Adapter 1 (WAN):** NAT (`192.168.250.0/24`) - Kết nối Internet.
     - **Adapter 2 (MGMT):** Host-Only (`192.168.56.254/24`) - Truy cập WebGUI quản trị.
     - **Adapter 3 (LAN):** LAN Segment `lab6-lan` (`10.6.0.1/24`) - Mạng nội bộ.
     - **Adapter 4 (DMZ):** LAN Segment `lab6-dmz` (`172.16.6.1/24`) - Phân vùng máy chủ web.
  2. **KALI_HKPhong (Kali Linux - `10.6.0.30/24`):** Đảm nhiệm đồng thời vai trò **Web Proxy** (chạy chuỗi dịch vụ E2Guardian :8080 -> Squid :3128 -> ClamAV) và **Web Server mô phỏng** (Nginx chứa 13 virtual host `.lab7.test` cùng các file test dung lượng/EICAR).
  3. **W11_HKPhong (Windows 11 - `10.6.0.22/24`):** Máy trạm Client-B trong mạng LAN, cấu hình file `hosts` trỏ toàn bộ 13 domain `.lab7.test` về `10.6.0.30` và thiết lập Manual Proxy `10.6.0.30:8080`.

- **Cấu hình cơ bản & Chuẩn bị dịch vụ:**
  - **Cấu hình Squid Proxy (`/etc/squid/squid.conf`):** Thiết lập `http_port 127.0.0.1:3128`, chỉ cho phép `localhost` truy cập (`http_access allow localhost` và `http_access deny all`) để đảm bảo Client không thể kết nối trực tiếp vào Squid mà bỏ qua lớp lọc nội dung của E2Guardian.
  - **Chuẩn bị 13 Virtual Hosts Nginx (`/etc/nginx/sites-available/lab7_dmz`):** Khởi tạo thư mục và giao diện mẫu cho 13 FQDN (`normal`, `china`, `mideast`, `jobs`, `weapons`, `politics`, `religion`, `education`, `entertainment`, `games`, `streaming`, `blockedgame`, `download.lab7.test`) kèm các file kiểm thử `100MB.bin`, `110MB.bin` và chuỗi kiểm thử mã độc chuẩn `eicar.com.txt`.
  - **Khởi chạy chuỗi dịch vụ:** Kích hoạt và kiểm tra trạng thái `active (running)` cho cả 3 dịch vụ `e2guardian`, `squid`, và `clamav-daemon`.
  - **Tạo Alias trên pfSense (`Firewall > Aliases`):** `LAB7_CLIENTS` (`10.6.0.22`), `LAB7_PROXY` (`10.6.0.30`), và `WEB_PORTS` (`80, 443`).

---

## 3. Các kịch bản thực hành chính sách (Web Protection Scenarios)

### Kịch bản 1: Cấu hình Explicit Proxy & Chống Bypass trên pfSense (Đã hoàn thành)
- **Thực hiện:**
  - Trên tab **Firewall > Rules > LAN** của pfSense, thiết lập bộ quy tắc theo thứ tự ưu tiên:
    1. **Pass** TCP cổng `53` từ `LAB7_CLIENTS` đi Any (cho phép phân giải tên miền DNS).
    2. **Pass** TCP cổng `8080` từ `LAB7_CLIENTS` đến `LAB7_PROXY` (`10.6.0.30`) (ép lưu lượng web đi qua E2Guardian).
    3. **Block** TCP cổng `WEB_PORTS` (`80, 443`) từ `LAB7_CLIENTS` đi Any (ngăn chặn người dùng tắt proxy trên trình duyệt để đi trực tiếp ra ngoài).
    4. **Pass** TCP từ `LAB7_PROXY` đi Any (cho phép máy Proxy thay mặt client lấy dữ liệu web).
  - Thực hiện **Apply Changes** và **Diagnostics > States > Reset States** để xóa các phiên cũ.
- **Kết quả:**
  - **Khi BẬT Proxy (`10.6.0.30:8080`):** Trên máy `W11_HKPhong`, truy cập `http://normal.lab7.test` thành công và hiển thị nội dung trang mô phỏng từ Nginx.
  - **Khi TẮT Proxy trên trình duyệt:** Trình duyệt bị pfSense chặn đứng kết nối trực tiếp cổng 80/443 (báo lỗi không thể kết nối), chứng minh cơ chế chống vượt rào hoạt động chính xác.

### Kịch bản 2: Chính sách Hard Block - Chặn tuyệt đối không cho Bypass (Đang cấu hình & Khắc phục lỗi)
- **Thực hiện:**
  - Khai báo nhóm các domain cần chặn cứng (`china.lab7.test`, `mideast.lab7.test`, `jobs.lab7.test`, `blockedgame.lab7.test`) vào file `/etc/e2guardian/lists/bannedsitelist` và danh sách không cho phép bypass (`domainsnobypass`).
  - Khởi động lại dịch vụ bằng lệnh `sudo systemctl restart e2guardian`.
- **Trạng thái & Quá trình Troubleshooting:**
  - Khi kiểm thử từ `W11_HKPhong` bằng trình duyệt và lệnh `curl -x 10.6.0.30:8080 http://china.lab7.test/?v=1`, proxy vẫn trả về nội dung trang web (HTTP 200/304) thay vì trang chặn `ACCESS DENIED`.
  - Xác định nguyên nhân do cấu hình ánh xạ đường dẫn danh sách (`__LISTDIR__` và file `bannedurllist` bị thiếu/sai cú pháp dòng trong `e2guardianf1.conf`) cũng như việc phân nhóm lọc Filter Group 1 cho IP Client chưa được nạp đúng.

### Các kịch bản mở rộng trong đề bài Lab 7 (Chưa thực hiện - Dự kiến triển khai tiếp)
- **Kịch bản 3 (Warning / Temporary Bypass):** Đưa `weapons`, `politics`, `religion`, `streaming.lab7.test` vào danh sách chặn nhưng không đưa vào `domainsnobypass`, bật `bypass = 300` và `magickey` trong `e2guardianf1.conf` để xuất hiện nút **Acknowledge** mở tạm 5 phút.
- **Kịch bản 4 (Exception / Whitelist):** Khai báo `normal.lab7.test`, `education.lab7.test`, `download.lab7.test` trong `exceptionsitelist` để truy cập thẳng không cảnh báo.
- **Kịch bản 5 (Time-window Policy 60 phút):** Tạo Schedule `LAB7_ENT_60M` trên pfSense giới hạn khung giờ truy cập `entertainment.lab7.test` và `games.lab7.test`.
- **Kịch bản 6 & 7 (ClamAV Scanning & File Size Limit > 100MB):** Bật plugin `clamd` trong E2Guardian để chặn file mẫu `eicar.com.txt` và cấu hình `reply_body_max_size` trên Squid để chặn file `110MB.bin`.
- **Phần mở rộng (HTTPS Inspection):** Tạo CA nội bộ trên E2Guardian, bật `sslmitm = on` và import chứng chỉ gốc vào Trusted Root của Windows 11.

---

## 4. Trả lời câu hỏi phân tích (Phần I.2)

**1. Vì sao LAB 7 không cài Squid/SquidGuard trực tiếp trên pfSense?**
- Netgate đã chính thức đánh dấu các gói mở rộng `Squid`, `SquidGuard` và `Lightsquid` trên pfSense là lỗi thời (deprecated) do tồn đọng nhiều lỗ hổng bảo mật chưa được vá và khuyến nghị gỡ bỏ. Do đó, tách Web Proxy sang một máy chủ Linux độc lập giúp đảm bảo an toàn hệ thống và phân tách rõ ràng vai trò: pfSense xử lý tường lửa mạng Tầng 3/Tầng 4, còn E2Guardian/Squid chuyên trách lọc nội dung ứng dụng Tầng 7.

**2. Firewall pfSense và Web Proxy khác nhau ở lớp nào và loại thông tin nào có thể kiểm tra?**
- **Firewall pfSense:** Hoạt động chủ yếu ở **Tầng 3 (Network)** và **Tầng 4 (Transport)** của mô hình OSI; kiểm tra thông tin header gói tin như địa chỉ IP nguồn/đích, giao thức (TCP/UDP/ICMP), cổng dịch vụ (Port) và trạng thái phiên (Stateful tracking).
- **Web Proxy (E2Guardian + Squid):** Hoạt động ở **Tầng 7 (Application)**; có khả năng phân tích sâu nội dung giao thức HTTP/HTTPS như tên miền đầy đủ (FQDN), đường dẫn URL chi tiết, từ khóa nội dung trang web, loại tệp tin (MIME type), kích thước tải xuống và mã độc nhúng trong file tải về.

**3. Vì sao phải block direct TCP/80, 443 từ Client-A/B khi đã cấu hình proxy?**
- Cấu hình Manual Proxy trên trình duyệt chỉ là thiết lập phía máy trạm, người dùng hoàn toàn có thể tự ý tắt Proxy trong cài đặt trình duyệt hoặc dùng công cụ dòng lệnh (`curl`) để kết nối trực tiếp ra Internet. Quy tắc **Block direct TCP/80, 443** trên pfSense đóng vai trò cưỡng chế ở tầng mạng, buộc mọi lưu lượng web phải đi qua cổng `8080` của Web Proxy nếu không sẽ bị tường lửa hủy bỏ.

**4. Vì sao hostname/category filtering của website Internet thật có thể không ổn định nếu chỉ dựa vào IP?**
- Các hệ thống web hiện đại sử dụng mạng phân phối nội dung (CDN như Cloudflare, Akamai), cân bằng tải (Load Balancer) và lưu trữ đám mây khiến một tên miền có thể phân giải ra nhiều địa chỉ IP động thay đổi liên tục theo thời gian và vị trí địa lý. Ngược lại, một địa chỉ IP dùng chung (Shared Hosting / Reverse Proxy) có thể phục vụ hàng trăm website thuộc các danh mục khác nhau, dẫn đến việc chặn nhầm hoặc bỏ sót nếu chỉ lọc theo IP.

**5. Temporary bypass khác hard block ở điểm nào?**
- **Hard block:** Chặn đứng hoàn toàn yêu cầu truy cập, trả về trang lỗi từ chối (`ACCESS DENIED` - HTTP 403) và không cung cấp bất kỳ tùy chọn nào để người dùng tự mở khóa.
- **Temporary bypass:** Hiển thị trang cảnh báo vi phạm chính sách nhưng kèm theo liên kết xác nhận (**Acknowledge**). Khi người dùng chủ động bấm xác nhận đồng ý chịu trách nhiệm, hệ thống sẽ tạo một mã token tạm thời cho phép truy cập trang web đó trong một khoảng thời gian giới hạn (ví dụ `bypass = 300` giây / 5 phút) trước khi khóa lại.

**6. Vì sao EICAR qua HTTPS không thể quét nội dung nếu không có SSL MITM?**
- Với lưu lượng HTTPS thông thường, toàn bộ dữ liệu truyền tải (bao gồm đường dẫn URL và nội dung tệp tin `eicar.com.txt` đang tải về) đều được mã hóa đầu-cuối (End-to-End Encryption) bằng phiên TLS giữa trình duyệt Client và máy chủ Web. Proxy chỉ thấy được luồng dữ liệu đã mã hóa đi qua phương thức `CONNECT` nên không thể đọc hay chuyển nội dung cho ClamAV quét nếu không thực hiện giải mã trung gian (**SSL MITM**).

**7. CA dùng cho HTTPS inspection tạo ra rủi ro gì nếu private key bị lộ?**
- Nếu khóa bí mật (Private Key) của Root CA dùng cho SSL MITM bị rò rỉ ra ngoài, kẻ tấn công có thể sử dụng khóa này để tự ký và phát hành chứng chỉ SSL giả mạo cho bất kỳ tên miền hợp pháp nào (ngân hàng, email, cổng thanh toán). Mọi máy trạm đã cài đặt chứng chỉ CA này vào mục *Trusted Root Certification Authorities* sẽ mặc nhiên tin tưởng các chứng chỉ giả mạo đó, tạo điều kiện cho kẻ tấn công thực hiện tấn công nghe lén và đánh cắp dữ liệu (Man-in-the-Middle) mà trình duyệt không hề đưa ra cảnh báo.

**8. `maxcontentfilecachescansize` có phải luôn là hard download-size limit không? Giải thích.**
- **Không.** Tham số `maxcontentfilecachescansize` trong E2Guardian chỉ quy định kích thước tối đa của tệp tin được tải về bộ nhớ đệm của E2Guardian để chuyển cho trình quét virus (như ClamAV) kiểm tra. Nếu một tệp vượt quá ngưỡng này, tùy thuộc vào cấu hình, E2Guardian có thể bỏ qua bước quét virus và cho phép tải thẳng về client thay vì chặn tải xuống. Để chặn cứng kích thước tải về (Hard download-size limit), cần sử dụng chỉ thị `reply_body_max_size` trên tầng Squid Proxy.

**9. Vì sao Schedule 60 phút không đồng nghĩa với daily category quota của Sophos?**
- **Schedule 60 phút** trên pfSense là cơ chế kiểm soát theo **khung giờ cố định trong ngày** (Time-window policy, ví dụ chỉ mở từ 12:00 đến 13:00 cho tất cả mọi người; hết khung giờ này rule sẽ đóng lại bất kể người dùng đã dùng bao nhiêu phút). Trong khi đó, **Daily category quota** trên các tường lửa thế hệ mới (như Sophos) là cơ chế **tính quỹ thời gian sử dụng tích lũy** cho từng người dùng/IP (ví dụ mỗi người có 60 phút tự do sử dụng trong cả ngày, chỉ khi nào người dùng truy cập web thuộc nhóm đó thì đồng hồ mới đếm ngược).

**10. Khi browser lỗi nhưng E2Guardian không có log, giả thuyết đầu tiên cần kiểm tra là gì?**
- Giả thuyết đầu tiên cần kiểm tra là **lưu lượng từ trình duyệt chưa thực sự đi tới dịch vụ E2Guardian (`10.6.0.30:8080`)**. Cần kiểm tra lần lượt: cấu hình Proxy trên trình duyệt/hệ điều hành đã bật và điền đúng IP/Port chưa, kết nối mạng từ Client tới IP `10.6.0.30` (ping/firewall rule trên pfSense cho phép cổng 8080), và trạng thái dịch vụ `e2guardian` trên máy Proxy có đang lắng nghe cổng `8080` hay đã bị dừng do lỗi cấu hình.
