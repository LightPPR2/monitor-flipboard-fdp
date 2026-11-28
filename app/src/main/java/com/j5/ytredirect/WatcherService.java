package com.j5.ytredirect;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.List;

public class WatcherService extends AccessibilityService {

    private long lastTriggerTime = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getPackageName() == null) return;
        String pkg = event.getPackageName().toString();

        if (pkg.equals("flipboard.boxer.app") || pkg.equals("flipboard.app")) {
            launchYouTube();
            return;
        }

        if (pkg.equals("com.sec.android.app.launcher")) {
            AccessibilityNodeInfo rootNode = getRootInActiveWindow();
            if (rootNode != null) {
                List<AccessibilityNodeInfo> nodes = rootNode.findAccessibilityNodeInfosByText("COMEÇAR A LER");
                if (nodes != null && !nodes.isEmpty()) {
                    launchYouTube();
                }
                rootNode.recycle();
            }
        }
    }

    private void launchYouTube() {
        long now = System.currentTimeMillis();
        if (now - lastTriggerTime < 2000) return;
        lastTriggerTime = now;

        Intent ytIntent = getPackageManager().getLaunchIntentForPackage("com.google.android.youtube");
        if (ytIntent != null) {
            ytIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(ytIntent);
        }
    }

    @Override
    public void onInterrupt() {
    }
}
