# THỰC HÀNH AN TOÀN HỆ THỐNG THÔNG TIN - BÁO CÁO LAB 8

## 1. Thông tin sinh viên

- **Họ tên:** Huỳnh Khánh Phong
- **MSSV:** 1150070034
- **Tên bài Lab:** Lab 8 – Local DNS Attack: DNS Spoofing và DNS Cache Poisoning trong mạng ảo cô lập.
- **Môi trường thực hành:** VMware Workstation.
- **Hình thức:** Thực hành cá nhân, kế thừa cấu hình từ LAB 6 và LAB 7.
- **Mục tiêu:** Thực hiện một phần LAB 8, tập trung xây dựng DNS Server, cấu hình máy Victim, phân giải tên miền và phân tích gói DNS bằng Wireshark.

**Phạm vi thực hiện:** Hoàn thành phần cấu hình và kiểm thử DNS Baseline nội bộ. Các nhiệm vụ DNS Spoofing và Cache Poisoning chưa được triển khai.

---

## 2. Môi trường thực hành và quá trình chuẩn bị

### 2.1. Mô hình hệ thống

Bài thực hành được triển khai trên VMware Workstation với 3 máy ảo đã sử dụng trong LAB 6 và LAB 7.

**Danh sách máy ảo:**

**1. HKPhong_FreeBSD (pfSense 2.7.2)**

Đóng vai trò Firewall và Gateway trung tâm của hệ thống.

Các mạng kế thừa từ LAB 6–7:

- **WAN:** Kết nối NAT ra Internet.
- **MGMT:** `192.168.56.254/24` – phục vụ quản trị pfSense.
- **LAN:** `10.6.0.1/24` – mạng nội bộ.
- **DMZ:** `172.16.6.1/24` – mạng dành cho các dịch vụ máy chủ.
- **DNSLAB:** Dải mạng `10.9.0.0/24` được sử dụng cho bài thực hành LAB 8; địa chỉ gateway dự kiến theo đề là `10.9.0.1/24`.

**2. KALI_HKPhong (Kali Linux)**

Trong LAB 6–7, Kali Linux được sử dụng để triển khai các dịch vụ Nginx, Squid Proxy, E2Guardian và ClamAV.

Trong LAB 8, Kali được điều chỉnh để đảm nhiệm vai trò DNS-SERVER thay cho Ubuntu Server trong tài liệu gốc.

- IP DNS-SERVER: `10.9.0.10/24`.
- Dịch vụ DNS: BIND9.
- Giao diện mạng thực tế: `eth0`.
- Công cụ kiểm thử: `dig`, `named-checkconf`, `named-checkzone`, Wireshark.

**3. W11_HKPhong (Windows 11)**

Đóng vai trò Victim – máy khách gửi truy vấn DNS.

- IP theo mô hình LAB 8: `10.9.0.100/24`.
- DNS Server: `10.9.0.10`.
- Công cụ kiểm thử: CMD, `ping`, `nslookup`.

### 2.2. Điều chỉnh so với mô hình LAB 8 gốc

Theo tài liệu LAB 8, hệ thống gồm pfSense, Ubuntu DNS-SERVER, Ubuntu Victim, Kali Attacker và các dịch vụ trong DMZ.

Tuy nhiên, môi trường thực tế chỉ có 3 máy ảo. Vì vậy, tiến hành điều chỉnh:

- Kali Linux đảm nhiệm vai trò DNS-SERVER.
- Windows 11 đảm nhiệm vai trò Victim.
- pfSense tiếp tục được sử dụng làm Firewall và Gateway.
- Chưa triển khai máy Kali Attacker độc lập.
- Chưa triển khai dịch vụ AUTH-DNS mô phỏng riêng.

Việc điều chỉnh giúp tận dụng môi trường sẵn có, hạn chế cài đặt thêm máy ảo và tập trung hoàn thành các nội dung cấu hình DNS, kiểm thử kết nối và phân tích gói tin.

**Lưu ý:** Kết nối DNS giữa Kali và Windows đã được kiểm chứng. Tuy nhiên, chưa có đầy đủ ảnh xác nhận interface DNSLAB và toàn bộ Firewall Rules trên pfSense, nên chưa thể kết luận phần cấu hình cô lập mạng đã được kiểm thử hoàn chỉnh.

### 2.3. Chuẩn bị bộ tài nguyên DNS-SERVER

Sử dụng bộ tài nguyên `01_DNS_SERVER` được cung cấp trong LAB 8, gồm:

- `named.conf.options`: Cấu hình hoạt động và phạm vi truy vấn của BIND9.
- `named.conf.local`: Khai báo Forward Zone, Reverse Zone và Forwarding.
- `db.lab9.test`: Chứa các bản ghi phân giải tên miền thành địa chỉ IP.
- `db.10.9.0`: Chứa các bản ghi phân giải ngược IP thành tên miền.
- `README.txt`: Hướng dẫn sử dụng và kiểm tra cấu hình.

Các file cấu hình được chép vào thư mục `/etc/bind/` trên Kali Linux.

---

## 3. Các bước thực hành LAB 8 và kết quả

### 3.1. Cài đặt và cấu hình DNS-SERVER BIND9 (Đã hoàn thành)

**Thực hiện:**

Trên Kali Linux, tiến hành cài đặt BIND9 và các công cụ kiểm thử DNS.

Các lệnh sử dụng:

```bash
sudo apt update
sudo apt install -y bind9 bind9-utils dnsutils
```

Sau khi cài đặt, tiến hành sao lưu các file cấu hình mặc định:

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

**Cấu hình Forward Zone:**

Trong file `named.conf.local`, khai báo:

```conf
zone "lab9.test" {
    type master;
    file "/etc/bind/db.lab9.test";
};
```

