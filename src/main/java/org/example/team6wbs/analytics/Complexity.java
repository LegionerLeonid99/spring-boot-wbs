package org.example.team6wbs.analytics;

public enum Complexity {

    COMPLEX('C', "Complex"),
    NON_COMPLEX('N', "Non-complex");

    private final char prefix;
    private final String formatted;

    Complexity(char prefix, String formatted) {
        this.prefix = prefix;
        this.formatted = formatted;
    }

    public char getPrefix() {
        return prefix;
    }

    public String getFormatted() {
        return formatted;
    }
}
