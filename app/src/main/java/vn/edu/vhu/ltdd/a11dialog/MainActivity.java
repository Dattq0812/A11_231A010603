package vn.edu.vhu.ltdd.a11dialog;

import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "A11_231A010603";

    private final List<MonAn> danhSachGoc = new ArrayList<>();
    private final List<MonAn> danhSach = new ArrayList<>();
    private MonAnAdapter adapter;
    private ListView lvMonAn;

    // Trạng thái bộ lọc NC1 & NC2
    private String tuKhoaHienTai = "";
    private int mucGiaHienTai = 0; // 0: Tất cả, 1: <= 40.000, 2: > 40.000

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        lvMonAn = findViewById(R.id.lvMonAn);
        TextView tvTrong = findViewById(R.id.tvTrong);

        taoDuLieuMau();
        danhSach.addAll(danhSachGoc);

        adapter = new MonAnAdapter(this, danhSach);
        lvMonAn.setAdapter(adapter);
        lvMonAn.setEmptyView(tvTrong);

        registerForContextMenu(lvMonAn);
    }

    private void taoDuLieuMau() {
        danhSachGoc.add(new MonAn("Phở bò tái", "Nước dùng ninh xương 8 giờ", 45000, R.drawable.mon1));
        danhSachGoc.add(new MonAn("Bún chả Hà Nội", "Chả nướng than hoa", 50000, R.drawable.mon2));
        danhSachGoc.add(new MonAn("Cơm tấm sườn", "Sườn nướng mật ong", 40000, R.drawable.mon3));
        danhSachGoc.add(new MonAn("Bánh mì thịt nguội", "Pate nhà làm", 25000, R.drawable.mon4));
    }

    private void apDungBoLoc() {
        String key = tuKhoaHienTai.trim().toLowerCase();
        danhSach.clear();
        for (MonAn mon : danhSachGoc) {
            boolean khopTen = key.isEmpty() || mon.getTen().toLowerCase().contains(key);
            boolean khopGia = (mucGiaHienTai == 0)
                    || (mucGiaHienTai == 1 && mon.getGia() <= 40000)
                    || (mucGiaHienTai == 2 && mon.getGia() > 40000);
            if (khopTen && khopGia) {
                danhSach.add(mon);
            }
        }
        adapter.notifyDataSetChanged();
    }

    // 1. OPTIONS MENU
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        // NC1: SearchView lọc danh sách theo tên khi đang gõ
        MenuItem searchItem = menu.findItem(R.id.action_tim_kiem);
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint("Tìm tên món...");
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    tuKhoaHienTai = query;
                    apDungBoLoc();
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    tuKhoaHienTai = newText;
                    apDungBoLoc();
                    return true;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_them) {
            hienDialogThemSua(-1);
            return true;
        } else if (id == R.id.action_loc_gia) {
            hienDialogLocGia();
            return true;
        } else if (id == R.id.action_sap_xep_ten) {
            Collections.sort(danhSachGoc, Comparator.comparing(MonAn::getTen));
            apDungBoLoc();
            Toast.makeText(this, R.string.da_sap_xep_ten, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_sap_xep_gia) {
            Collections.sort(danhSachGoc, (a, b) -> Integer.compare(a.getGia(), b.getGia()));
            apDungBoLoc();
            Toast.makeText(this, R.string.da_sap_xep_gia, Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_xoa_het) {
            xacNhanXoaHet();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // NC2: Dialog chọn mức giá bằng setSingleChoiceItems
    private void hienDialogLocGia() {
        String[] tuyChon = {"Tất cả", "Dưới hoặc bằng 40.000 đ", "Trên 40.000 đ"};
        final int[] tamChon = {mucGiaHienTai};
        new AlertDialog.Builder(this)
                .setTitle(R.string.loc_gia)
                .setSingleChoiceItems(tuyChon, mucGiaHienTai, (d, which) -> tamChon[0] = which)
                .setPositiveButton(R.string.ap_dung, (d, w) -> {
                    mucGiaHienTai = tamChon[0];
                    apDungBoLoc();
                    Toast.makeText(this, "Lọc: " + tuyChon[mucGiaHienTai], Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.huy, null)
                .show();
    }

    // 2. CONTEXT MENU
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo info) {
        super.onCreateContextMenu(menu, v, info);
        if (v.getId() == R.id.lvMonAn) {
            AdapterView.AdapterContextMenuInfo i = (AdapterView.AdapterContextMenuInfo) info;
            menu.setHeaderTitle(danhSach.get(i.position).getTen());
            getMenuInflater().inflate(R.menu.menu_context, menu);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info == null) return super.onContextItemSelected(item);

        int viTri = info.position;
        int id = item.getItemId();
        if (id == R.id.ctx_sua) {
            hienDialogThemSua(viTri);
            return true;
        } else if (id == R.id.ctx_xoa) {
            xacNhanXoaMot(viTri);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    // 3. DIALOG & SNACKBAR
    private void hienChiTiet(MonAn mon) {
        new AlertDialog.Builder(this)
                .setTitle(mon.getTen())
                .setMessage(getString(R.string.chi_tiet_format,
                        mon.getMoTa(), MonAn.dinhDangGia(mon.getGia())))
                .setPositiveButton(R.string.dong, null)
                .show();
    }

    private void xacNhanXoaMot(int viTri) {
        MonAn mon = danhSach.get(viTri);
        new AlertDialog.Builder(this)
                .setTitle(R.string.xac_nhan_xoa)
                .setMessage(getString(R.string.hoi_xoa, mon.getTen()))
                .setPositiveButton(R.string.xoa, (d, w) -> xoaCoHoanTac(viTri))
                .setNegativeButton(R.string.huy, null)
                .show();
    }

    private void xacNhanXoaHet() {
        if (danhSach.isEmpty()) {
            Toast.makeText(this, R.string.danh_sach_trong, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.xac_nhan_xoa)
                .setMessage(getString(R.string.hoi_xoa_het, danhSach.size()))
                .setPositiveButton(R.string.xoa_het, (d, w) -> {
                    List<MonAn> banSaoLuu = new ArrayList<>(danhSachGoc);
                    danhSachGoc.clear();
                    apDungBoLoc();
                    Snackbar.make(lvMonAn, R.string.da_xoa_het, Snackbar.LENGTH_LONG)
                            .setAction(R.string.hoan_tac, v -> {
                                danhSachGoc.addAll(banSaoLuu);
                                apDungBoLoc();
                            })
                            .show();
                })
                .setNegativeButton(R.string.huy, null)
                .show();
    }

    private void xoaCoHoanTac(int viTri) {
        MonAn daXoa = danhSach.remove(viTri);
        int viTriGoc = danhSachGoc.indexOf(daXoa);
        if (viTriGoc >= 0) danhSachGoc.remove(viTriGoc);
        adapter.notifyDataSetChanged();
        Log.d(TAG, "Đã xóa " + daXoa.getTen() + " tại vị trí " + viTri);

        Snackbar.make(lvMonAn, getString(R.string.da_xoa, daXoa.getTen()), Snackbar.LENGTH_LONG)
                .setAction(R.string.hoan_tac, v -> {
                    if (viTriGoc >= 0) danhSachGoc.add(viTriGoc, daXoa);
                    danhSach.add(viTri, daXoa);
                    adapter.notifyDataSetChanged();
                    lvMonAn.smoothScrollToPosition(viTri);
                })
                .show();
    }

    private void hienDialogThemSua(int viTri) {
        boolean themMoi = (viTri < 0);
        View v = LayoutInflater.from(this).inflate(R.layout.dialog_mon_an, null, false);
        EditText edtTen = v.findViewById(R.id.edtTen);
        EditText edtMoTa = v.findViewById(R.id.edtMoTa);
        EditText edtGia = v.findViewById(R.id.edtGia);

        if (!themMoi) {
            MonAn mon = danhSach.get(viTri);
            edtTen.setText(mon.getTen());
            edtMoTa.setText(mon.getMoTa());
            edtGia.setText(String.valueOf(mon.getGia()));
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(themMoi ? R.string.them_mon : R.string.sua_mon)
                .setView(v)
                .setPositiveButton(R.string.luu, null)
                .setNegativeButton(R.string.huy, null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(btn -> {
            String ten = edtTen.getText().toString().trim();
            String moTa = edtMoTa.getText().toString().trim();
            String giaStr = edtGia.getText().toString().trim();

            if (ten.isEmpty()) {
                edtTen.setError(getString(R.string.err_ten));
                return;
            }
            int gia;
            try {
                gia = Integer.parseInt(giaStr);
            } catch (NumberFormatException e) {
                edtGia.setError(getString(R.string.err_gia));
                return;
            }
            if (gia <= 0) {
                edtGia.setError(getString(R.string.err_gia_duong));
                return;
            }

            if (themMoi) {
                danhSachGoc.add(0, new MonAn(ten, moTa, gia, R.drawable.mon1));
                apDungBoLoc();
                lvMonAn.smoothScrollToPosition(0);
            } else {
                MonAn mon = danhSach.get(viTri);
                mon.setTen(ten);
                mon.setMoTa(moTa);
                mon.setGia(gia);
                apDungBoLoc();
            }
            dialog.dismiss();
            Toast.makeText(this, themMoi ? R.string.da_them : R.string.da_sua,
                    Toast.LENGTH_SHORT).show();
        });
    }
}