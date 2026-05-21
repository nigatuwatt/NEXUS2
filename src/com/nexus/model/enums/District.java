package com.nexus.model.enums;

public enum District {
    BOLE(0, "Bole"),
    PIASSA(1, "Piassa"),
    MERKATO(2, "Merkato"),
    KAZANCHIS(3, "Kazanchis"),
    CMC(4, "CMC"),
    MEXICO(5, "Mexico"),
    SARBET(6, "Sarbet"),
    KOLFE(7, "Kolfe"),
    YEKA(8, "Yeka"),
    ARADA(9, "Arada");

    private final int index;
    private final String displayName;

    District(int index, String displayName) {
        this.index = index;
        this.displayName = displayName;
    }

    public int getIndex() {
        return index;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static District fromIndex(int index) {
        for (District d : values()) {
            if (d.index == index) {
                return d;
            }
        }
        throw new IllegalArgumentException("Invalid district index: " + index);
    }
}
