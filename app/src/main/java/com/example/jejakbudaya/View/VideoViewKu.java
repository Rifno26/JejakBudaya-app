package com.example.jejakbudaya.view;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.VideoView;

/**
 * VideoView biasa, tapi memberi tahu Fragment saat video mulai diputar
 * (termasuk lewat tombol Play milik MediaController), supaya audio
 * bisa dijeda dan hanya satu media yang bersuara.
 */
public class VideoViewKu extends VideoView {

    private Runnable saatMulai;

    public VideoViewKu(Context context) { super(context); }
    public VideoViewKu(Context context, AttributeSet attrs) { super(context, attrs); }
    public VideoViewKu(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setSaatMulai(Runnable r) { this.saatMulai = r; }

    @Override
    public void start() {
        if (saatMulai != null) saatMulai.run();
        super.start();
    }
}
