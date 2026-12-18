package org.kleeui.camera;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

import java.util.Locale;

/** The zoom scale rotates under a fixed pointer as the user drags the lens row. */
final class ZoomDialView extends View {
    private static final float[] STOPS = {0.6f, 1f, 2f, 4f, 10f};

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private float minimum = 1f;
    private float maximum = 10f;
    private float zoom = 1f;
    private int equivalentFocalLength;

    ZoomDialView(Context context) {
        super(context);
        density = getResources().getDisplayMetrics().density;
        setVisibility(INVISIBLE);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    void update(float minimum, float maximum, float zoom, int equivalentFocalLength) {
        this.minimum = minimum;
        this.maximum = maximum;
        this.zoom = zoom;
        this.equivalentFocalLength = equivalentFocalLength;
        setContentDescription(ratioLabel(zoom));
        invalidate();
    }

    static String ratioLabel(float zoom) {
        return String.format(Locale.ROOT, "%.1f×", zoom);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float radius = width * 0.94f;
        float center = width / 2f;
        float top = dp(57);
        float origin = top + radius;
        float pixelsPerLogUnit = width / 3.2f;
        double logZoom = Math.log(zoom);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xa01b1b1b);
        canvas.drawCircle(center, origin, radius, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(0xccffffff);
        paint.setStrokeWidth(dp(1));
        canvas.drawCircle(center, origin, radius, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.CENTER);

        int first = (int) Math.ceil(Math.log(minimum) * 20);
        int last = (int) Math.floor(Math.log(maximum) * 20);
        for (int tick = first; tick <= last; tick++) {
            float x = center + (float) (tick / 20d - logZoom) * pixelsPerLogUnit;
            if (x < 0 || x > width) continue;
            float y = arcY(x - center, origin, radius);
            paint.setColor(0xaaffffff);
            paint.setStrokeWidth(dp(1));
            canvas.drawLine(x, y + dp(6), x, y + dp(11), paint);
        }
        paint.setTextSize(dp(10));
        for (float stop : STOPS) {
            if (stop < minimum - 0.001f || stop > maximum) continue;
            float x = center + (float) (Math.log(stop) - logZoom) * pixelsPerLogUnit;
            if (x < dp(15) || x > width - dp(15)) continue;
            float y = arcY(x - center, origin, radius);
            paint.setColor(Color.WHITE);
            paint.setStrokeWidth(dp(1.5f));
            canvas.drawLine(x, y + dp(5), x, y + dp(13), paint);
            canvas.drawText(stop < 1f ? "W" : (int) stop + "×", x, y + dp(24), paint);
            if (equivalentFocalLength > 0) {
                canvas.drawText(Math.round(equivalentFocalLength * stop) + " mm", x, y + dp(36), paint);
            }
        }
        paint.setColor(Color.WHITE);
        canvas.drawCircle(center, top, dp(3.5f), paint);
        paint.setShadowLayer(dp(3), 0, dp(1), Color.BLACK);
        paint.setTextSize(dp(23));
        canvas.drawText(ratioLabel(zoom), center, dp(25), paint);
        if (equivalentFocalLength > 0) {
            paint.setTextSize(dp(13));
            canvas.drawText(Math.round(equivalentFocalLength * zoom) + " mm", center, dp(44), paint);
        }
        paint.clearShadowLayer();
    }

    private float arcY(float offset, float origin, float radius) {
        return origin - (float) Math.sqrt(radius * radius - offset * offset);
    }

    private float dp(float value) {
        return value * density;
    }
}
