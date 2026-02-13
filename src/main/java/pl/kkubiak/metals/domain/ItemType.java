package pl.kkubiak.metals.domain;

public enum ItemType {
    GOLD, SILVER, PLATINUM;

    public static ItemType fromString(String text) {
        return valueOf(text.toUpperCase());
    }

    public String toString() {
        return name().toLowerCase();
    }
}