Forward Zone được sử dụng để phân giải tên miền như `www.lab9.test` thành địa chỉ IPv4.

**Cấu hình Reverse Zone:**

```conf
zone "0.9.10.in-addr.arpa" {
    type master;
    file "/etc/bind/db.10.9.0";
};
```

Reverse Zone cho phép phân giải ngược địa chỉ IP trong mạng `10.9.0.0/24`.

**Cấu hình Forwarding theo tài liệu:**

```conf
zone "external.lab9.test" {
    type forward;
    forward only;
    forwarders { 172.16.6.20; };
};
```

Địa chỉ `172.16.6.20` được sử dụng cho AUTH-DNS mô phỏng trong tài liệu gốc.

Ở giai đoạn hiện tại, phần Forwarding này chưa được kiểm thử vì chưa triển khai dịch vụ AUTH-DNS tương ứng.

### 3.2. Kiểm tra cú pháp và DNS Zone (Đã hoàn thành)

Sau khi chỉnh sửa các file cấu hình, tiến hành kiểm tra bằng các lệnh:

```bash
sudo named-checkconf
```

Lệnh kiểm tra cấu trúc cấu hình BIND9.

**Kết quả:** Không xuất hiện thông báo lỗi.

Tiếp tục kiểm tra Forward Zone:

```bash
sudo named-checkzone lab9.test /etc/bind/db.lab9.test
```

**Kết quả:**

```text
zone lab9.test/IN: loaded serial 2026101101
OK
```

Kiểm tra Reverse Zone:

```bash
sudo named-checkzone 0.9.10.in-addr.arpa /etc/bind/db.10.9.0
```

**Kết quả:** Zone được tải thành công và hiển thị `OK`.

Sau đó khởi động dịch vụ DNS:

```bash
sudo systemctl restart named
sudo systemctl status named --no-pager
```

**Kết quả:**

```text
named.service - BIND Domain Name Server
Active: active (running)
```

**Đánh giá:** BIND9 đã khởi động thành công và các file cấu hình DNS hợp lệ về cú pháp.

**Hình 1:** Kết quả kiểm tra `named-checkconf`, `named-checkzone` và trạng thái `named.service` hoạt động.

### 3.3. Kiểm tra phân giải tên miền bằng DIG (Đã hoàn thành)

Sau khi DNS-SERVER hoạt động, thực hiện kiểm tra các bản ghi DNS trên Kali.

**Kiểm tra DNS Server:**

```bash
dig @10.9.0.10 ns.lab9.test +short
```

Kết quả:

```text
10.9.0.10
```

**Kiểm tra Web Server:**

```bash
dig @10.9.0.10 www.lab9.test +short
```

Kết quả:

```text
172.16.6.10
```

**Kiểm tra Portal:**

```bash
dig @10.9.0.10 portal.lab9.test +short
```

Kết quả:

```text
172.16.6.10
```

**Kiểm tra Reverse DNS:**

```bash
dig @10.9.0.10 -x 10.9.0.10 +short
```

Kết quả:

```text
ns.lab9.test.
```

**Tổng hợp kết quả:**

| Tên miền hoặc IP truy vấn | Kết quả | Trạng thái |
|---|---|---|
| `ns.lab9.test` | `10.9.0.10` | Thành công |
| `www.lab9.test` | `172.16.6.10` | Thành công |
| `portal.lab9.test` | `172.16.6.10` | Thành công |
| Reverse `10.9.0.10` | `ns.lab9.test.` | Thành công |

**Đánh giá:** DNS-SERVER BIND9 đã phân giải thành công cả Forward DNS và Reverse DNS. Các bản ghi trả về đúng với dữ liệu đã khai báo.

**Hình 2:** Kết quả bốn lệnh `dig` trên Kali Linux.

### 3.4. Kiểm tra địa chỉ IP và cổng DNS (Đã hoàn thành)

Trên Kali Linux, thực hiện:

```bash
ip -br addr
```

**Kết quả thực tế:**

```text
lo      127.0.0.1/8
eth0    10.9.0.10/24
```

Tiếp tục kiểm tra dịch vụ DNS đang lắng nghe trên cổng 53:

```bash
sudo ss -lunpt | grep ':53'
```

Kết quả cho thấy tiến trình `named` đang sử dụng cổng DNS 53, trong đó có địa chỉ `10.9.0.10:53`.

**Đánh giá:** DNS-SERVER có địa chỉ IP đúng với mô hình LAB 8 và dịch vụ BIND9 đang lắng nghe để tiếp nhận các truy vấn.

**Hình 3:** Địa chỉ IP Kali và kết quả kiểm tra cổng DNS 53.

### 3.5. Cấu hình và kiểm thử Windows 11 Victim (Đã hoàn thành)

Máy Windows 11 được sử dụng làm Victim để gửi truy vấn đến DNS-SERVER.

**Thông số mạng theo mô hình:**

- IP Address: `10.9.0.100`.
- Subnet Mask: `255.255.255.0`.
- DNS Server: `10.9.0.10`.

**Kiểm tra kết nối:**

Trên Windows 11, mở CMD và chạy:

```cmd
ping 10.9.0.10
```

**Kết quả:**

```text
Packets: Sent = 4, Received = 4, Lost = 0 (0% loss)
```

Kết quả chứng minh Windows 11 đã kết nối thành công đến Kali DNS-SERVER qua mạng nội bộ.

**Kiểm tra phân giải tên miền:**

```cmd
nslookup www.lab9.test 10.9.0.10
```

Kết quả:

```text
Server: ns.lab9.test
Address: 10.9.0.10

Name: www.lab9.test
Address: 172.16.6.10
```

Tiếp tục:

```cmd
nslookup portal.lab9.test 10.9.0.10
```

