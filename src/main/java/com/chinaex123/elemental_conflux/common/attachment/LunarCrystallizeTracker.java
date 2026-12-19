package com.chinaex123.elemental_conflux.common.attachment;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class LunarCrystallizeTracker {
    private int progress;
    private final List<UUID> contributors = new ArrayList<>();

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = Math.max(0, progress);
    }

    public void incrementProgress() {
        if (progress < 7) {
            progress++;
        }
    }

    public void addContributor(UUID sourceUuid) {
        if (sourceUuid != null && !contributors.contains(sourceUuid)) {
            contributors.add(sourceUuid);
        }
    }

    public List<UUID> getContributors() {
        return new ArrayList<>(contributors);
    }

    public void clearContributors() {
        contributors.clear();
    }

    public void reset() {
        progress = 0;
        contributors.clear();
    }
}
