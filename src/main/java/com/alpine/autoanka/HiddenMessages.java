package com.alpine.autoanka;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class HiddenMessages {

    private static volatile boolean hideNextOutgoing = false;

    public static void markNextOutgoingHidden() {
        hideNextOutgoing = true;
    }

    public static boolean shouldHideOutgoing() {
        if (hideNextOutgoing) {
            hideNextOutgoing = false;
            return true;
        }
        return false;
    }
}