Kết quả:

```text
Server: ns.lab9.test
Address: 10.9.0.10

Name: portal.lab9.test
Address: 172.16.6.10
```

**Đánh giá:**

- Windows 11 kết nối thành công đến DNS-SERVER.
- DNS-SERVER xử lý được truy vấn từ máy khách.
- Hai tên miền được phân giải thành địa chỉ IP đúng theo cấu hình.
- Quá trình truyền nhận DNS giữa Kali và Windows hoạt động bình thường.

**Hình 4:** Windows 11 thực hiện Ping và NSLookup thành công.

### 3.6. Bắt và phân tích gói DNS bằng Wireshark (Đã hoàn thành)

Đây là phần thực hành thuộc mục F – Baseline và bắt gói DNS.

**Thực hiện:**

Trên Kali Linux, mở Wireshark:

```bash
wireshark
```

Chọn card mạng `eth0`, bắt đầu Capture.

Nhập Display Filter:

```text
dns
```

Trên Windows 11, gửi truy vấn:

```cmd
nslookup www.lab9.test 10.9.0.10
```

Wireshark ghi nhận các gói DNS Query và DNS Response giữa Windows 11 và Kali Linux.

#### 3.6.1. Kiểm tra truy vấn DNS loại AAAA

Ở lần kiểm tra đầu tiên, Wireshark ghi nhận truy vấn DNS loại `AAAA` cho tên miền `www.lab9.test`.

Kết quả Response:

```text
Flags: Standard query response, No error
Questions: 1
Answer RRs: 0
```

**Giải thích:**

- `AAAA` là loại bản ghi dùng để phân giải tên miền thành địa chỉ IPv6.
- Trong Forward Zone, tên miền `www.lab9.test` chỉ có bản ghi IPv4 loại `A`.
- Vì không tồn tại bản ghi `AAAA`, phản hồi không chứa địa chỉ IPv6.
- Đây không phải lỗi hoạt động của BIND9.

Để kiểm thử đúng bản ghi IPv4, tiến hành gửi truy vấn loại `A`.

**Hình 5:** Gói DNS Response loại AAAA có `Answer RRs: 0`.

#### 3.6.2. Kiểm tra DNS Query loại A

Trên Windows 11, chạy:

```cmd
nslookup -type=A www.lab9.test 10.9.0.10
```

Trên Wireshark, sử dụng Display Filter:

```text
dns.qry.name == "www.lab9.test" && dns.qry.type == 1
```

Kết quả ghi nhận:

```text
Source IP: 10.9.0.100
Destination IP: 10.9.0.10
Protocol: DNS
Transaction ID: 0x0002
Query Name: www.lab9.test
Query Type: A
```

**Phân tích:**

- `10.9.0.100` là địa chỉ của Windows 11 Victim.
- `10.9.0.10` là địa chỉ DNS-SERVER trên Kali.
- `Transaction ID` là mã dùng để liên kết truy vấn với phản hồi tương ứng.
- `Query Type A` xác định yêu cầu phân giải địa chỉ IPv4.

**Hình 6:** DNS Query loại A từ Windows 11 gửi đến Kali.

#### 3.6.3. Kiểm tra DNS Response loại A

Sau khi DNS-SERVER nhận truy vấn, BIND9 gửi gói DNS Response đến Windows 11.

Thông tin ghi nhận trên Wireshark:

```text
Domain Name System (response)

Transaction ID: 0x0002

Flags:
Standard query response, No error

Questions: 1
Answer RRs: 1
Authority RRs: 0
Additional RRs: 0

Queries:
www.lab9.test: type A, class IN

Answers:
www.lab9.test: type A, class IN, addr 172.16.6.10
```

**Kết quả phân tích:**

| Trường | Giá trị |
|---|---|
| Source IP | `10.9.0.10` |
| Destination IP | `10.9.0.100` |
| DNS Transaction ID | `0x0002` |
| Query Name | `www.lab9.test` |
| Query Type | A |
| Response Status | No error |
| Answer RRs | 1 |
| Answer IP | `172.16.6.10` |
| Response Time | Khoảng 376 microseconds |

**Đánh giá:**

Gói DNS Response có Transaction ID trùng với DNS Query tương ứng.

BIND9 đã phản hồi thành công địa chỉ IPv4 `172.16.6.10` cho tên miền `www.lab9.test`.

Kết quả chứng minh quá trình phân giải DNS giữa máy Windows 11 Victim và DNS-SERVER Kali Linux hoạt động chính xác.

**Hình 7:** DNS Response loại A hiển thị `Answer RRs: 1` và `172.16.6.10`.

### 3.7. Tổng kết các bước đã thành công

| STT | Nội dung | Kết quả |
|---|---|---|
| 1 | Cài đặt và cấu hình BIND9 | Thành công |
| 2 | Kiểm tra cấu hình `named-checkconf` | Thành công |
| 3 | Kiểm tra Forward Zone | Thành công |
| 4 | Kiểm tra Reverse Zone | Thành công |
| 5 | Khởi động dịch vụ `named` | Thành công |
| 6 | Kiểm tra phân giải DNS bằng `dig` | Thành công |
| 7 | Kiểm tra cổng DNS 53 | Thành công |
| 8 | Ping từ Windows đến DNS-SERVER | Thành công |
| 9 | Phân giải DNS bằng `nslookup` | Thành công |
| 10 | Bắt gói DNS Query bằng Wireshark | Thành công |
| 11 | Bắt gói DNS Response loại A | Thành công |
| 12 | Xác nhận DNS Response trả về `172.16.6.10` | Thành công |

**Kết luận:** Phần cấu hình BIND9, Victim và DNS Baseline nội bộ đã hoàn thành, tạo nền tảng để tiếp tục thực hiện các kịch bản DNS Spoofing và Cache Poisoning trong môi trường cô lập.

