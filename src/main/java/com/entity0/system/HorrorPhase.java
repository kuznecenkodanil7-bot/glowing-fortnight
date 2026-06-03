package com.entity0.system;

public enum HorrorPhase {
    PHASE_1,
    PHASE_2,
    PHASE_3,
    PHASE_4;

    public static HorrorPhase fromTicks(long ticks) {
        long minutes = ticks / (20L * 60L);
        if (minutes < 10) return PHASE_1;
        if (minutes < 20) return PHASE_2;
        if (minutes < 40) return PHASE_3;
        return PHASE_4;
    }
}
