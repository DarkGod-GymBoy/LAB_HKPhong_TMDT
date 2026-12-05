# THỰC HÀNH AN TOÀN HỆ THỐNG THÔNG TIN - BÁO CÁO LAB 8

## 1. Thông tin sinh viên

- **Họ tên:** Huỳnh Khánh Phong
- **MSSV:** 1150070034
- **Tên bài Lab:** LAB 8 – Local DNS Attack: DNS Spoofing và DNS Cache Poisoning trong mạng ảo cô lập.
- **Môi trường ảo hóa:** VMware Workstation.
- **Hình thức thực hiện:** Cá nhân.
- **Mô hình triển khai:** Kế thừa môi trường LAB 6 và LAB 7, sử dụng 3 máy ảo.

**Mục tiêu thực hành:**

- Xây dựng mạng DNSLAB phục vụ kiểm thử DNS trong môi trường ảo.
- Cài đặt và cấu hình DNS-SERVER BIND9.
- Kiểm tra khả năng phân giải tên miền từ Windows 11.
- Sử dụng Wireshark để phân tích DNS Query và DNS Response.
- Thực hiện Task 1 – HOSTS-file Redirection.
- Phân tích sự khác biệt giữa phân giải tên miền qua file hosts và DNS Server.
- Ghi nhận lỗi, kết quả kiểm thử và các biện pháp phòng thủ.

**Phạm vi hoàn thành:** Đã thực hiện cấu hình DNS-SERVER, kiểm thử DNS Baseline nội bộ và Task 1 – HOSTS-file Redirection. Chưa triển khai Task 2 – Direct DNS Spoofing và Task 3 – DNS Cache Poisoning.

---

## 2. Môi trường thực hành và chuẩn bị

### 2.1. Danh sách máy ảo

Hệ thống được triển khai trên VMware Workstation với 3 máy ảo:

**1. HKPhong_FreeBSD – pfSense 2.7.2**

Đóng vai trò Firewall và Gateway trung tâm, quản lý các vùng mạng:

- WAN: Kết nối Internet thông qua NAT.
- MGMT: `192.168.56.254/24` – phục vụ quản trị pfSense.
- LAN: `10.6.0.0/24` – mạng nội bộ từ LAB 6–7.
- DMZ: `172.16.6.0/24` – mạng chứa các dịch vụ máy chủ.
- DNSLAB: `10.9.0.0/24` – mạng dành riêng cho LAB 8.

Địa chỉ interface DNSLAB trên pfSense được thiết lập là `10.9.0.1/24`.

**2. KALI_HKPhong – Kali Linux**

Trong LAB 6–7, Kali được sử dụng để triển khai Web Proxy và Web Server.

Trong LAB 8, Kali được sử dụng làm DNS-SERVER và đồng thời chạy trang Fake Web cho Task 1.

- DNS-SERVER: `10.9.0.10/24`.
- Fake Web Task 1: `10.9.0.200/24`.
- Card mạng DNSLAB: `eth0`.
- Dịch vụ DNS: BIND9 (`named.service`).
- Web Server mô phỏng: Python HTTP Server.
- Công cụ kiểm thử: `dig`, `named-checkconf`, `named-checkzone`, `tcpdump`, Wireshark.

**3. W11_HKPhong – Windows 11**

Đóng vai trò Victim – máy khách thực hiện truy vấn DNS và kiểm tra kết quả chuyển hướng tên miền.

- IP Address: `10.9.0.100/24`.
- DNS Server: `10.9.0.10`.
- Công cụ: CMD, Microsoft Edge, `ping`, `nslookup`, `curl.exe`.

### 2.2. Mô hình mạng DNSLAB

LAB 8 sử dụng mạng riêng VMnet4 – Host-only:

| Thành phần | Địa chỉ IP | Chức năng |
|---|---|---|
| pfSense DNSLAB | `10.9.0.1` | Gateway DNSLAB |
| Kali DNS-SERVER | `10.9.0.10` | DNS hợp lệ |
| Windows 11 | `10.9.0.100` | Victim |
| Kali Fake Web | `10.9.0.200` | Web mô phỏng chuyển hướng |
| DMZ-WEB | `172.16.6.10` | Địa chỉ Web hợp lệ trong DNS |
| AUTH-DNS | `172.16.6.20` | DNS mô phỏng dự kiến cho các task sau |

**Điều chỉnh so với tài liệu gốc:**

Mô hình gốc yêu cầu nhiều máy ảo gồm pfSense, DNS-SERVER, Victim, Attacker và AUTH-DNS.

Do môi trường hiện tại chỉ có 3 máy ảo nên Kali Linux được sử dụng đồng thời làm DNS-SERVER và Fake Web.

Cách triển khai này phù hợp để chứng minh Task 1 – HOSTS-file Redirection nhưng chưa đáp ứng đầy đủ yêu cầu Attacker độc lập cho Task 2 và Task 3.

### 2.3. Chuẩn bị mạng VMware

Trong VMware Workstation, mở:

`Edit → Virtual Network Editor`

Tạo mạng VMnet4 với các thông số:

- Network Type: Host-only.
- Subnet IP: `10.9.0.0`.
- Subnet Mask: `255.255.255.0`.

Gắn card VMnet4 vào các máy ảo tham gia DNSLAB.

Trên pfSense, tạo interface DNSLAB và cấu hình địa chỉ `10.9.0.1/24`.

### 2.4. Chuẩn bị Firewall Rules trên pfSense