---

## 4. Các lỗi đã gặp và quá trình khắc phục (Troubleshooting)

### 4.1. Lỗi 1 – BIND9 báo unknown option 'zone'

**Lỗi gặp phải:**

Khi chạy:

```bash
sudo named-checkconf
```

Terminal hiển thị:

```text
/etc/bind/named.conf.root-hints:2: unknown option 'zone'
/etc/bind/named.conf:12: '}' expected near end of file
```

**Nguyên nhân phân tích:**

BIND9 không phân tích được cấu trúc cấu hình. Lỗi cho thấy có khả năng một khối cấu hình chưa được đóng đúng trước khi hệ thống đọc khai báo `zone`.

Tiến hành kiểm tra:

```bash
sudo cat -n /etc/bind/named.conf
sudo cat -n /etc/bind/named.conf.root-hints
```

Kết quả cho thấy file `named.conf` chứa các khai báo `include`, còn file `named.conf.root-hints` có khai báo root zone.

Do đó, không trực tiếp xóa file `root-hints` mà tiếp tục kiểm tra các file cấu hình được include.

**Cách khắc phục:**

- Kiểm tra cấu trúc dấu `{` và `}`.
- Kiểm tra dấu `;` trong các khối cấu hình.
- Kiểm tra file `named.conf.local`.
- Chạy lại `sudo named-checkconf` sau khi sửa.

**Kết quả:** BIND9 không còn báo lỗi cú pháp tổng thể.

**Hình 8:** Lỗi `unknown option 'zone'` và lỗi thiếu dấu đóng trong quá trình kiểm tra cấu hình.

### 4.2. Lỗi 2 – named.conf.local thiếu dấu đóng

**Lỗi gặp phải:**

```text
/etc/bind/named.conf.local:17: '}' expected near end of file
```

**Nguyên nhân:**

File `named.conf.local` có khối cấu hình chưa kết thúc đúng cú pháp, khiến BIND9 không thể đọc đầy đủ các khai báo zone.

**Cách khắc phục:**

Mở file:

```bash
sudo nano /etc/bind/named.conf.local
```

Chuẩn hóa cấu trúc ba zone:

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

Mỗi khối `zone` phải kết thúc bằng `};`.

Đồng thời, chỉnh lại Reverse Zone thành `0.9.10.in-addr.arpa` để tương ứng mạng `10.9.0.0/24`.

**Kiểm tra lại:**

```bash
sudo named-checkconf
```

**Kết quả:** Lệnh không báo lỗi, các file zone kiểm tra thành công.

**Hình 9:** Lỗi thiếu dấu đóng `}` trong file `named.conf.local`.

### 4.3. Lỗi 3 – Không tìm thấy dịch vụ bind9.service

**Lỗi gặp phải:**

Khi chạy:

```bash
sudo systemctl restart bind9
```

Terminal hiển thị:

```text
Failed to restart bind9.service: Unit bind9.service not found.
Unit bind9.service could not be found.
```

**Nguyên nhân:**

Trên phiên bản Kali Linux đang sử dụng, dịch vụ DNS được đăng ký trong systemd với tên `named.service` thay vì `bind9.service`.

**Cách khắc phục:**

Thay thế bằng:

```bash
sudo systemctl restart named
```

Kiểm tra:

```bash
sudo systemctl status named --no-pager
```

**Kết quả:**

```text
named.service - BIND Domain Name Server
Active: active (running)
```

**Đánh giá:** Đây là lỗi sử dụng sai tên dịch vụ, không phải lỗi cài đặt BIND9.

### 4.4. Lỗi/cảnh báo 4 – DNSSEC và Resolver không truy cập được DNS bên ngoài

**Thông báo trong Terminal:**

```text
network unreachable resolving './DNSKEY/IN'

managed-keys-zone: Unable to fetch DNSKEY set '.': timed out

resolver priming query complete: timed out
```

**Nguyên nhân:**

BIND9 được cấu hình có chức năng recursive DNS và DNSSEC Validation.

Tuy nhiên, môi trường LAB 8 sử dụng mạng DNS-LAB cô lập, nên DNS-SERVER không thể truy cập đầy đủ các máy chủ DNS bên ngoài để lấy thông tin root zone hoặc dữ liệu DNSSEC.

**Cách xử lý:**

- Kiểm tra trạng thái `named.service`.
- Kiểm tra bản ghi thuộc zone nội bộ.
- Sử dụng `dig` để xác nhận BIND9 vẫn phân giải được các tên miền `lab9.test`.

**Kết quả:**

Mặc dù xuất hiện cảnh báo DNSSEC và DNS Resolver Timeout, dịch vụ BIND9 vẫn hoạt động bình thường đối với zone nội bộ.

Các truy vấn:

```bash
dig @10.9.0.10 www.lab9.test +short
dig @10.9.0.10 portal.lab9.test +short
```

đều trả về `172.16.6.10`.

**Đánh giá:** Cảnh báo này chưa được xử lý về kết nối DNS bên ngoài nhưng không ảnh hưởng đến kết quả DNS Baseline nội bộ đã thực hiện.

### 4.5. Lỗi 5 – Gõ sai lệnh nslookup trên Windows 11

**Hiện tượng:**

Trong quá trình kiểm thử Windows 11, một lần nhập sai tên lệnh `nslookup` khiến CMD hiển thị thông báo lệnh không được nhận diện.

**Cách khắc phục:**

Nhập lại đúng cú pháp:

```cmd
nslookup www.lab9.test 10.9.0.10
```

**Kết quả:**

```text
Name: www.lab9.test
Address: 172.16.6.10
```

