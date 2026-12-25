# Lab A11 – Dialog, Toast & Menu (Thực đơn quán ăn nâng cấp)

Ứng dụng Android **Thực đơn quán ăn** (nâng cấp từ **Lab A9**) được xây dựng bằng **Java + XML**, thực hành **Options Menu**, **Context Menu**, **AlertDialog**, **Custom Dialog (`setView`)**, **Toast**, **Snackbar (Hoàn tác)**, cùng 2 bài nâng cao **NC1 (`SearchView` trên Options Menu)** và **NC2 (`Dialog` lọc mức giá bằng `setSingleChoiceItems`)**.

## Thông tin sinh viên
- **Họ và tên:** Trần Quốc Đạt
- **MSSV:** 231A010603
- **Học phần:** INT4211 – Lập trình trên các thiết bị di động (Trường Đại học Văn Hiến)
- **Package name:** `vn.edu.vhu.ltdd.a11dialog`

## Tính năng chính
1. **Options Menu (`res/menu/menu_main.xml`):**
   - Nút **Thêm món (`+`)**: hiển thị trực tiếp trên thanh tiêu đề (`showAsAction="always"`).
   - Menu ba chấm (`showAsAction="never"`): **Sắp xếp theo tên**, **Sắp xếp theo giá**, **Xóa tất cả**.
2. **Context Menu (`res/menu/menu_context.xml`):**
   - Giữ lâu một dòng trong `ListView` để mở menu ngữ cảnh (tiêu đề là tên đúng món đó) với 2 lựa chọn: **Sửa món** và **Xóa**.
   - Đọc vị trí dòng chính xác thông qua `AdapterView.AdapterContextMenuInfo.position`.
   - Đã xóa `setOnItemLongClickListener` cũ của Lab A9 để không nuốt sự kiện mở context menu.
3. **AlertDialog & Custom Dialog:**
   - Chạm một dòng → mở hộp thoại xem chi tiết món ăn.
   - Bấm **Xóa** / **Xóa tất cả** → hỏi xác nhận rõ ràng (nêu đúng tên món / số lượng món), nút hành động là động từ cụ thể.
   - Hộp thoại **Thêm / Sửa món** tự thiết kế bằng `setView(R.layout.dialog_mon_an)`: ghi đè `OnClickListener` của `BUTTON_POSITIVE` **sau khi gọi `dialog.show()`** để hộp thoại không tự đóng khi dữ liệu chưa hợp lệ.
4. **Snackbar Hoàn tác:**
   - Sau khi xác nhận xóa một món (hoặc xóa tất cả), hiện `Snackbar` kèm nút **HOÀN TÁC** để khôi phục lại món về đúng vị trí cũ (`danhSach.add(viTri, daXoa)`).

## Bài nâng cao đã thực hiện

### NC1: Thêm `SearchView` vào Options Menu
- Khai báo `<item android:id="@+id/action_tim_kiem" app:actionViewClass="androidx.appcompat.widget.SearchView" app:showAsAction="always|collapseActionView" />` trong `res/menu/menu_main.xml`.
- Lọc danh sách món ăn theo tên ngay khi người dùng gõ thông qua `SearchView.OnQueryTextListener` trên `danhSachGoc` và `danhSachHienThi`.

### NC2: Dialog lọc mức giá bằng `setSingleChoiceItems`
- Thêm mục **Lọc theo mức giá** trong menu ba chấm (`res/menu/menu_main.xml`).
- Mở `AlertDialog` sử dụng `setSingleChoiceItems` với 3 lựa chọn: `Tất cả`, `Dưới hoặc bằng 40.000 đ`, `Trên 40.000 đ`.
- Chỉ áp dụng bộ lọc khi người dùng bấm nút **Áp dụng** (`PositiveButton`).

## Cấu trúc thư mục chính
```text
app/src/main/
├── java/vn/edu/vhu/ltdd/a11dialog/
│   ├── MainActivity.java
│   ├── MonAn.java
│   └── MonAnAdapter.java
└── res/
    ├── drawable/
    │   └── mon1.jpg ... mon5.jpg
    ├── layout/
    │   ├── activity_main.xml
    │   ├── dialog_mon_an.xml
    │   └── item_mon_an.xml
    ├── menu/
    │   ├── menu_main.xml
    │   └── menu_context.xml
    └── values/
        └── strings.xml
```

## Cách chạy & kiểm thử
1. Chép project **Lab A9** thành `A11_231A010603` và đổi package sang `vn.edu.vhu.ltdd.a11dialog` bằng **Refactor → Rename**.
2. Mở bằng **Android Studio**, chờ Gradle sync hoàn tất (đảm bảo có thư viện `com.google.android.material` cho `Snackbar`).
3. Chạy trên máy ảo (API 24+) và kiểm thử theo bảng 8 kịch bản trong báo cáo.