Cấu hình các quy tắc DNSLAB nhằm kiểm soát lưu lượng giữa DNSLAB, LAN và DMZ.

Các quy tắc được thiết lập trong quá trình thực hành gồm:

| STT | Action | Source | Destination | Protocol/Port |
|---|---|---|---|---|
| 1 | Pass | 10.9.0.10 | 172.16.6.20 | TCP/UDP 53 |
| 2 | Pass | 10.9.0.0/24 | 172.16.6.10 | TCP 80 |
| 3 | Block + Log | 10.9.0.0/24 | 10.6.0.0/24 | Any |
| 4 | Block + Log | 10.9.0.0/24 | 192.168.56.0/24 | Any |
| 5 | Block + Log | 10.9.0.0/24 | Any | Any |

Mục tiêu của các quy tắc là hạn chế lưu lượng từ DNSLAB truy cập trực tiếp các vùng mạng khác.

**Lưu ý kiểm chứng:** Báo cáo đã có ảnh cấu hình các rule trên pfSense. Tuy nhiên, chưa có đầy đủ bằng chứng kiểm thử từng rule sau khi Apply Changes, nên phần xác nhận hiệu lực cô lập mạng chưa được xem là hoàn thành toàn bộ.

---

## 3. Cài đặt và cấu hình DNS-SERVER BIND9

### 3.1. Chuẩn bị bộ tài nguyên 01_DNS_SERVER

Sử dụng các file cấu hình được cung cấp:

- `named.conf.options`
- `named.conf.local`
- `db.lab9.test`
- `db.10.9.0`
- `README.txt`

Trên Kali Linux, cài đặt các gói cần thiết:

```bash
sudo apt update
sudo apt install -y bind9 bind9-utils dnsutils tcpdump
```

Sao lưu cấu hình BIND9:

```bash
sudo cp /etc/bind/named.conf.options /etc/bind/named.conf.options.bak
sudo cp /etc/bind/named.conf.local /etc/bind/named.conf.local.bak
```

Chép các file từ thư mục `01_DNS_SERVER` vào `/etc/bind/`:

```bash
sudo cp named.conf.options /etc/bind/
sudo cp named.conf.local /etc/bind/
sudo cp db.lab9.test /etc/bind/
sudo cp db.10.9.0 /etc/bind/
```

### 3.2. Cấu hình Forward Zone và Reverse Zone

Trong file `/etc/bind/named.conf.local`, khai báo:

```conf
zone "lab9.test" {
    type master;
    file "/etc/bind/db.lab9.test";
};

zone "0.9.10.in-addr.arpa" {
    type master;
    file "/etc/bind/db.10.9.0";
};

zone "external.lab9.test" {
    type forward;
    forward only;
    forwarders { 172.16.6.20; };
};
```

**Giải thích:**

- Forward Zone `lab9.test`: Phân giải tên miền sang địa chỉ IP.
- Reverse Zone `0.9.10.in-addr.arpa`: Phân giải ngược IP sang tên miền.
- Forward Zone `external.lab9.test`: Chuyển truy vấn đến AUTH-DNS mô phỏng.

Riêng Forward Zone `external.lab9.test` chưa được kiểm thử đầy đủ vì chưa triển khai AUTH-DNS tại `172.16.6.20`.

### 3.3. Kiểm tra cấu hình BIND9

Sau khi chỉnh sửa cấu hình, chạy:

```bash
sudo named-checkconf
```

**Kết quả:** Không xuất hiện lỗi cú pháp.

Kiểm tra Forward Zone:

```bash
sudo named-checkzone lab9.test /etc/bind/db.lab9.test
```

Kết quả:

```text
zone lab9.test/IN: loaded serial 2026101101
OK
```

Kiểm tra Reverse Zone:

```bash
sudo named-checkzone 0.9.10.in-addr.arpa /etc/bind/db.10.9.0
```

Kết quả hiển thị `OK`.

Sau đó khởi động lại BIND9:

```bash
sudo systemctl restart named
sudo systemctl status named --no-pager
```

Kết quả:

```text
named.service - BIND Domain Name Server
Active: active (running)
```

**Đánh giá:** Dịch vụ BIND9 đã được cấu hình và khởi động thành công.

### 3.4. Kiểm tra DNS bằng DIG

Trên Kali Linux, thực hiện các truy vấn:

```bash
dig @10.9.0.10 ns.lab9.test +short
dig @10.9.0.10 www.lab9.test +short
dig @10.9.0.10 portal.lab9.test +short
dig @10.9.0.10 -x 10.9.0.10 +short
```

**Kết quả thực tế:**

| Truy vấn | Kết quả |
|---|---|
| `ns.lab9.test` | `10.9.0.10` |
| `www.lab9.test` | `172.16.6.10` |
| `portal.lab9.test` | `172.16.6.10` |
| Reverse `10.9.0.10` | `ns.lab9.test.` |

**Đánh giá:** Forward DNS và Reverse DNS đều hoạt động đúng với các bản ghi đã khai báo.

### 3.5. Kiểm tra cổng DNS

Kiểm tra địa chỉ IP của Kali:

```bash
ip -br addr
```

Kết quả ghi nhận:

```text
eth0    UP    10.9.0.10/24
```

Kiểm tra BIND9:

```bash
sudo ss -lunpt | grep ':53'
```

Kết quả cho thấy tiến trình `named` đang lắng nghe trên cổng DNS 53.

**Kết luận:** DNS-SERVER đã sẵn sàng tiếp nhận truy vấn từ Windows 11.

