1. Thiết kế Kiến trúc & Logic
1.1 Sơ Đồ Luồng Hoạt Động (Data Flow)
```
┌─────────────────────────────────────────────────────────────────┐
│  NGƯỜI DÙNG TRUY CẬP URL: http://localhost:8080/b5/?lang=vi    │
└────────────────────────┬────────────────────────────────────────┘
                         │
                         ▼
        ┌────────────────────────────────────┐
        │ DispatcherServlet nhận request     │
        │ (đây là trái tim của Spring MVC)   │
        └────────────┬───────────────────────┘
                     │
                     ▼
      ┌──────────────────────────────────────────────┐
      │ LocaleChangeInterceptor (bộ đánh chặn)      │
      │ • Tìm kiếm tham số ?lang=... trên URL       │
      │ • Nếu tìm thấy: ghi nhận lang cần đổi       │
      │ • Yêu cầu LocaleResolver xử lý              │
      └──────────────┬───────────────────────────────┘
                     │
                     ▼
      ┌──────────────────────────────────────────────┐
      │ CookieLocaleResolver (nơi lưu trữ)          │
      │ • Kiểm tra: có lang mới từ interceptor?     │
      │ • Có: Lưu vào Cookie với tên "RIKKEIMALL_   │
      │       LOCALE" (lưu 365 ngày)                │
      │ • Không: Đọc từ cookie cũ (nếu có)         │
      │ • Nếu không có gì: Dùng locale mặc định     │
      │       (ENGLISH - tiếng Anh)                  │
      └──────────────┬───────────────────────────────┘
                     │
                     ▼
      ┌──────────────────────────────────────────────┐
      │ HomeController.index()                       │
      │ • Lấy đối tượng model để render view         │
      │ • Truyền locale hiện tại cho view            │
      └──────────────┬───────────────────────────────┘
                     │
                     ▼
      ┌──────────────────────────────────────────────┐
      │ Thymeleaf View Resolver + Template Engine   │
      │ • Tìm file index.html                        │
      │ • Phân tích các biểu thức #{...}             │
      └──────────────┬───────────────────────────────┘
                     │
                     ▼
      ┌──────────────────────────────────────────────┐
      │ MessageSource (bộ quản lý từ điển)          │
      │ • Nhận key (ví dụ: "menu.cart")              │
      │ • Nhận locale hiện tại (ví dụ: "vi")         │
      │ • Tra cứu trong file messages_vi.properties  │
      │ • Trả về: "Giỏ hàng"                         │
      └──────────────┬───────────────────────────────┘
                     │
                     ▼
      ┌──────────────────────────────────────────────┐
      │ Browser nhận HTML đã được dịch               │
      │ • Tất cả chữ đã hiển thị bằng ngôn ngữ vừa  │
      │   chọn                                       │
      │ • Browser lưu Cookie RIKKEIMALL_LOCALE       │
      └──────────────────────────────────────────────┘
```

---

1.2 Công Cụ Spring Nào "Đánh Chặn" URL Để Nhận Diện Yêu Cầu Đổi Ngôn Ngữ?

Câu trả lời: `LocaleChangeInterceptor`
Cách hoạt động:
1. Người dùng truy cập: `http://localhost:8080/b5/?lang=vi`
2. `LocaleChangeInterceptor` **bắt tất cả request trước** khi đến controller
3. Nó tìm tham số `lang=vi` trong URL
4. Nếu tìm thấy, nó yêu cầu `LocaleResolver` thay đổi locale hiện tại thành `vi`
5. Nếu không tìm thấy `lang`, hệ thống sẽ dùng locale đã lưu hoặc locale mặc định

1.3 Lựa Chọn: SessionLocaleResolver vs CookieLocaleResolver
Chọn: CookieLocaleResolver

- SessionLocaleResolver: Lưu trữ ở session → Chỉ nhớ trong phiên hiện tại (30 phút)
- CookieLocaleResolver: Lưu trữ ở cookie trình duyệt → Nhớ 365 ngày

Lý do: Yêu cầu sếp "Hôm sau vào lại trang vẫn nhớ ngôn ngữ đã chọn" → Chỉ CookieLocaleResolver thỏa mãn.

3. Kịch Bản Test Rủi Ro: Fallback ?lang=ar

**Khi người dùng nhập URL: `http://localhost:8080/b5/?lang=ar`**
1. `LocaleChangeInterceptor` phát hiện `?lang=ar` → Yêu cầu đặt locale = "ar"
2. `CookieLocaleResolver` tìm `messages_ar.properties` → Không tìm thấy
3. Spring kích hoạt **fallback mechanism** → Tìm `messages.properties` (file base)
4. `MessageSource` lấy text từ `messages.properties` (Tiếng Anh)
5. View render HTML với Tiếng Anh mặc định → Không crash, không lỗi

**Quy tắc fallback của Spring:**
```
messages_ar.properties (locale yêu cầu)
    ↓ (không tìm thấy)
messages.properties (file base fallback)
    ↓ (luôn tồn tại)
Sử dụng messages.properties
```
**Trang hiển thị bình thường, chữ bằng Tiếng Anh. Không sập, không lỗi.**

**Các trường hợp fallback khác:** `?lang=fr`, `?lang=de`, `?lang=zh` đều fallback về Tiếng Anh.