**Đánh giá:** Lỗi phát sinh do nhập sai cú pháp câu lệnh, không phải lỗi DNS-SERVER.

### 4.6. Hiện tượng 6 – Wireshark hiển thị Answer RRs bằng 0

**Hiện tượng:**

Trong lần bắt gói DNS đầu tiên, Wireshark ghi nhận DNS Response với:

```text
Query Type: AAAA
Answer RRs: 0
```

Ban đầu chưa xác định được địa chỉ IPv4 trong phần Answers.

**Nguyên nhân:**

Gói DNS đang quan sát là truy vấn `AAAA`, dùng để hỏi địa chỉ IPv6.

Tuy nhiên, tên miền `www.lab9.test` chỉ được cấu hình bản ghi IPv4 loại `A`.

**Cách khắc phục:**

Trên Windows 11, tạo truy vấn cụ thể loại A:

```cmd
nslookup -type=A www.lab9.test 10.9.0.10
```

Trong Wireshark, sử dụng Filter:

```text
dns.qry.name == "www.lab9.test" && dns.qry.type == 1
```

Chọn gói DNS Response và mở phần Answers.

**Kết quả:**

```text
Answer RRs: 1

www.lab9.test: type A, addr 172.16.6.10
```

**Đánh giá:** Đã phân tích đúng loại bản ghi DNS cần kiểm thử và bắt được phản hồi thành công.

### 4.7. Những vấn đề chưa kiểm tra đầy đủ

**1. Cấu hình pfSense DNSLAB**

Mạng `10.9.0.0/24` giữa Kali và Windows hoạt động, nhưng chưa có ảnh xác nhận đầy đủ cấu hình interface DNSLAB và Firewall Rules cô lập trên pfSense.

**2. Cấu hình LAB 6–7 sau khi chuyển đổi**

Ảnh `ip -br addr` của Kali trong LAB 8 chỉ thể hiện IP `10.9.0.10/24`. Vì vậy chưa thể khẳng định các dịch vụ Nginx và Proxy trên IP cũ vẫn hoạt động.

**3. DNS Forwarding đến AUTH-DNS**

File cấu hình có khai báo Forwarding đến `172.16.6.20`, nhưng chưa triển khai dịch vụ AUTH-DNS mô phỏng nên chưa thể kiểm thử.

---

## 5. Trả lời câu hỏi phân tích trong LAB 8 (Phần L.1)

### Câu 1. Tại sao `/etc/hosts` có thể ảnh hưởng đến trình duyệt nhưng `dig @DNS-SERVER` vẫn trả kết quả DNS gốc?

File `/etc/hosts` được dùng để ánh xạ tên miền sang địa chỉ IP ngay tại máy tính cục bộ.

Khi một ứng dụng sử dụng cơ chế phân giải tên miền của hệ điều hành, hệ thống có thể ưu tiên kiểm tra file hosts trước khi gửi truy vấn đến DNS Server, tùy theo cấu hình.

Ví dụ:

Nếu file hosts khai báo `www.lab9.test` trỏ đến `10.9.0.200`, trình duyệt có thể sử dụng địa chỉ này thay vì địa chỉ DNS gốc.

Trong khi đó, lệnh:

```bash
dig @10.9.0.10 www.lab9.test
```

sẽ gửi truy vấn trực tiếp đến DNS-SERVER `10.9.0.10`, không sử dụng bản ghi hosts của máy gọi.

Do đó, trình duyệt có thể bị chuyển hướng bởi file hosts, còn `dig` vẫn nhận địa chỉ hợp lệ từ BIND9.

**Kết luận:** File hosts tác động đến việc phân giải tên miền tại máy cục bộ, còn lệnh `dig @DNS-SERVER` kiểm tra trực tiếp dữ liệu từ máy chủ DNS được chỉ định.

### Câu 2. Những trường nào của DNS/UDP phải khớp để một phản hồi DNS giả có cơ hội được chấp nhận?

Để một DNS Response giả có cơ hội được chấp nhận, thông tin của phản hồi phải phù hợp với DNS Query đang chờ xử lý.

Các trường quan trọng gồm:

1. **Transaction ID (TXID):** Mã định danh DNS Query và DNS Response phải khớp.
2. **Source IP:** Phản hồi phải có địa chỉ nguồn phù hợp với DNS Server mà máy khách đang truy vấn.
3. **Destination IP:** Phải là địa chỉ máy khách hoặc resolver đang chờ phản hồi.
4. **UDP Source Port:** Phải phù hợp với cổng DNS Server.
5. **UDP Destination Port:** Phải khớp với cổng nguồn được sử dụng trong truy vấn.
6. **Query Name (QNAME):** Tên miền phải phù hợp với truy vấn ban đầu.
7. **Query Type (QTYPE):** Loại bản ghi phải tương ứng với yêu cầu, chẳng hạn A hoặc AAAA.

Ngoài ra, phản hồi cần có cấu trúc hợp lệ và phải được nhận khi truy vấn vẫn còn hiệu lực.

**Kết luận:** TXID, thông tin IP/UDP và nội dung truy vấn là các yếu tố quan trọng để resolver xác định DNS Response thuộc truy vấn nào. Tuy nhiên, việc các trường khớp không bảo đảm phản hồi giả được chấp nhận nếu resolver còn áp dụng các cơ chế bảo vệ khác.

### Câu 3. Tại sao Task 2 chỉ ảnh hưởng đến Victim hiện tại, trong khi Task 3 có thể ảnh hưởng nhiều client dùng cùng resolver?

**Task 2 – Direct DNS Spoofing:**

Trong Direct DNS Spoofing, phản hồi giả nhắm trực tiếp đến máy Victim đang gửi truy vấn DNS.

Do đó, tác động chủ yếu xảy ra với giao dịch DNS hoặc cache cục bộ của máy Victim.

