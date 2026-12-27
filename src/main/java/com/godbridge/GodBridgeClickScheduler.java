package com.godbridge;

/** Integer token bucket: 20 credits = one click, ticks run at 20 per second. */
final class GodBridgeClickScheduler {
    private int credit = 20;

    void reset() {
        credit = 20;
    }

    /** Call once per tick. A ready click is kept until a valid face is under the crosshair. */
    boolean tick(int cps, int cap) {
        credit = Math.min(cap, credit + cps);
        return credit >= 20;
    }

    void consume() {
        credit -= 20;
    }
}