---

## 4. Cấu hình Windows 11 và kiểm tra DNS Baseline

### 4.1. Cấu hình IP trên Windows 11

Trên máy `W11_HKPhong`, cấu hình mạng:

- IPv4 Address: `10.9.0.100`.
- Subnet Mask: `255.255.255.0`.
- Preferred DNS Server: `10.9.0.10`.

### 4.2. Kiểm tra kết nối đến DNS-SERVER

Mở CMD:

```cmd
ping 10.9.0.10
```

Kết quả:

```text
Packets: Sent = 4, Received = 4, Lost = 0 (0% loss)
```

Windows 11 kết nối thành công đến Kali.

### 4.3. Kiểm tra phân giải tên miền

Thực hiện:

```cmd
nslookup www.lab9.test 10.9.0.10
```

Kết quả:

```text
Server:  ns.lab9.test
Address: 10.9.0.10

Name:    www.lab9.test
Address: 172.16.6.10
```

Tiếp tục:

```cmd
nslookup portal.lab9.test 10.9.0.10
```

Kết quả:

```text
Name:    portal.lab9.test
Address: 172.16.6.10
```

**Đánh giá:** Windows 11 đã gửi truy vấn DNS đến Kali và nhận được các bản ghi hợp lệ.

---

## 5. Phân tích DNS Query và DNS Response bằng Wireshark

### 5.1. Bắt gói DNS

Trên Kali Linux, mở Wireshark:

```bash
wireshark
```

Chọn interface `eth0` và bắt đầu Capture.

Sử dụng Display Filter:

```text
dns
```

Trên Windows 11, chạy:

```cmd
nslookup www.lab9.test 10.9.0.10
```

Wireshark ghi nhận được DNS Query và DNS Response.

### 5.2. Phân tích truy vấn loại AAAA

Trong lần kiểm tra đầu tiên, Wireshark ghi nhận truy vấn loại `AAAA` của tên miền `www.lab9.test`.

Phản hồi có:

```text
Standard query response, No error
Answer RRs: 0
```

Nguyên nhân là tên miền đang được cấu hình bản ghi IPv4 loại A, không có bản ghi IPv6 loại AAAA.

Vì vậy, `Answer RRs: 0` trong trường hợp này không phải lỗi DNS-SERVER.

### 5.3. Phân tích DNS Query loại A

Trên Windows 11, gửi truy vấn:

```cmd
nslookup -type=A www.lab9.test 10.9.0.10
```

Trong Wireshark, sử dụng bộ lọc:

```text
dns.qry.name == "www.lab9.test" && dns.qry.type == 1
```

Kết quả ghi nhận:

```text
Source IP:      10.9.0.100
Destination IP: 10.9.0.10

Protocol: DNS
Transaction ID: 0x0002
Query Name: www.lab9.test
Query Type: A
```

### 5.4. Phân tích DNS Response loại A

Wireshark ghi nhận DNS Response tương ứng:

```text
Domain Name System (response)

Transaction ID: 0x0002

Flags:
    Standard query response, No error

Questions: 1
Answer RRs: 1

Queries:
    www.lab9.test: type A, class IN

Answers:
    www.lab9.test: type A, addr 172.16.6.10
```

**Phân tích:**

- Source IP của phản hồi: `10.9.0.10`.
- Destination IP: `10.9.0.100`.
- Transaction ID của Query và Response trùng nhau.
- DNS Response chứa một bản ghi A.
- Địa chỉ IP trả về là `172.16.6.10`.

**Kết luận:** Quá trình phân giải DNS giữa Victim và DNS-SERVER đã được xác minh thành công bằng Wireshark.

---

## 6. TASK 1 – HOSTS-FILE REDIRECTION (ĐÃ HOÀN THÀNH)

### 6.1. Mục tiêu

Task 1 mô phỏng tình huống file hosts trên máy Victim bị thay đổi, dẫn đến việc tên miền được phân giải sang địa chỉ IP không đúng với dữ liệu trên DNS-SERVER.

Tên miền kiểm thử:

`www.lab9.test`

**Thông tin trước và sau khi thay đổi:**

| Thành phần | Giá trị |
|---|---|
| DNS hợp lệ | `10.9.0.10` |
| IP hợp lệ của www.lab9.test | `172.16.6.10` |
| IP Fake Web | `10.9.0.200` |
| Victim | `10.9.0.100` |

Kết quả mong muốn là Windows 11 sử dụng địa chỉ `10.9.0.200` từ file hosts trong khi truy vấn trực tiếp DNS-SERVER vẫn trả về `172.16.6.10`.

### 6.2. Chuẩn bị Fake Web trên Kali

Sử dụng tài nguyên `03_ATTACKER`, trong đó có:

- `fake_index.html`
- `dns_spoof_lab9.py`
- `README.txt`

Trong Task 1 chỉ sử dụng file `fake_index.html`. Script `dns_spoof_lab9.py` dành cho các nhiệm vụ mô phỏng DNS Spoofing tiếp theo nên chưa được chạy.

**Bước 1 – Thêm IP phụ cho Kali**

Trên Kali Linux, thực hiện:

```bash
sudo ip addr add 10.9.0.200/24 dev eth0
```

IP phụ `10.9.0.200` được sử dụng cho Fake Web.

Địa chỉ DNS-SERVER `10.9.0.10` được giữ nguyên.

**Bước 2 – Chuẩn bị trang Fake Web**

Tạo thư mục:

```bash
mkdir -p ~/LAB8_TASK1
```

Sao chép file `fake_index.html` từ bộ tài nguyên vào thư mục trên và đổi tên thành `index.html`.

Nội dung trang mô phỏng:

```html
<!doctype html>
<html>
<head>
    <meta charset="utf-8">
    <title>LAB9 FAKE SITE</title>
</head>
<body style="font-family:Arial;background:#fff4f4">
    <h1>LAB 9 - TRANG MÔ PHỎNG BỊ CHUYỂN HƯỚNG</h1>
    <p>Đây là trang giả lập nội bộ 10.9.0.200.
    Không thu thập tài khoản hay dữ liệu.</p>
</body>
</html>
```

**Bước 3 – Khởi động Fake Web**

Sử dụng Python HTTP Server:

```bash
python3 -m http.server 8000 --bind 10.9.0.200 --directory "$HOME/LAB8_TASK1"
```

Sử dụng cổng `8000` nhằm tránh xung đột với các dịch vụ web đã cấu hình ở LAB 6–7.

### 6.3. Kiểm tra Fake Web trước khi Attack

Trên Windows 11, mở Microsoft Edge và truy cập:

```text
http://10.9.0.200:8000/
```

**Kết quả:** Trang `LAB9 FAKE SITE` hiển thị thành công với nội dung mô phỏng chuyển hướng.

Điều này chứng minh Windows 11 đã kết nối được đến Fake Web trên Kali Linux.

### 6.4. Sao lưu và thay đổi file hosts trên Victim

Trên Windows 11, mở Command Prompt bằng quyền Administrator.

**Sao lưu file hosts:**

```cmd
copy "%SystemRoot%\System32\drivers\etc\hosts" "%USERPROFILE%\Desktop\hosts.lab8.backup"
```

Kết quả thực tế:

```text
1 file(s) copied.
```

**Mở file hosts:**

```cmd
notepad "C:\Windows\System32\drivers\etc\hosts"
```

Sau đó thêm:

```text
10.9.0.200    www.lab9.test
```

Lưu file.

Việc này tạo ánh xạ tên miền cục bộ trên Victim, khiến hệ điều hành có thể sử dụng IP `10.9.0.200` khi ứng dụng phân giải tên miền `www.lab9.test`.

### 6.5. Kiểm tra kết quả chuyển hướng

Sau khi thay đổi file hosts, tiến hành ba phép kiểm thử.

**Kiểm thử 1 – Kiểm tra tên miền bằng PING**

Trên Windows 11:

```cmd
ping -n 1 www.lab9.test
```

Kết quả thực tế:

```text
Pinging www.lab9.test [10.9.0.200] with 32 bytes of data:

Reply from 10.9.0.200: bytes=32 time<1ms TTL=64

Ping statistics for 10.9.0.200:
    Packets: Sent = 1, Received = 1, Lost = 0 (0% loss)
```

**Đánh giá:**

Tên miền `www.lab9.test` đã được Windows 11 phân giải sang IP `10.9.0.200`.

Điều này chứng minh ánh xạ trong file hosts đang có hiệu lực.

**Kiểm thử 2 – Kiểm tra DNS trực tiếp**

Thực hiện:

```cmd
nslookup www.lab9.test 10.9.0.10
```

Kết quả thực tế:

```text
Server:  ns.lab9.test
Address: 10.9.0.10

Name:    www.lab9.test
Address: 172.16.6.10
```

**Đánh giá:**

DNS-SERVER BIND9 vẫn trả về địa chỉ IP hợp lệ `172.16.6.10`.

Điều đó chứng minh dữ liệu DNS trên BIND9 không bị thay đổi bởi thao tác chỉnh sửa file hosts của Windows.

**Kiểm thử 3 – Truy cập Fake Web bằng tên miền**

Trên Windows 11, chạy:

```cmd
curl.exe --noproxy "*" http://www.lab9.test:8000/
```

Kết quả thực tế trả về HTML chứa:

```html
<title>LAB9 FAKE SITE</title>

<h1>LAB 9 - TRANG MÔ PHỎNG BỊ CHUYỂN HƯỚNG</h1>
```

Trang web được phục vụ từ IP `10.9.0.200`, không phải từ IP DNS hợp lệ `172.16.6.10`.

Tùy chọn `--noproxy "*"` được sử dụng để kết nối trực tiếp, tránh ảnh hưởng của cấu hình Web Proxy từ LAB 7.

**Đánh giá:** Victim đã truy cập thành công Fake Web thông qua tên miền `www.lab9.test`.

### 6.6. Tổng hợp kết quả Attack Task 1

| STT | Nội dung kiểm thử | Kết quả thực tế | Trạng thái |
|---|---|---|---|
| 1 | Khởi động Fake Web | Hoạt động tại 10.9.0.200:8000 | Thành công |
| 2 | Sao lưu file hosts | 1 file(s) copied | Thành công |
| 3 | Thêm ánh xạ vào hosts | www.lab9.test → 10.9.0.200 | Thành công |
| 4 | Ping tên miền | 10.9.0.200 | Thành công |
| 5 | Ping đến Fake Web | 0% packet loss | Thành công |
| 6 | NSLookup trực tiếp | 172.16.6.10 | Thành công |
| 7 | CURL truy cập Fake Web | Trả về HTML mô phỏng | Thành công |
| 8 | DNS-SERVER giữ bản ghi gốc | 172.16.6.10 | Thành công |

### 6.7. Nhận xét kết quả Task 1

