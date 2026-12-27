package com.godbridge;

final class GodBridgeJumpController {
    int count;
    private boolean pending;

    void reset() {
        count = 0;
        pending = false;
    }

    void onPlaced(int interval) {
        if (++count >= interval) {
            count = 0;
            pending = true;
        }
    }

    boolean shouldJump(boolean onGround) {
        if (!pending || !onGround) return false;
        pending = false;
        return true;
    }
}
