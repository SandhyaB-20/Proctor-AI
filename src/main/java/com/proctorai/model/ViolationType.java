package com.proctorai.model;

public enum ViolationType {
    TAB_SWITCH(30),
    WINDOW_MINIMIZE(20), // Focus loss
    COPY_PASTE(10),
    WEBCAM_STOP(50),
    FULLSCREEN_EXIT(40);

    private final int penaltyPoints;

    ViolationType(int penaltyPoints) {
        this.penaltyPoints = penaltyPoints;
    }

    public int getPenaltyPoints() {
        return penaltyPoints;
    }
}