Kết quả thực hành chứng minh file hosts có thể ảnh hưởng đến quá trình phân giải tên miền tại hệ điều hành Windows.

Khi file hosts chứa ánh xạ `www.lab9.test` đến `10.9.0.200`, máy Victim đã sử dụng địa chỉ IP này để kết nối đến Fake Web.

Trong khi đó, truy vấn trực tiếp đến BIND9 tại `10.9.0.10` vẫn trả về `172.16.6.10`.

Điều này cho thấy việc thay đổi file hosts không đồng nghĩa với việc DNS-SERVER bị tấn công hoặc bị thay đổi dữ liệu.

**Kết luận Task 1: HOSTS-file Redirection đã thực hiện thành công.**

---

## 7. Các lỗi đã gặp và quá trình khắc phục

### 7.1. Lỗi cú pháp BIND9 – unknown option 'zone'

Khi chạy:

```bash
sudo named-checkconf
```

Xuất hiện:

```text
/etc/bind/named.conf.root-hints:2: unknown option 'zone'
/etc/bind/named.conf:12: '}' expected near end of file
```

**Nguyên nhân:** Cấu trúc file cấu hình BIND9 có khối chưa được đóng đúng, làm ảnh hưởng đến quá trình phân tích các file được include.

**Cách khắc phục:**

- Kiểm tra `named.conf`.
- Kiểm tra `named.conf.root-hints`.
- Kiểm tra `named.conf.options`.
- Kiểm tra dấu `{`, `}` và `;` trong `named.conf.local`.

Sau khi sửa, `named-checkconf` không còn báo lỗi.

### 7.2. Lỗi thiếu dấu đóng trong named.conf.local

Thông báo:

```text
/etc/bind/named.conf.local:17: '}' expected near end of file
```

**Nguyên nhân:** Một khối zone chưa được đóng đúng cú pháp.

**Cách khắc phục:**

Mở file:

```bash
sudo nano /etc/bind/named.conf.local
```

Kiểm tra và bổ sung dấu kết thúc `};` cho các khối zone.

Đồng thời chỉnh Reverse Zone cho đúng mạng `10.9.0.0/24`.

**Kết quả:** `named-checkconf` và `named-checkzone` đều kiểm tra thành công.

### 7.3. Lỗi bind9.service not found

Khi chạy:

```bash
sudo systemctl restart bind9
```

Terminal hiển thị:

```text
Failed to restart bind9.service:
Unit bind9.service not found.
```

**Nguyên nhân:** Kali Linux đang sử dụng tên dịch vụ `named.service`.

**Cách khắc phục:**

```bash
sudo systemctl restart named
sudo systemctl status named --no-pager
```

**Kết quả:**

```text
Active: active (running)
```

### 7.4. Cảnh báo DNSSEC và Resolver Timeout

Khi khởi động BIND9, Terminal xuất hiện:

```text
network unreachable resolving

managed-keys-zone:
Unable to fetch DNSKEY set '.': timed out

resolver priming query complete: timed out
```

**Nguyên nhân:** DNS-SERVER không truy cập được đầy đủ các máy chủ DNS bên ngoài do điều kiện mạng thực hành.

**Cách kiểm tra:**

Sử dụng `dig` để kiểm tra các zone nội bộ.

**Kết quả:** BIND9 vẫn phân giải thành công các tên miền `lab9.test`.

Cảnh báo liên quan đến DNS bên ngoài chưa được xử lý triệt để nhưng không ảnh hưởng đến các kết quả kiểm thử DNS nội bộ.

### 7.5. Lỗi Edge – ERR_PROXY_CONNECTION_FAILED

**Hiện tượng:**

Khi Windows 11 truy cập:

```text
http://10.9.0.200:8000/
```

Microsoft Edge hiển thị:

```text
You're not connected

ERR_PROXY_CONNECTION_FAILED
```

**Nguyên nhân:**

Windows 11 vẫn sử dụng cấu hình Manual Proxy từ LAB 7.

Proxy không kết nối được khiến trình duyệt không thể truy cập Fake Web.

**Cách khắc phục:**

Vào:

`Settings → Network & Internet → Proxy`

Tắt tạm thời **Use a proxy server**.

Sau đó kiểm tra:

```cmd
curl.exe --noproxy "*" http://10.9.0.200:8000/
```

**Kết quả:** Fake Web hiển thị thành công trong Edge và trả về HTML thông qua CURL.

### 7.6. Lỗi sao lưu hosts – Sai đường dẫn

**Hiện tượng:**

Trong quá trình sao lưu file hosts trên Windows 11, CMD báo:

```text
The filename, directory name, or volume label syntax is incorrect.
```

Và:

```text
The system cannot find the path specified.
```

**Nguyên nhân:**

Nhập sai đường dẫn thư mục `drivers`, ví dụ `drive` hoặc `drives`.

Đường dẫn chính xác là:

```text
C:\Windows\System32\drivers\etc\hosts
```

**Cách khắc phục:**

Mở CMD bằng quyền Administrator và chạy:

```cmd
copy "%SystemRoot%\System32\drivers\etc\hosts" "%USERPROFILE%\Desktop\hosts.lab8.backup"
```

**Kết quả thực tế:**

```text
1 file(s) copied.
```

### 7.7. Nhầm lẫn khi phân tích DNS loại AAAA

**Hiện tượng:**

Trong Wireshark, DNS Response có `Answer RRs: 0`.

**Nguyên nhân:**

