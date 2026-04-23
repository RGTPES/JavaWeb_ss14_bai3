Bắt đầu
↓
Mở Session
↓
Begin Transaction
↓
Lấy Product với PESSIMISTIC_WRITE
↓
Product có tồn tại không?
├─ Không → rollback / báo lỗi
└─ Có
↓
Kiểm tra stock >= quantity?
├─ Không → rollback / báo "Hết hàng"
└─ Có
↓
Tạo Order
↓
Trừ stock
↓
Lưu Order + cập nhật Product
↓
Commit
↓
Thông báo thành công