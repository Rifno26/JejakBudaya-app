package com.example.jejakbudaya.fragment;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/** PENGGANTI SEMENTARA: dihapus setelah layar admin asli (10C-10E) dipasang. */
public class AdminSementaraFragment extends Fragment {

    public static AdminSementaraFragment baru(String judul) {
        Bundle b = new Bundle();
        b.putString("judul", judul);
        AdminSementaraFragment f = new AdminSementaraFragment();
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TextView tv = new TextView(requireContext());
        tv.setText(requireArguments().getString("judul") + "\n(segera hadir)");
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(18);
        return tv;
    }
}
