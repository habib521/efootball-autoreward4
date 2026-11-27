package com.example.efootballautoreward;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.Locale;
import java.util.regex.Pattern;

public class RewardAccessibilityService extends AccessibilityService {
    private static final long COOLDOWN_MS = 1800L;
    private static final long PRESS_MS = 120L;
    private long lastTapAt = 0L;

    private static final Pattern REWARD_PATTERN =
            Pattern.compile("(?<!\\d)(?:1\\s*[,٫]?\\s*000|3\\s*[,٫]?\\s*000|5\\s*[,٫]?\\s*000)(?!\\d)");

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || SystemClock.elapsedRealtime() - lastTapAt < COOLDOWN_MS) return;

        // Only react while a Konami eFootball/PES package is foregrounded.
        CharSequence packageName = event.getPackageName();
        if (packageName == null) return;
        String pkg = packageName.toString().toLowerCase(Locale.ROOT);
        if (!pkg.contains("konami") || !(pkg.contains("pes") || pkg.contains("efootball"))) return;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        if (!containsReward(root, 0)) return;
        AccessibilityNodeInfo okNode = findOkButton(root, 0);
        if (okNode == null) return;

        Rect bounds = new Rect();
        okNode.getBoundsInScreen(bounds);
        if (bounds.isEmpty()) {
            okNode.recycle();
            return;
        }

        boolean clicked = okNode.isClickable() && okNode.performAction(
                AccessibilityNodeInfo.ACTION_CLICK);
        okNode.recycle();

        if (!clicked) {
            float x = bounds.centerX();
            float y = bounds.centerY();
            Path path = new Path();
            path.moveTo(x, y);
            GestureDescription gesture = new GestureDescription.Builder()
                    .addStroke(new GestureDescription.StrokeDescription(path, 0, PRESS_MS))
                    .build();
            clicked = dispatchGesture(gesture, null, null);
        }
        if (clicked) lastTapAt = SystemClock.elapsedRealtime();
    }

    private boolean containsReward(AccessibilityNodeInfo node, int depth) {
        if (node == null || depth > 35) return false;
        if (matchesReward(node.getText()) || matchesReward(node.getContentDescription())) return true;
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            boolean found = containsReward(child, depth + 1);
            if (child != null) child.recycle();
            if (found) return true;
        }
        return false;
    }

    private AccessibilityNodeInfo findOkButton(AccessibilityNodeInfo node, int depth) {
        if (node == null || depth > 35) return null;
        String text = safe(node.getText()) + " " + safe(node.getContentDescription());
        String normalized = normalize(text);
        boolean isOk = normalized.equals("ok") || normalized.equals("okay")
                || normalized.contains("موافق") || normalized.contains("حسنا")
                || normalized.contains("حسناً");
        if (isOk && (node.isClickable() || node.getClassName() != null
                && node.getClassName().toString().toLowerCase(Locale.ROOT).contains("button"))) {
            return AccessibilityNodeInfo.obtain(node);
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            AccessibilityNodeInfo result = findOkButton(child, depth + 1);
            if (child != null) child.recycle();
            if (result != null) return result;
        }
        return null;
    }

    private boolean matchesReward(CharSequence value) {
        if (value == null) return false;
        String normalized = value.toString()
                .replace('٬', ',')
                .replace('،', ',')
                .replace('０','0').replace('１','1').replace('３','3').replace('５','5');
        return REWARD_PATTERN.matcher(normalized).find();
    }

    private String safe(CharSequence value) {
        return value == null ? "" : value.toString();
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT)
                .replace(" ", "").replace("ـ", "");
    }

    @Override
    public void onInterrupt() { }
}
