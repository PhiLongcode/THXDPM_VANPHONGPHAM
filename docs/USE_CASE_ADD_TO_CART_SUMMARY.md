# Tóm tắt Use Case: Thêm sản phẩm vào giỏ hàng

## Mục đích
Cho phép khách hàng thêm sản phẩm vào giỏ hàng để chuẩn bị cho việc thanh toán.

## Các bước thực hiện

1. **Khách hàng chọn sản phẩm** và nhấn nút "Thêm vào giỏ hàng"
2. **Hệ thống kiểm tra** tình trạng tồn kho của sản phẩm
3. **Hệ thống xử lý** và phản hồi cho khách hàng

## 3 Kịch bản có thể xảy ra

### ✅ Kịch bản 1: Thêm thành công
- **Điều kiện**: Sản phẩm còn trong kho và số lượng đủ
- **Hành động**: Sản phẩm được thêm vào giỏ hàng, tổng tiền được tính tự động
- **Kết quả**: Khách hàng thấy thông báo thành công và giỏ hàng được cập nhật

### ❌ Kịch bản 2: Sản phẩm hết hàng
- **Điều kiện**: Sản phẩm không còn trong kho (số lượng = 0)
- **Hành động**: Hệ thống không thêm sản phẩm vào giỏ hàng
- **Kết quả**: Khách hàng nhận thông báo "Sản phẩm hiện đã hết hàng"

### ⚠️ Kịch bản 3: Số lượng không đủ
- **Điều kiện**: Sản phẩm còn trong kho nhưng số lượng ít hơn yêu cầu
- **Hành động**: Hệ thống không thêm sản phẩm vào giỏ hàng
- **Kết quả**: Khách hàng nhận thông báo "Chỉ còn [X] sản phẩm trong kho"

## Tính năng chính

✅ **Tự động tính tổng tiền**: Mỗi khi thêm sản phẩm, tổng tiền được tính lại tự động  
✅ **Gộp sản phẩm trùng lặp**: Nếu sản phẩm đã có trong giỏ, hệ thống sẽ tăng số lượng  
✅ **Hỗ trợ khách hàng**: Cả người dùng đã đăng nhập và khách hàng đều có thể sử dụng  
✅ **Kiểm tra tồn kho thời gian thực**: Đảm bảo chỉ bán sản phẩm còn trong kho  

## Lợi ích cho khách hàng

- ⚡ **Nhanh chóng**: Thêm sản phẩm vào giỏ hàng chỉ trong vài giây
- 🛡️ **An toàn**: Không thể thêm sản phẩm hết hàng vào giỏ
- 📊 **Minh bạch**: Luôn biết được số lượng sản phẩm còn lại
- 💰 **Tiện lợi**: Tổng tiền được tính tự động, không cần tính thủ công

## Ví dụ thực tế

**Tình huống 1**: Khách hàng muốn mua 3 áo thun, kho còn 5 áo  
→ ✅ Thêm thành công, tổng tiền được cập nhật

**Tình huống 2**: Khách hàng muốn mua 1 đôi giày, kho hết hàng  
→ ❌ Thông báo "Sản phẩm hiện đã hết hàng"

**Tình huống 3**: Khách hàng muốn mua 10 túi xách, kho chỉ còn 3 túi  
→ ⚠️ Thông báo "Chỉ còn 3 sản phẩm trong kho"

---

*Tài liệu này mô tả chức năng cơ bản của hệ thống. Các tính năng nâng cao có thể được bổ sung theo yêu cầu.*

