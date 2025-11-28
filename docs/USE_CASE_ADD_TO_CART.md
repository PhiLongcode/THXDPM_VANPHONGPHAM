# Use Case: Thêm sản phẩm vào giỏ hàng (Add to Cart)

## 1. Thông tin cơ bản

- **Tên Use Case**: Thêm sản phẩm vào giỏ hàng (Add to Cart)
- **Actor**: Người dùng (User)
- **Mức độ ưu tiên**: Cao
- **Mô tả ngắn gọn**: Cho phép người dùng thêm sản phẩm vào giỏ hàng với số lượng mong muốn

## 2. Mô tả chi tiết

Người dùng có thể thêm sản phẩm vào giỏ hàng bằng cách chọn sản phẩm và chỉ định số lượng. Hệ thống sẽ kiểm tra tình trạng tồn kho và thêm sản phẩm vào giỏ hàng nếu đủ điều kiện. Sau khi thêm thành công, hệ thống sẽ tự động tính toán tổng tiền trong giỏ hàng.

## 3. Điều kiện tiên quyết (Preconditions)

- Người dùng đã truy cập vào hệ thống (có thể là người dùng đã đăng nhập hoặc khách hàng)
- Sản phẩm tồn tại trong hệ thống
- Người dùng có quyền truy cập vào chức năng mua sắm

## 4. Luồng chính (Main Flow)

### Bước 1: Người dùng thực hiện thao tác
- Người dùng chọn sản phẩm muốn mua
- Người dùng chỉ định số lượng sản phẩm (phải lớn hơn 0)
- Người dùng nhấn nút "Thêm vào giỏ hàng"

### Bước 2: Hệ thống xử lý yêu cầu
- Hệ thống nhận yêu cầu từ người dùng
- Hệ thống kiểm tra thông tin sản phẩm và số lượng tồn kho

### Bước 3: Kiểm tra điều kiện
- **Nếu sản phẩm còn trong kho và số lượng đủ**: Tiếp tục bước 4
- **Nếu sản phẩm hết hàng**: Chuyển sang Kịch bản 1
- **Nếu số lượng tồn kho ít hơn số lượng yêu cầu**: Chuyển sang Kịch bản 2

### Bước 4: Thêm sản phẩm vào giỏ hàng (Kịch bản 3)
- Hệ thống thêm sản phẩm vào giỏ hàng của người dùng
- Nếu sản phẩm đã có trong giỏ hàng, hệ thống sẽ tăng số lượng lên
- Hệ thống tự động tính toán tổng tiền trong giỏ hàng

### Bước 5: Phản hồi cho người dùng
- Hệ thống trả về thông tin giỏ hàng đã được cập nhật
- Bao gồm: danh sách sản phẩm, số lượng, giá từng sản phẩm, tổng tiền

### Bước 6: Người dùng nhận phản hồi
- Người dùng thấy thông báo thành công
- Người dùng có thể xem giỏ hàng đã được cập nhật

## 5. Các kịch bản thay thế (Alternative Flows)

### Kịch bản 1: Sản phẩm không còn trong kho

**Luồng**: Bước 1 → Bước 2 → Bước 3 (phát hiện hết hàng) → Bước 5 (thông báo lỗi) → Bước 6

**Mô tả**: 
- Khi người dùng cố gắng thêm sản phẩm vào giỏ hàng, hệ thống phát hiện sản phẩm không còn trong kho (số lượng tồn kho = 0)

**Hành động của hệ thống**:
- Hệ thống không thêm sản phẩm vào giỏ hàng
- Hệ thống hiển thị thông báo: "Sản phẩm hiện đã hết hàng"

**Kết quả**:
- Giỏ hàng không thay đổi
- Người dùng nhận được thông báo lỗi rõ ràng

### Kịch bản 2: Số lượng tồn kho ít hơn số lượng yêu cầu

**Luồng**: Bước 1 → Bước 2 → Bước 3 (phát hiện số lượng không đủ) → Bước 5 (thông báo lỗi) → Bước 6

**Mô tả**:
- Sản phẩm còn trong kho nhưng số lượng tồn kho ít hơn số lượng mà người dùng yêu cầu
- Ví dụ: Người dùng muốn mua 5 sản phẩm nhưng chỉ còn 2 sản phẩm trong kho

**Hành động của hệ thống**:
- Hệ thống không thêm sản phẩm vào giỏ hàng
- Hệ thống hiển thị thông báo: "Chỉ còn [X] sản phẩm trong kho" (với X là số lượng thực tế còn lại)

**Kết quả**:
- Giỏ hàng không thay đổi
- Người dùng biết được số lượng sản phẩm còn lại và có thể điều chỉnh số lượng yêu cầu

