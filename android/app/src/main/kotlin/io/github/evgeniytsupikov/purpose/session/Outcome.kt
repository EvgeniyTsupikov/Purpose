package io.github.evgeniytsupikov.purpose.session

/** How a session ended (spec, section 6). `null` in the database means it is still running. */
enum class Outcome(val code: String) {
    DONE("done"),
    DISTRACTED("distracted"),
    KICKED("kicked"),
    LEFT("left"),
    ;

    companion object {
        fun fromCode(code: String): Outcome? = entries.firstOrNull { it.code == code }
    }
}
