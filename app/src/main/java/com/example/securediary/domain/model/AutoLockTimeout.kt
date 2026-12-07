package com.example.securediary.domain.model

enum class AutoLockTimeout(val displayName: String, val timeoutMillis: Long) {
    IMMEDIATELY("Immediately", 0L),
    ONE_MIN("1 minute", 60_000L),
    FIVE_MIN("5 minutes", 300_000L),
    FIFTEEN_MIN("15 minutes", 900_000L),
    NEVER("Never", -1L);

    companion object {
        fun fromName(name: String): AutoLockTimeout {
            return entries.find { it.name == name } ?: FIVE_MIN
        }
    }
}