Đang quan sát bản ghi AAAA, trong khi tên miền chỉ được cấu hình bản ghi A.

**Cách khắc phục:**

Gửi truy vấn loại A:

```cmd
nslookup -type=A www.lab9.test 10.9.0.10
```

Sử dụng bộ lọc:

```text
dns.qry.name == "www.lab9.test" && dns.qry.type == 1
```

**Kết quả:** DNS Response có `Answer RRs: 1`, trả về `172.16.6.10`.

---

## 8. Trả lời 10 câu hỏi phân tích LAB 8

### Câu 1. Tại sao /etc/hosts có thể ảnh hưởng trình duyệt nhưng dig @DNS-SERVER vẫn trả kết quả DNS gốc?

File hosts chứa ánh xạ tên miền sang IP được cấu hình cục bộ trên máy tính.

Các ứng dụng sử dụng cơ chế phân giải tên miền của hệ điều hành có thể ưu tiên file hosts trước khi gửi truy vấn DNS.

Trong khi đó, `dig @DNS-SERVER` gửi truy vấn trực tiếp đến máy chủ DNS được chỉ định, không sử dụng ánh xạ hosts cục bộ.

Trong Task 1 đã thực hiện:

- Windows phân giải `www.lab9.test` thành `10.9.0.200`.
- DNS-SERVER vẫn trả về `172.16.6.10`.

Do đó, thay đổi hosts ảnh hưởng đến máy Victim nhưng không làm thay đổi dữ liệu của BIND9.

### Câu 2. Những trường nào của DNS/UDP phải khớp để một phản hồi giả có cơ hội được chấp nhận?

Một DNS Response giả muốn được chấp nhận cần phù hợp với truy vấn đang chờ xử lý.

Các trường quan trọng:

1. Transaction ID của DNS Query.
2. Địa chỉ IP nguồn và đích.
3. UDP Source Port và Destination Port.
4. Query Name.
5. Query Type và Query Class.
6. Cấu trúc DNS Response hợp lệ.

Ngoài ra, phản hồi phải đến khi giao dịch DNS còn hiệu lực.

Các resolver hiện đại có thể bổ sung nhiều cơ chế xác minh khác.

### Câu 3. Tại sao Task 2 chỉ ảnh hưởng Victim hiện tại, trong khi Task 3 có thể ảnh hưởng nhiều client dùng cùng resolver?

Task 2 – Direct DNS Spoofing nhắm phản hồi DNS giả trực tiếp đến một Victim đang thực hiện truy vấn.

Task 3 – DNS Cache Poisoning nhắm vào bộ nhớ cache của DNS Resolver.

Nếu Resolver lưu một bản ghi sai, các client sử dụng chung Resolver có thể nhận cùng thông tin sai.

Vì vậy, Cache Poisoning có khả năng gây ảnh hưởng rộng hơn Direct DNS Spoofing.

### Câu 4. Vai trò của TTL trong DNS Cache Poisoning là gì?

TTL – Time To Live – quy định khoảng thời gian một bản ghi DNS có thể tồn tại trong cache.

Nếu resolver đã lưu bản ghi không chính xác, bản ghi đó có thể tiếp tục được sử dụng cho đến khi TTL hết hạn, cache bị xóa hoặc bản ghi bị thay thế.

TTL ảnh hưởng đến thời gian tồn tại của dữ liệu, không phải cơ chế kiểm tra bản ghi DNS có hợp lệ hay không.

### Câu 5. Tại sao VirtualBox Promiscuous Mode = Allow VMs cần thiết trong bài này?

Trong mô hình gốc, Kali Attacker cần quan sát lưu lượng DNS giữa Victim và DNS-SERVER.

Promiscuous Mode cho phép card mạng tiếp nhận thêm những gói tin không trực tiếp gửi đến nó, tùy khả năng của mạng ảo.

Chế độ Allow VMs trong VirtualBox giới hạn việc quan sát vào lưu lượng giữa các máy ảo.

Trong mô hình thực tế đã thực hiện, Kali Linux đồng thời là DNS-SERVER nên Wireshark có thể bắt trực tiếp lưu lượng DNS đi đến máy này mà không cần Attacker độc lập.

### Câu 6. Vì sao LAB 8 dùng mạng DNSLAB riêng thay vì tấn công trực tiếp DC01 DNS của LAN-DOMAIN?

Mục đích là cô lập môi trường kiểm thử, hạn chế ảnh hưởng đến những dịch vụ đã triển khai trong LAB 6–7.

DC01 DNS có thể phục vụ Active Directory, xác thực người dùng và phân giải các tên miền nội bộ.

Nếu thực hiện các thao tác kiểm thử lên DNS thật của LAN-DOMAIN, hệ thống có thể bị gián đoạn.

DNSLAB giúp:

- Kiểm soát các máy tham gia thực hành.
- Giới hạn phạm vi ảnh hưởng.
- Dễ dàng sao lưu và khôi phục.
- Hạn chế tác động đến LAN, MGMT và DMZ.

### Câu 7. Khác nhau giữa Authoritative DNS, Recursive Resolver và Caching Resolver?

**Authoritative DNS:** Lưu giữ dữ liệu DNS chính thức của các zone được quản lý và trả lời truy vấn dựa trên dữ liệu đó.

**Recursive Resolver:** Thực hiện việc tìm kiếm câu trả lời DNS thay cho client, có thể liên hệ các DNS Server khác.

**Caching Resolver:** Lưu tạm các kết quả DNS để tăng tốc những truy vấn tiếp theo.

