package net.yasseee.library.core;

import org.jspecify.annotations.NonNull;

public record Result(State state, String message) implements Identifiable<String> {

    public enum State {
        FAILED("Failed"),
        IGNORED("Ignored"),
        REJECTED("Rejected"),
        SUCCESS("Success");

        private final String state;

        State(String state) {
            this.state = state;
        }

        @Override
        public String toString() {
            return state;
        }
    }

    @Override
    public String id() {
        return message;
    }

    @Override
    public @NonNull String toString() {
        return "Message: " + message + " | State: " + state.toString();
    }

    public Result of(State state, Result message) {
        return new Result(state, message.message);
    }

    public static class Builder implements net.yasseee.library.core.Builder<Result> {

        private State state;
        private String message;

        public Builder state(State state) {
            if (state != null) {
                this.state = state;
            } else {
                throw new IllegalArgumentException("State cannot be null");
            }
            return this;
        }

        public Builder message(String message) {
            if (message != null) {
                this.message = message;
            } else {
                throw new IllegalArgumentException("Message cannot be null");
            }
            return this;
        }

        @Override
        public Result build() {
            if (state != null && message != null) {
                return new Result(state, message);
            }
            throw new IllegalStateException("State and/or Message cannot be null");
        }
    }

}