**Task 3 – DNS Cache Poisoning:**

DNS Cache Poisoning nhắm vào bộ nhớ cache của máy chủ DNS Resolver.

Nếu resolver chấp nhận và lưu một bản ghi sai, các client khác sử dụng chung resolver có thể tiếp tục nhận bản ghi sai này.

**Kết luận:** Direct DNS Spoofing chủ yếu tác động vào máy nhận phản hồi trực tiếp, còn Cache Poisoning có thể mở rộng phạm vi ảnh hưởng đến nhiều client vì làm thay đổi dữ liệu trong cache DNS dùng chung.

### Câu 4. Vai trò của TTL trong DNS Cache Poisoning là gì?

TTL (Time To Live) là giá trị quy định thời gian một bản ghi DNS có thể được lưu trong bộ nhớ cache.

Khi một DNS Resolver lưu bản ghi, TTL sẽ giảm dần theo thời gian.

Nếu cache chứa bản ghi không chính xác, bản ghi đó có thể tiếp tục được sử dụng cho đến khi TTL hết hạn, bản ghi bị thay thế hoặc cache được xóa.

Ví dụ: Nếu một bản ghi có TTL là 120 giây, resolver có thể giữ bản ghi đó trong cache trong tối đa khoảng thời gian tương ứng, tùy chính sách cache.

**Kết luận:** TTL ảnh hưởng đến thời gian tồn tại của bản ghi DNS trong cache. TTL không phải cơ chế xác minh bản ghi là đúng hay sai.

### Câu 5. Tại sao VirtualBox Promiscuous Mode = Allow VMs cần thiết trong bài này?

Trong mô hình LAB 8 gốc, Kali Attacker cần quan sát lưu lượng DNS giữa Victim và DNS-SERVER.

Thông thường, card mạng chỉ nhận các gói tin dành cho nó, cùng một số loại traffic đặc biệt như broadcast.

Chế độ **Promiscuous Mode = Allow VMs** trong VirtualBox cho phép card mạng ảo nhận thêm lưu lượng giữa các máy ảo trong môi trường được cấu hình phù hợp.

Điều này hỗ trợ việc quan sát DNS Query và DNS Response để phân tích Transaction ID, địa chỉ IP và UDP Port.

So với Allow All, chế độ Allow VMs giới hạn phạm vi quan sát trong các máy ảo.

**Liên hệ thực tế:** Trong LAB 8 đã thực hiện, Kali Linux đồng thời là DNS-SERVER và dùng VMware Workstation. Do vậy, Wireshark có thể quan sát trực tiếp gói DNS gửi đến Kali mà chưa cần triển khai Attacker độc lập.

### Câu 6. Vì sao LAB 8 dùng mạng DNSLAB riêng thay vì tấn công trực tiếp DC01 DNS của LAN-DOMAIN?

Mạng DNSLAB riêng được sử dụng để bảo đảm an toàn cho môi trường thực hành.

Các lý do chính:

1. **Cô lập hoạt động kiểm thử:** Các thao tác mô phỏng không ảnh hưởng trực tiếp đến hệ thống mạng LAN-DOMAIN.
2. **Bảo vệ Active Directory:** DC01 DNS phục vụ việc phân giải tên miền và xác thực trong hệ thống Windows Domain. Nếu bị thay đổi dữ liệu DNS có thể ảnh hưởng đến hoạt động đăng nhập và truy cập dịch vụ.
3. **Hạn chế tác động ngoài phạm vi bài:** DNSLAB chỉ dành cho các máy tham gia thử nghiệm.
4. **Thuận tiện khôi phục:** Có thể xóa cache, thay đổi cấu hình hoặc phục hồi snapshot mà không làm gián đoạn hệ thống cũ.
5. **Dễ kiểm soát Firewall:** pfSense có thể áp dụng quy tắc giới hạn lưu lượng giữa DNSLAB với LAN, DMZ và MGMT.

**Kết luận:** Việc sử dụng mạng riêng giúp mô phỏng các vấn đề bảo mật DNS trong môi trường kiểm soát, tránh gây ảnh hưởng đến hệ thống thật hoặc các bài LAB trước.

### Câu 7. Khác nhau giữa Authoritative DNS, Recursive Resolver và Caching Resolver?

**1. Authoritative DNS**

Là máy chủ lưu trữ dữ liệu DNS chính thức của một zone.

Khi nhận truy vấn thuộc zone mà nó quản lý, máy chủ có thể trả lời dựa trên dữ liệu đã khai báo.

Ví dụ: BIND9 đang quản lý zone `lab9.test`.

**2. Recursive Resolver**

Là máy chủ tiếp nhận truy vấn từ client và thực hiện quá trình tìm kiếm câu trả lời DNS khi cần.

Recursive Resolver có thể truy vấn các DNS Server khác để lấy kết quả.

**3. Caching Resolver**

Là máy chủ có khả năng lưu tạm kết quả DNS đã phân giải.

Khi một client khác gửi cùng truy vấn, resolver có thể trả lời từ cache thay vì thực hiện lại toàn bộ quá trình truy vấn.

**Bảng so sánh:**

| Thành phần | Chức năng |
|---|---|
| Authoritative DNS | Cung cấp dữ liệu DNS chính thức cho zone |
| Recursive Resolver | Tìm kiếm câu trả lời DNS thay cho client |
| Caching Resolver | Lưu tạm kết quả DNS để tăng tốc truy vấn |

**Kết luận:** Một máy chủ BIND9 có thể đảm nhiệm đồng thời các vai trò trên, tùy theo cấu hình.

### Câu 8. DNSSEC giải quyết vấn đề gì và vì sao zone `.test` unsigned trong LAB 8 không tự được bảo vệ?

