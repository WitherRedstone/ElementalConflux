package com.chinaex123.elemental_conflux.common.attachment;

public final class DendroDamageTracker {

    public static final int MAX_HITS = 2;

    private final long[] recentHits = new long[MAX_HITS];
    private int hitCount;

    public boolean tryAccept(long gameTime, int windowTicks) {
        int kept = 0;
        for (int i = 0; i < hitCount; i++) {
            long hitTime = recentHits[i];
            if (gameTime - hitTime < windowTicks) {
                recentHits[kept++] = hitTime;
            }
        }
        hitCount = kept;

        if (hitCount >= MAX_HITS) {
            return false;
        }
        recentHits[hitCount++] = gameTime;
        return true;
    }
}
