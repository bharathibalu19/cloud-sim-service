package com.bharathi.cloudsim;

/** Minimal JSON helpers (no external libraries needed). */
final class Json {
    private Json() {}

    static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    static String error(String message) {
        return "{\"error\":\"" + escape(message) + "\"}";
    }
}
