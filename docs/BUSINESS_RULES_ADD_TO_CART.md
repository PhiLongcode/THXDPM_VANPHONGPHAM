# Business Rules – Use Case “Add To Cart”

Tài liệu này trình bày toàn bộ quy tắc nghiệp vụ ở cấp Domain cho use case “Add To Cart”. Mục tiêu là mô tả bằng văn bản cách các entity và value object phối hợp với nhau để bảo vệ tính nhất quán của giỏ hàng, không dựa vào bất kỳ đoạn mã nguồn nào.

---

## 1. Cart (Aggregate Root)

Cart là đại diện duy nhất của một giỏ hàng. Mọi thay đổi đối với giỏ hàng đều phải đi qua Cart nhằm bảo đảm toàn bộ quy tắc nghiệp vụ được thực thi đồng nhất.

### 1.1. Khởi tạo giỏ hàng
- Mỗi giỏ hàng phải gắn với đúng một người dùng. Không có khái niệm giỏ hàng “vô chủ”.
- Khi khởi tạo, Cart tự sinh định danh duy nhất và tạo danh sách sản phẩm trống.
- Giỏ hàng mới không kế thừa dữ liệu từ giỏ khác; mọi trạng thái được bắt đầu lại hoàn toàn.

### 1.2. Thêm sản phẩm vào giỏ
- Trước khi thêm, Cart bắt buộc phải có ảnh chụp tồn kho (Inventory Snapshot) để đảm bảo dữ liệu về giá, thuế và số lượng là nhất quán tại thời điểm thao tác.
- Nếu Snapshot cho biết sản phẩm đã hết hàng, thao tác phải dừng ngay và thông báo lỗi “hết hàng”.
- Nếu Snapshot còn hàng nhưng không đủ để đáp ứng yêu cầu, thao tác cũng phải dừng và thông báo rõ số lượng tối đa hiện có.
- Một sản phẩm chỉ được xuất hiện duy nhất một dòng trong Cart. Nếu người dùng thêm lại cùng sản phẩm, Cart kiểm tra khả năng cộng dồn và chỉ cập nhật số lượng của dòng hiện tại.
- Tổng số lượng sau khi cộng dồn không được vượt quá số lượng còn lại trong kho. Nếu vượt, thao tác bị từ chối.
- Sau mỗi lần thêm thành công (kể cả tạo mới hay cộng dồn), Cart phải phát hành một sự kiện domain để các hệ thống khác có thể lắng nghe (ví dụ: cập nhật thống kê, gửi thông báo).

### 1.3. Tính toán tổng giá trị
- Cart chịu trách nhiệm cung cấp ba loại tổng: tổng chưa gồm thuế (subtotal), tổng thuế, và tổng sau thuế.
- Từng tổng được tính bằng cách cộng kết quả của các dòng CartItem, bảo đảm không bỏ sót dòng nào và giữ đúng độ chính xác tiền tệ.
- Việc tính tổng luôn dựa trên dữ liệu snapshot (đơn giá và thuế suất được chụp tại thời điểm thêm) thay vì đọc trực tiếp từ sản phẩm hiện tại.

### 1.4. Quản lý domain event
- Cart duy trì một danh sách sự kiện phát sinh trong quá trình xử lý.
- Khi ứng dụng cần gửi sự kiện ra ngoài, Cart cung cấp cơ chế “kéo hết sự kiện và xóa” để tránh phát lặp.

---

## 2. CartItem (Entity con trong Aggregate)

CartItem đại diện cho từng dòng sản phẩm trong giỏ. Mỗi CartItem lưu giữ snapshot riêng biệt về số lượng, giá và thuế của sản phẩm đó.

### 2.1. Tạo dòng sản phẩm
- CartItem chỉ tồn tại thông qua Cart; người dùng không thể tạo hoặc sửa CartItem trực tiếp.
- Khi tạo mới, CartItem lưu lại sản phẩm, số lượng, đơn giá và thuế suất tại đúng thời điểm thêm vào giỏ.
- Dữ liệu này mang tính “đóng băng”: giá hay thuế của CartItem không thay đổi dù về sau giá thị trường biến động.

