package com.gbeatty.arxivexplorer.base;

import android.graphics.Color;
import android.view.View;

import androidx.activity.ComponentActivity;
import androidx.activity.SystemBarStyle;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Newer Android versions draw apps behind the status and navigation bars. This keeps the content
 * clear of them, with the toolbar color showing behind the status bar.
 */
public final class EdgeToEdge {

    private EdgeToEdge() {
    }

    /**
     * Call before setContentView.
     */
    public static void enable(ComponentActivity activity) {
        androidx.activity.EdgeToEdge.enable(activity,
                SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT));
    }

    /**
     * @param root   gets space at the top and sides
     * @param bottom gets space at the bottom
     */
    public static void applyInsets(View root, View bottom) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            root.setPadding(insets.left, insets.top, insets.right, 0);
            bottom.setPadding(bottom.getPaddingLeft(), bottom.getPaddingTop(),
                    bottom.getPaddingRight(), insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }
}