DNSSEC (Domain Name System Security Extensions) là tập hợp các cơ chế bổ sung bảo mật cho DNS.

DNSSEC sử dụng chữ ký số để hỗ trợ kiểm tra:

- Nguồn gốc dữ liệu DNS.
- Tính toàn vẹn của bản ghi DNS.
- Tính hợp lệ của dữ liệu dựa trên chuỗi tin cậy.

DNSSEC giúp resolver phát hiện dữ liệu DNS bị thay đổi trái phép khi zone được ký và có chuỗi xác thực hợp lệ.

Tuy nhiên, trong LAB 8, zone `lab9.test` là zone thử nghiệm chưa được cấu hình ký DNSSEC và chưa có chuỗi tin cậy tương ứng.

Vì vậy, dù BIND9 được cấu hình:

```conf
dnssec-validation auto;
```

thì zone `lab9.test` không tự động trở thành một zone có chữ ký DNSSEC.

**Kết luận:** DNSSEC giúp xác minh tính toàn vẹn và nguồn gốc dữ liệu DNS, nhưng cần cấu hình ký zone và thiết lập chuỗi tin cậy phù hợp mới có thể bảo vệ dữ liệu DNS của zone đó.

### Câu 9. Tại sao chỉ chặn UDP/53 là chưa đủ nếu muốn kiểm soát DNS trong mạng hiện đại?

DNS truyền thống thường sử dụng UDP cổng 53.

Tuy nhiên, các hệ thống DNS hiện đại còn sử dụng nhiều giao thức khác như:

- **TCP/53:** Dùng cho DNS trong một số trường hợp, chẳng hạn phản hồi lớn hoặc cần chuyển sang TCP.
- **DNS over TLS (DoT):** Thường sử dụng TCP/853 để mã hóa kết nối DNS.
- **DNS over HTTPS (DoH):** Truyền DNS qua HTTPS, thường trên cổng 443.
- **DNS over QUIC (DoQ):** Thường sử dụng UDP/853.

Nếu Firewall chỉ chặn UDP/53, máy khách vẫn có thể thực hiện các truy vấn DNS thông qua những giao thức khác.

Ngoài ra, DNS có thể được truyền qua VPN hoặc một số cơ chế tunneling.

**Kết luận:** Để kiểm soát DNS hiệu quả cần kết hợp Firewall Rules, chính sách DNS egress, kiểm soát ứng dụng và giám sát các giao thức DNS truyền thống cũng như DNS mã hóa.

### Câu 10. Nêu tối thiểu bốn biện pháp Hardening sau khi hoàn thành LAB.

**Biện pháp 1 – Phân đoạn mạng bằng Firewall**

Sử dụng pfSense để giới hạn lưu lượng giữa DNSLAB với LAN-DOMAIN, DMZ và MGMT.

Chỉ cho phép các kết nối thực sự cần thiết đối với bài thực hành.

**Biện pháp 2 – Giới hạn DNS Recursion**

Trong BIND9, sử dụng:

```conf
allow-query {
    127.0.0.1;
    10.9.0.0/24;
};

allow-recursion {
    127.0.0.1;
    10.9.0.0/24;
};
```

Cấu hình này giới hạn những client được phép truy vấn và sử dụng chức năng recursive DNS.

**Biện pháp 3 – Sử dụng DNSSEC và DNS COOKIE**

Bật DNSSEC Validation và sử dụng DNS COOKIE trong môi trường phù hợp để hỗ trợ bảo vệ DNS.

Sau khi kết thúc thực hành, cần loại bỏ những thiết lập giảm bảo vệ chỉ phục vụ kịch bản mô phỏng.

**Biện pháp 4 – Kiểm soát DNS Egress**

Cấu hình Firewall để client chỉ được truy vấn những DNS Resolver được cho phép.

Kiểm soát cả TCP/UDP 53 và những phương thức DNS mã hóa theo chính sách hệ thống.

**Biện pháp 5 – Xóa cache DNS sau thử nghiệm**

Sau khi kiểm thử, có thể xóa cache để loại bỏ những bản ghi DNS không còn phù hợp.

Trên BIND9:

```bash
sudo rndc flush
```

Trên Windows:

```cmd
ipconfig /flushdns
```

**Biện pháp 6 – Tắt Promiscuous Mode khi không sử dụng**

Không tiếp tục bật chế độ quan sát lưu lượng mở rộng trên card mạng của Attacker sau khi kết thúc thực hành.

**Biện pháp 7 – Cập nhật và giám sát hệ thống**

Cập nhật BIND9, pfSense và hệ điều hành; kiểm tra nhật ký DNS thường xuyên để phát hiện dấu hiệu bất thường.

**Kết luận:** Các biện pháp trên giúp giảm nguy cơ giả mạo DNS, hạn chế phạm vi tác động và nâng cao khả năng phát hiện sự cố.

*Lưu ý: Đây là các biện pháp đề xuất theo nội dung Hardening của LAB 8, không phải toàn bộ những thao tác đã được thực nghiệm trong giai đoạn hiện tại.*

---

## 6. Các nội dung chưa thực hiện trong LAB 8

Do giới hạn về số lượng máy ảo và mục tiêu chỉ thực hiện một phần bài lab, các nội dung sau chưa hoàn thành.

### 6.1. Cấu hình đầy đủ Firewall Rules DNSLAB trên pfSense

- Chưa có đầy đủ ảnh xác nhận các quy tắc Firewall DNSLAB.
- Chưa kiểm thử toàn bộ chính sách cô lập giữa DNSLAB, LAN-DOMAIN và MGMT.

### 6.2. Triển khai AUTH-DNS mô phỏng