### 2.2. Cập nhật số lượng
- Khi Cart yêu cầu cộng dồn, CartItem chỉ thực hiện phép cộng số lượng đã được Cart kiểm tra trước đó.
- Số lượng mới luôn phải là số dương và tuân theo constraint của value object Quantity.

### 2.3. Phép tính ở cấp dòng
- CartItem tự tính được giá trị chưa thuế, thuế và tổng sau thuế cho dòng của mình bằng cách áp dụng snapshot hiện có.
- Kết quả được trả về dạng Money để tránh sai số.

---

## 3. Quantity (Value Object)

Quantity bảo vệ mọi phép nhập số lượng trong hệ thống.

- Chỉ chấp nhận giá trị nguyên dương. Mọi giá trị bằng 0, âm, hoặc không phải số đều bị từ chối.
- Khi chuyển đổi từ chuỗi sang số lượng, Quantity chịu trách nhiệm phát hiện lỗi format và mô tả lỗi một cách rõ ràng.
- Hai số lượng chỉ có thể cộng với nhau nếu mỗi số đều hợp lệ. Kết quả cộng luôn tạo ra một đối tượng Quantity mới (immutable).

---

## 4. Inventory Snapshot (Value Object)

Snapshot là bản chụp tức thời của thông tin tồn kho và giá bán. Nó xuất hiện mỗi khi hệ thống cần so sánh nhu cầu của người dùng với khả năng đáp ứng hiện tại.

- Số lượng tồn kho trong snapshot không được âm; giá trị bằng 0 nghĩa là sản phẩm đã hết.
- Snapshot cung cấp hai kiểm tra quan trọng:
  - “Hết hàng” – trả về true nếu không còn đơn vị nào.
  - “Đáp ứng được” – trả về true nếu số lượng yêu cầu không vượt quá số lượng khả dụng.
- Snapshot còn chứa giá bán, tên sản phẩm và thuế suất tại thời điểm lấy dữ liệu. Những thông tin này được dùng xuyên suốt vòng đời CartItem, không phụ thuộc vào trạng thái mới nhất ngoài kho.

---

## 5. Money (Value Object)

Money đảm bảo mọi phép toán tiền tệ đều ổn định.

- Luôn lưu trữ giá trị với hai chữ số thập phân và sử dụng cơ chế làm tròn nhất quán.
- Hỗ trợ các phép cộng và nhân với số nguyên; mỗi phép toán trả về một đối tượng Money mới.
- Việc so sánh hai giá trị tiền tệ được chuẩn hóa để tránh sai số kiểu floating-point.

---

## 6. TaxRate (Value Object)

TaxRate mô tả thuế suất áp dụng cho từng CartItem.

- Giá trị hợp lệ nằm trong khoảng từ 0% đến 100%. Mọi giá trị ngoài phạm vi sẽ bị từ chối.
- Thuế suất được lưu với bốn chữ số thập phân để giảm sai số ở phép tính sau đó.
- TaxRate cung cấp hai phép tính: xác định số tiền thuế từ một khoản tiền gốc và xác định tổng tiền đã gồm thuế. Cả hai kết quả đều được trả về dạng Money.

---

## 7. CartId, ProductId, UserId (Value Objects)

### 7.1. CartId
- Là định danh duy nhất cho mỗi giỏ hàng.
- Được tạo tự động và luôn phải có giá trị hợp lệ trước khi Cart được sử dụng.

### 7.2. ProductId
- Xác định duy nhất sản phẩm trong mọi thao tác trên giỏ hàng.
- Được dùng làm khóa trong cấu trúc dữ liệu của Cart để đảm bảo không xuất hiện dòng trùng lặp.

### 7.3. UserId
- Xác định chủ sở hữu giỏ hàng.
- Là điều kiện bắt buộc khi tạo Cart và được sử dụng khi truy vấn Cart hiện có.

---

