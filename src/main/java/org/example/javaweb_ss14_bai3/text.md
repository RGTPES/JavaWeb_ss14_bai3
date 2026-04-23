PHẦN 1 – BÁO CÁO PHÂN TÍCH VÀ THIẾT KẾ GIẢI PHÁP
1. Phân tích bài toán I/O
   Input

Dữ liệu đầu vào của nghiệp vụ “Mua ngay” gồm:

productId: mã sản phẩm cần mua
customerId: mã khách hàng
quantity: số lượng muốn mua

Ví dụ:

productId = 1
customerId = 101
quantity = 1
Output

Kết quả đầu ra có thể là:

Trường hợp thành công
Tạo được đơn hàng Order
Trừ tồn kho thành công
Trả về thông báo:
"Đặt hàng thành công"
Trường hợp thất bại
Nếu hết hàng:
"Hết hàng"
Nếu xảy ra tranh chấp dữ liệu do nhiều người cùng mua:
"Hệ thống đang bận, vui lòng thử lại sau"
Nếu lỗi hệ thống:
"Có lỗi xảy ra, vui lòng thử lại sau"
2. Phân tích vấn đề bán lố

Trong Flash Sale, rất nhiều người cùng bấm “Mua ngay” tại cùng một thời điểm.

Ví dụ kho chỉ còn:

stock = 1

Có 2 luồng cùng chạy:

Luồng 1
đọc stock = 1
thấy đủ hàng
chuẩn bị trừ kho
Luồng 2
cũng đọc stock = 1
thấy đủ hàng
cũng chuẩn bị trừ kho

Nếu không có cơ chế khóa hoặc kiểm soát transaction tốt, cả 2 luồng đều tạo đơn thành công.

Kết quả:

hệ thống xác nhận bán cho 2 người
trong khi thực tế chỉ còn 1 sản phẩm

Đây chính là lỗi Over-selling.

3. Nguyên nhân kỹ thuật

Nếu chỉ kiểm tra kiểu:

if (product.getStock() > 0) {
product.setStock(product.getStock() - 1);
}

thì thao tác:

đọc tồn kho
kiểm tra tồn kho
trừ tồn kho
tạo đơn hàng

không còn nguyên tử khi có nhiều transaction chạy song song.

Nguyên nhân là do tranh chấp đồng thời giữa nhiều luồng truy cập cùng một dòng dữ liệu sản phẩm.

4. Đề xuất giải pháp

Có 2 hướng phổ biến:

Cách 1: Optimistic Lock bằng @Version

Ý tưởng:

thêm trường version vào entity Product
khi nhiều transaction cùng sửa một sản phẩm, Hibernate sẽ kiểm tra version
nếu transaction khác đã cập nhật trước, transaction sau sẽ bị lỗi OptimisticLockException
Ưu điểm
hiệu năng tốt khi xung đột ít
không khóa cứng dữ liệu lâu
Nhược điểm
trong Flash Sale xung đột cực cao, sẽ có nhiều request bị fail và retry
Cách 2: Pessimistic Write Lock

Ý tưởng:

khi đọc sản phẩm để xử lý mua hàng, dùng khóa ghi:
LockMode.PESSIMISTIC_WRITE
transaction khác muốn sửa cùng sản phẩm phải chờ
Ưu điểm
ngăn bán lố rất hiệu quả
phù hợp bài toán số lượng ít, tranh chấp cao như Flash Sale
Nhược điểm
có thể làm giảm hiệu năng nếu lượng truy cập cực lớn
5. Giải pháp chọn cho bài này
   Chọn: Pessimistic Write Lock

Vì:

số lượng hàng rất ít
số lượng người mua đồng thời rất lớn
ưu tiên tính chính xác hơn tốc độ
cần đảm bảo không bán quá số lượng tồn kho

Nên dùng khóa ghi để chỉ cho phép từng transaction xử lý sản phẩm tại một thời điểm.

6. Thiết kế luồng xử lý
   Các bước tuần tự
   Bắt đầu transaction
   Dùng PESSIMISTIC_WRITE để lấy sản phẩm
   Kiểm tra sản phẩm có tồn tại không
   Kiểm tra tồn kho có đủ không
   Nếu không đủ:
   rollback
   trả về "Hết hàng"
   Nếu đủ:
   tạo đơn hàng mới
   trừ tồn kho
   lưu Order
   cập nhật Product
   Commit transaction
   Trả về "Đặt hàng thành công"
   Nếu có lỗi tranh chấp hoặc khóa:
   rollback
   trả về "Hệ thống đang bận, vui lòng thử lại sau"
   Nếu có lỗi khác:
   rollback
   trả về "Có lỗi xảy ra, vui lòng thử lại sau"