Một máy chủ BIND9 có thể đảm nhiệm nhiều vai trò tùy theo cấu hình.

### Câu 8. DNSSEC giải quyết vấn đề gì và vì sao zone .test unsigned không tự được bảo vệ?

DNSSEC sử dụng chữ ký số để hỗ trợ xác minh nguồn gốc và tính toàn vẹn của dữ liệu DNS.

Khi một zone được ký đúng cách và có chuỗi tin cậy hợp lệ, resolver có thể kiểm tra tính xác thực của các bản ghi.

Tuy nhiên, zone thử nghiệm `.test` trong LAB 8 chưa được triển khai DNSSEC Signing và chuỗi tin cậy tương ứng.

Vì vậy, việc BIND9 bật `dnssec-validation auto` không tự động làm cho zone `.test` unsigned trở thành zone được DNSSEC bảo vệ.

### Câu 9. Tại sao chỉ chặn UDP/53 là chưa đủ để kiểm soát DNS trong mạng hiện đại?

DNS không chỉ sử dụng UDP/53 mà còn có những phương thức khác:

- TCP/53.
- DNS over TLS – DoT.
- DNS over HTTPS – DoH.
- DNS over QUIC – DoQ.

Do đó, việc chỉ chặn UDP/53 có thể không ngăn được những truy vấn DNS sử dụng giao thức hoặc cổng khác.

Cần kết hợp Firewall Rules, DNS egress control, chính sách ứng dụng và giám sát các giao thức DNS mã hóa.

### Câu 10. Nêu tối thiểu bốn biện pháp Hardening sau khi hoàn thành LAB.

**1. Giới hạn DNS Recursion:** Chỉ cho phép những client hoặc subnet được tin cậy sử dụng DNS Resolver.

**2. Phân đoạn mạng:** Sử dụng pfSense để cô lập DNSLAB với LAN, DMZ và MGMT theo nhu cầu truy cập.

**3. DNSSEC Validation:** Sử dụng DNSSEC cho các zone có chữ ký và chuỗi tin cậy hợp lệ.

**4. DNS COOKIE và Source-port Randomization:** Tăng khả năng chống lại các hình thức giả mạo phản hồi DNS.

**5. Kiểm soát DNS Egress:** Quy định client được phép sử dụng DNS Resolver nào và kiểm soát các đường truyền DNS khác.

**6. Xóa DNS Cache sau kiểm thử:** Loại bỏ các bản ghi không còn phù hợp.

**7. Cập nhật BIND9 và hệ điều hành:** Hạn chế những lỗ hổng đã biết.

**8. Giám sát DNS Logs:** Phát hiện truy vấn bất thường, phản hồi trùng lặp hoặc thay đổi không mong muốn.

---

## 9. Các nội dung chưa thực hiện

### 9.1. AUTH-DNS mô phỏng

Chưa triển khai đầy đủ AUTH-DNS tại `172.16.6.20`.

Do đó, chưa hoàn thành DNS Baseline cho `www.external.lab9.test`.

### 9.2. Task 2 – Direct DNS Spoofing

Chưa thực hiện mô phỏng tạo DNS Response giả trên đường truyền.

Chưa có máy Attacker độc lập để kiểm thử đúng theo mô hình tài liệu.

### 9.3. Task 3 – DNS Cache Poisoning

Chưa thực hiện mô phỏng đầu độc bộ nhớ cache của DNS Resolver.

Chưa có minh chứng Resolver lưu bản ghi giả.

### 9.4. Khôi phục sau Task 1

Đã có hướng dẫn khôi phục file hosts, xóa DNS Cache và gỡ IP phụ của Kali.

Tại thời điểm kết thúc thực hành, chưa có ảnh xác nhận đầy đủ các bước khôi phục đã được thực hiện.

Vì vậy, báo cáo không đánh dấu phần Restore là đã hoàn thành.

### 9.5. Hardening sau Attack

Chưa thực hiện đầy đủ các phép kiểm thử phòng thủ sau DNS Spoofing và Cache Poisoning.

Các biện pháp Hardening trong phần câu hỏi phân tích được trình bày dưới dạng đề xuất kỹ thuật.

---

## 10. Tổng kết kết quả LAB 8

| STT | Nội dung | Trạng thái |
|---|---|---|
| 1 | Tạo mạng DNSLAB | Đã cấu hình |
| 2 | Cấu hình DNSLAB trên pfSense | Đã cấu hình, chưa kiểm thử đầy đủ rules |
| 3 | Cài đặt BIND9 | Thành công |
| 4 | Cấu hình Forward Zone | Thành công |
| 5 | Cấu hình Reverse Zone | Thành công |
| 6 | Kiểm tra named-checkconf | Thành công |
| 7 | Kiểm tra named-checkzone | Thành công |
| 8 | Kiểm tra DNS bằng DIG | Thành công |
| 9 | Windows Ping DNS-SERVER | Thành công |
| 10 | Windows NSLookup | Thành công |
| 11 | Wireshark DNS Query/Response | Thành công |
| 12 | Chuẩn bị Fake Web | Thành công |
| 13 | Task 1 – HOSTS-file Redirection | Thành công |
| 14 | Task 1 – Kiểm tra DNS gốc vẫn giữ nguyên | Thành công |
| 15 | Khôi phục sau Task 1 | Chưa có ảnh xác nhận |
| 16 | Task 2 – Direct DNS Spoofing | Chưa thực hiện |
| 17 | Task 3 – DNS Cache Poisoning | Chưa thực hiện |
| 18 | Hardening sau tấn công | Chưa thực hiện |