## 8. Domain Exceptions

- **OutOfStockException** được phát sinh khi snapshot cho biết sản phẩm đã hết hàng hoàn toàn. Người dùng phải chờ restock mới tiếp tục mua.
- **InsufficientInventoryException** được phát sinh khi số lượng yêu cầu vượt quá số lượng khả dụng tại thời điểm thao tác. Thông báo luôn đi kèm số lượng tối đa hiện có để người dùng tự điều chỉnh.
- Cả hai exception đều là ngoại lệ ở cấp domain và được chuyển đổi thành thông báo thân thiện ở layer trên.

---

## 9. Domain Event

- Mỗi lần Cart được bổ sung sản phẩm thành công, hệ thống ghi nhận một sự kiện “CartItemAdded”. Sự kiện chứa thông tin về giỏ hàng, người dùng, sản phẩm và số lượng vừa thêm.
- Sự kiện này cho phép các bounded context khác đồng bộ hóa (ví dụ: thống kê hành vi, cập nhật kho, gửi email…).

---

## 10. Tổng hợp quy tắc trọng yếu

1. **Về tồn kho**  
   - Không thêm sản phẩm đã hết hàng.  
   - Không cộng dồn vượt quá số lượng còn lại.  
   - Mọi kiểm tra tồn kho dựa trên snapshot tại thời điểm người dùng thao tác.

2. **Về giá và thuế**  
   - Giá và thuế suất được chốt tại thời điểm thêm sản phẩm.  
   - Tất cả phép tính đều dựa trên snapshot, tránh phụ thuộc vào biến động sau đó.

3. **Về số lượng**  
   - Số lượng phải là số nguyên dương.  
   - Phép cộng số lượng luôn tạo đối tượng mới để tránh side-effect.

4. **Về tính toán tiền tệ**  
   - Các phép tính sử dụng Money nhằm đảm bảo không sai số.  
   - Mỗi CartItem tự tính subtotal/tax/total; Cart chỉ cộng dồn kết quả.

5. **Về event**  
   - Mỗi hành động làm thay đổi Cart phải phát sinh sự kiện tương ứng, giúp hệ thống mở rộng dễ dàng.

---

## 11. Luồng nghiệp vụ tổng quát

1. Nhận yêu cầu thêm sản phẩm kèm số lượng mong muốn.  
2. Lấy snapshot tồn kho để biết trạng thái mới nhất.  
3. Nếu snapshot cho biết không đáp ứng được → trả lỗi tương ứng.  
4. Nếu đáp ứng được:
   - Kiểm tra xem sản phẩm đã có trong giỏ hay chưa.  
   - Với sản phẩm mới: tạo CartItem mới dựa trên snapshot.  
   - Với sản phẩm đã tồn tại: cộng dồn số lượng sau khi chắc chắn không vượt quá tồn kho.  
5. Đăng ký sự kiện “CartItemAdded”.  
6. Tính toán lại các tổng phụ cần thiết để phản hồi cho người dùng.

---

## 12. Ràng buộc dữ liệu

- Mỗi giỏ hàng thuộc về một người dùng duy nhất và có định danh riêng không trùng lặp.  
- Trong một giỏ hàng, cùng một mã sản phẩm chỉ xuất hiện một dòng duy nhất.  
- Mỗi dòng lưu số lượng > 0, kèm giá và thuế suất snapshot.  
- Tổng tiền của giỏ luôn bằng tổng các dòng; tổng sau thuế = subtotal + tổng thuế.

---

## 13. Kết luận

Những quy tắc trên giúp đảm bảo rằng hành vi “Thêm vào giỏ hàng” luôn diễn ra an toàn, không phụ thuộc vào hạ tầng lưu trữ và không bị ảnh hưởng bởi những thay đổi ở layer khác. Việc mô tả rõ ràng từng trách nhiệm của entity và value object cho phép mở rộng hệ thống (thêm gateway mới, đổi cơ sở dữ liệu, v.v.) mà không phá vỡ logic cốt lõi trong Domain.
