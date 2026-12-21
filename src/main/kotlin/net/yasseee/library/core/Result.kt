package net.yasseee.library.core

class Result(val state: State, val message: String): Identifiable<String> {
    override fun id() = message

    enum class State(val state: String) {
        FAILED("Failed"),
        IGNORED("Ignored"),
        REJECTED("Rejected"),
        SUCCESS("Success");

        override fun toString() = state
    }
}