### Kịch bản 3: Thêm sản phẩm thành công

**Luồng**: Bước 1 → Bước 2 → Bước 3 (kiểm tra thành công) → Bước 4 → Bước 5 → Bước 6

**Mô tả**:
- Sản phẩm còn trong kho và số lượng tồn kho lớn hơn hoặc bằng số lượng người dùng yêu cầu

**Hành động của hệ thống**:
- Hệ thống thêm sản phẩm vào giỏ hàng
- Nếu sản phẩm chưa có trong giỏ hàng: Tạo mới một dòng sản phẩm
- Nếu sản phẩm đã có trong giỏ hàng: Tăng số lượng sản phẩm lên
- Hệ thống tự động tính toán lại tổng tiền trong giỏ hàng
- Hệ thống lưu trữ thông tin giỏ hàng

**Kết quả**:
- Giỏ hàng được cập nhật với sản phẩm mới hoặc số lượng mới
- Tổng tiền được tính toán chính xác
- Người dùng nhận được thông báo thành công và thông tin chi tiết giỏ hàng

## 6. Điều kiện sau khi hoàn thành (Postconditions)

### Thành công:
- Sản phẩm đã được thêm vào giỏ hàng (hoặc số lượng đã được cập nhật)
- Tổng tiền trong giỏ hàng đã được tính toán lại
- Thông tin giỏ hàng đã được lưu trữ trong hệ thống
- Người dùng có thể tiếp tục mua sắm hoặc xem giỏ hàng

### Thất bại:
- Giỏ hàng không thay đổi
- Người dùng nhận được thông báo lỗi rõ ràng
- Người dùng có thể thử lại với số lượng khác hoặc chọn sản phẩm khác

## 7. Quy tắc nghiệp vụ (Business Rules)

1. **Số lượng sản phẩm phải dương**: Số lượng yêu cầu phải lớn hơn 0
2. **Kiểm tra tồn kho**: Hệ thống phải kiểm tra số lượng tồn kho trước khi thêm vào giỏ hàng
3. **Tính tổng tiền tự động**: Mỗi khi thêm sản phẩm, hệ thống phải tự động tính lại tổng tiền
4. **Gộp sản phẩm trùng lặp**: Nếu sản phẩm đã có trong giỏ hàng, hệ thống sẽ tăng số lượng thay vì tạo dòng mới
5. **Giới hạn số lượng**: Tổng số lượng sản phẩm trong giỏ hàng không được vượt quá số lượng tồn kho
6. **Hỗ trợ khách hàng**: Hệ thống hỗ trợ cả người dùng đã đăng nhập và khách hàng (sử dụng session ID)

## 8. Yêu cầu đặc biệt (Special Requirements)

- **Hiệu suất**: Thao tác thêm vào giỏ hàng phải hoàn thành trong vòng 2 giây
- **Đồng thời**: Hệ thống phải xử lý được nhiều yêu cầu đồng thời từ nhiều người dùng
- **Bảo mật**: Chỉ người dùng sở hữu giỏ hàng mới có thể thêm sản phẩm vào giỏ hàng của mình
- **Dữ liệu**: Thông tin giỏ hàng phải được lưu trữ an toàn và có thể khôi phục

## 9. Mở rộng trong tương lai (Future Enhancements)

- Thêm sản phẩm vào danh sách yêu thích nếu hết hàng
- Gợi ý sản phẩm thay thế khi sản phẩm hết hàng
- Thông báo khi sản phẩm có lại hàng
- Giới hạn số lượng tối đa mỗi sản phẩm trong giỏ hàng (ví dụ: tối đa 99 sản phẩm)
- Tự động áp dụng mã giảm giá khi thêm sản phẩm vào giỏ hàng

## 10. Ví dụ minh họa

### Ví dụ 1: Thêm sản phẩm thành công
- **Người dùng**: Chọn sản phẩm "Áo thun nam" với số lượng 2
- **Tồn kho**: Còn 10 sản phẩm
- **Kết quả**: Thêm thành công, tổng tiền được cập nhật

### Ví dụ 2: Sản phẩm hết hàng
- **Người dùng**: Chọn sản phẩm "Giày thể thao" với số lượng 1
- **Tồn kho**: 0 sản phẩm
- **Kết quả**: Hiển thị thông báo "Sản phẩm hiện đã hết hàng"

### Ví dụ 3: Số lượng không đủ
- **Người dùng**: Chọn sản phẩm "Túi xách" với số lượng 5
- **Tồn kho**: Còn 2 sản phẩm
- **Kết quả**: Hiển thị thông báo "Chỉ còn 2 sản phẩm trong kho"

---

**Phiên bản**: 1.0  
**Ngày tạo**: 2025-11-26  
**Người soạn thảo**: Development Team