---

## 11. Kết luận

Qua quá trình thực hành LAB 8 – Local DNS Attack, em đã xây dựng và kiểm thử thành công DNS-SERVER BIND9 trên Kali Linux trong môi trường VMware Workstation.

Hệ thống sử dụng mạng DNSLAB `10.9.0.0/24`, với Kali đóng vai trò DNS-SERVER và Windows 11 đóng vai trò Victim.

Các truy vấn DNS bằng `dig` và `nslookup` đều trả về bản ghi đúng theo cấu hình.

Đồng thời, thông qua Wireshark, em đã quan sát và phân tích được quá trình trao đổi DNS Query và DNS Response, bao gồm Transaction ID, địa chỉ IP, loại bản ghi và kết quả phản hồi.

Đặc biệt, em đã thực hiện thành công **Task 1 – HOSTS-file Redirection**.

Trong Task 1, file hosts của Windows 11 được thay đổi để ánh xạ tên miền `www.lab9.test` đến địa chỉ IP mô phỏng `10.9.0.200`.

Kết quả thực nghiệm cho thấy:

- Lệnh Ping phân giải tên miền thành IP `10.9.0.200`.
- Lệnh CURL truy cập thành công Fake Web thông qua tên miền.
- Truy vấn trực tiếp đến BIND9 vẫn trả về địa chỉ IP hợp lệ `172.16.6.10`.

Qua đó, em nhận thấy việc thay đổi file hosts có thể gây chuyển hướng truy cập trên máy tính cục bộ mà không cần thay đổi dữ liệu trên DNS-SERVER.

Trong quá trình thực hành, em cũng gặp và xử lý được nhiều lỗi như sai cú pháp cấu hình BIND9, thiếu dấu đóng zone, nhầm tên dịch vụ `bind9` với `named`, lỗi Proxy trên Windows 11 và sai đường dẫn file hosts.

Các kết quả trên giúp em hiểu rõ hơn về quá trình hoạt động của DNS, cơ chế phân giải tên miền của hệ điều hành và rủi ro bảo mật khi file hosts bị chỉnh sửa trái phép.

Do giới hạn môi trường và phạm vi thực hành, em chưa triển khai Task 2 – Direct DNS Spoofing và Task 3 – DNS Cache Poisoning.

Tuy nhiên, những nội dung đã hoàn thành cung cấp nền tảng để tiếp tục nghiên cứu các hình thức tấn công DNS và các biện pháp phòng thủ trong môi trường mạng ảo cô lập.

---

## 12. Danh sách ảnh minh chứng

| Hình | Nội dung |
|---|---|
| Hình 1 | Cấu hình VMnet4 Host-only trên VMware |
| Hình 2 | Interface DNSLAB trên pfSense |
| Hình 3 | Firewall Rules DNSLAB |
| Hình 4 | Kiểm tra BIND9 bằng named-checkconf |
| Hình 5 | Kiểm tra Forward Zone và Reverse Zone |
| Hình 6 | Trạng thái named.service đang hoạt động |
| Hình 7 | Kết quả DIG trên Kali |
| Hình 8 | Windows 11 Ping và NSLookup thành công |
| Hình 9 | Wireshark bắt DNS Query loại A |
| Hình 10 | Wireshark bắt DNS Response loại A |
| Hình 11 | Lỗi cấu hình BIND9 trong quá trình thực hành |
| Hình 12 | Kali chuẩn bị Fake Web tại 10.9.0.200 |
| Hình 13 | Windows truy cập LAB9 Fake Site |
| Hình 14 | Lỗi Proxy Connection Failed và quá trình xử lý |
| Hình 15 | Sao lưu và chỉnh sửa file hosts |
| Hình 16 | Task 1 – Ping www.lab9.test trả 10.9.0.200 |
| Hình 17 | Task 1 – NSLookup vẫn trả 172.16.6.10 |
| Hình 18 | Task 1 – CURL truy cập Fake Web thành công |

Các ảnh minh chứng phải được lấy từ kết quả thực hành thực tế trên máy ảo. Chỉ sử dụng những hình đã chụp được; không thay thế bằng ảnh minh họa của tài liệu hướng dẫn.

---

## 13. Tài liệu tham khảo

1. Tài liệu hướng dẫn LAB 8 – Local DNS Attack: DNS Spoofing và DNS Cache Poisoning trong mạng ảo cô lập.
2. Tài liệu LAB 6 – Mô hình pfSense và hệ thống mạng.
3. Tài liệu LAB 7 – Web Protection trên mô hình pfSense và Web Proxy.
4. Bộ tài nguyên `01_DNS_SERVER` – Cấu hình BIND9.
5. Bộ tài nguyên `03_ATTACKER` – Script DNS Spoofing và Fake Web mô phỏng.
6. ISC BIND 9 Documentation – https://bind9.readthedocs.io/
7. Wireshark Documentation – https://www.wireshark.org/docs/
8. Netgate pfSense Documentation – https://docs.netgate.com/pfsense/en/latest/

---

**KẾT THÚC BÁO CÁO LAB 8 – LOCAL DNS ATTACK**

**Trạng thái:** Đã hoàn thành DNS Baseline nội bộ và Task 1 – HOSTS-file Redirection. Chưa thực hiện Task 2 và Task 3.

**LINK YT:** https://www.youtube.com/channel/UCUsXIWdZCNjI1o2EzL0ijhA.
