# Flash Sale - Chống bán lố (Over-selling)

## 1. Phân tích bài toán (Input / Output)

### Input:
- productId: ID sản phẩm (iPhone 15)
- quantity: số lượng khách muốn mua (thường = 1)

### Output:
- Nếu đủ hàng:
  → Tạo Order thành công
  → Trừ stock
  → Trả về "Mua thành công"
- Nếu hết hàng:
  → Không tạo Order
  → Trả về "Hết hàng"
- Nếu có tranh chấp (concurrency):
  → Trả về "Hệ thống đang bận, vui lòng thử lại sau"

---

## 2. Vấn đề (Over-selling)

Khi nhiều người cùng mua:

Thread A đọc stock = 1  
Thread B cũng đọc stock = 1

→ Cả 2 đều thấy đủ hàng  
→ Cả 2 cùng trừ → stock = -1

→ Bán lố

---

## 3. Nguyên nhân

- Không có Transaction đúng
- Không có Lock
- Isolation level thấp
- Không kiểm soát concurrent access

---

## 4. Giải pháp đề xuất

### ✔️ Sử dụng Optimistic Lock (Khuyến nghị)

Dùng annotation:

@Version

Cơ chế:
- Mỗi record có version
- Khi update → kiểm tra version
- Nếu version thay đổi → throw OptimisticLockException

👉 Ngăn ghi đè dữ liệu khi có nhiều thread

---

### ✔️ Alternative: Pessimistic Lock

- Lock row ngay khi đọc
- Dùng:
  LockMode.PESSIMISTIC_WRITE

👉 Đảm bảo chỉ 1 thread được sửa

---

## 5. Thiết kế luồng xử lý

### Flow:

1. Begin Transaction
2. Lấy Product (có lock hoặc version)
3. Kiểm tra stock
   - Nếu stock <= 0 → throw Exception
4. Trừ stock
5. Tạo Order
6. Commit
7. Nếu lỗi:
   - Rollback
   - Thông báo lỗi

---

## 6. Kết luận

Để tránh bán lố:

- Phải dùng Transaction
- Phải có Lock (Optimistic/Pessimistic)
- Phải xử lý Exception concurrency

→ Đây là kỹ thuật bắt buộc trong hệ thống Flash Sale