- Chưa triển khai dịch vụ DNS mô phỏng trên `172.16.6.20`.
- Chưa xác nhận truy vấn `www.external.lab9.test` thông qua Forwarding.
- Chưa kiểm tra độ trễ DNS mô phỏng.

### 6.3. Task 1 – HOSTS-file Redirection

Chưa thực hiện thử nghiệm thay đổi file hosts để chuyển hướng việc phân giải tên miền trên máy Victim.

### 6.4. Task 2 – Direct DNS Spoofing

Chưa triển khai máy Kali Attacker độc lập tại `10.9.0.200` và chưa thực hiện mô phỏng phản hồi DNS giả.

### 6.5. Task 3 – DNS Cache Poisoning

Chưa thực hiện mô phỏng làm thay đổi dữ liệu DNS Cache của resolver.

### 6.6. Khôi phục và Hardening sau Attack

Chưa triển khai các kịch bản Attack nên chưa có kết quả thực nghiệm về quá trình khôi phục sau tấn công.

**Đánh giá phạm vi:** Nội dung đã hoàn thành tập trung vào việc xây dựng, vận hành và xác minh DNS Baseline nội bộ. Tỷ lệ hoàn thành theo thang điểm của LAB 8 phụ thuộc vào yêu cầu đánh giá của giảng viên.

---

## 7. Kết luận

Qua quá trình thực hành LAB 8 – Local DNS Attack, em đã triển khai thành công hệ thống DNS-SERVER BIND9 trên Kali Linux và kiểm thử khả năng phân giải tên miền từ Windows 11 trong môi trường VMware Workstation.

Các nội dung đạt được gồm:

1. Cài đặt và cấu hình BIND9 trên Kali Linux.
2. Thiết lập Forward Zone và Reverse Zone cho mạng DNS-LAB.
3. Kiểm tra cấu hình bằng `named-checkconf` và `named-checkzone`.
4. Khởi động thành công dịch vụ `named.service`.
5. Kiểm tra phân giải DNS bằng công cụ `dig`.
6. Kết nối Windows 11 đến DNS-SERVER và thực hiện `nslookup`.
7. Sử dụng Wireshark để bắt và phân tích các gói DNS Query và DNS Response.
8. Xác nhận BIND9 phản hồi chính xác địa chỉ `172.16.6.10` đối với tên miền `www.lab9.test`.

Trong quá trình thực hiện, em gặp một số lỗi như sai cú pháp file cấu hình BIND9, thiếu dấu đóng trong `named.conf.local`, sử dụng sai tên dịch vụ `bind9`, cảnh báo DNSSEC khi mạng không kết nối được đến DNS bên ngoài và nhầm lẫn giữa truy vấn DNS loại A với AAAA.

Sau khi kiểm tra, phân tích và điều chỉnh cấu hình, các lỗi ảnh hưởng trực tiếp đến hoạt động DNS nội bộ đã được khắc phục.

Kết quả thực hành cho thấy hệ thống DNS có thể tiếp nhận và xử lý truy vấn từ máy khách, đồng thời trả về địa chỉ IP chính xác theo dữ liệu đã cấu hình.

Ngoài ra, thông qua Wireshark, em hiểu rõ hơn về quá trình trao đổi gói DNS, cấu trúc DNS Query/Response, Transaction ID, các loại bản ghi DNS và cách phân tích kết quả phản hồi.

Mặc dù chưa thực hiện các nhiệm vụ DNS Spoofing và Cache Poisoning, kết quả hiện tại đã xây dựng được nền tảng cần thiết để tiếp tục thực hành các kịch bản tấn công và phòng thủ DNS trong môi trường mạng ảo cô lập.

---

## 8. Tài liệu tham khảo

1. **LAB8_Local_DNS_Attack_pfSense_2026.docx** – Tài liệu hướng dẫn thực hành Local DNS Attack.
2. **LAB6_HKPhong_1150070034.docx** – Báo cáo LAB 6: Xác thực Active Directory và chính sách truy cập trên pfSense.
3. **LAB7_HKPhong_1150070034.docx** – Báo cáo LAB 7: Xây dựng chính sách Web Protection trên mô hình pfSense + Web Proxy.
4. **01_DNS_SERVER** – Bộ tài nguyên cấu hình DNS-SERVER BIND9 gồm các file `named.conf.options`, `named.conf.local`, `db.lab9.test`, `db.10.9.0` và `README.txt`.
5. **Wireshark** – Công cụ phân tích gói tin mạng và giao thức DNS.
6. **BIND9** – Dịch vụ DNS được sử dụng để cấu hình và kiểm thử Forward/Reverse DNS.

---

## 9. Danh sách hình ảnh minh chứng

| STT | Tên hình | Nội dung |
|---|---|---|
| Hình 1 | Kiểm tra BIND9 | Cấu hình hợp lệ và dịch vụ `named` chạy thành công |
| Hình 2 | Kiểm tra DIG | Phân giải Forward và Reverse DNS |
| Hình 3 | Kiểm tra IP và Port 53 | Kali có IP `10.9.0.10` và BIND9 lắng nghe cổng 53 |
| Hình 4 | Windows 11 DNS Test | Ping và NSLookup thành công |
| Hình 5 | DNS AAAA Response | Phản hồi AAAA không có bản ghi trả lời |
| Hình 6 | DNS Query A | Windows 11 gửi DNS Query đến Kali |
| Hình 7 | DNS Response A | BIND9 trả về `172.16.6.10` |
| Hình 8 | Lỗi named-checkconf | `unknown option 'zone'` |
| Hình 9 | Lỗi named.conf.local | Thiếu dấu đóng cấu hình |

**Kết thúc báo cáo LAB 8 – Local DNS Attack.**
**link YT:https://www.youtube.com/channel/UCUsXIWdZCNjI1o2EzL0ijhA**
