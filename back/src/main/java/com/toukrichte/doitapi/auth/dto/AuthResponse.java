package com.toukrichte.doitapi.dto;

public record AuthResponse(
        String username,
        String email,
        int pomodoroDuration,
        int shortBreakDuration,
        int longBreakDuration
) {
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public int getPomodoroDuration() { return pomodoroDuration; }
    public int getShortBreakDuration() { return shortBreakDuration; }
    public int getLongBreakDuration() { return longBreakDuration; }

    public static AuthResponseBuilder builder() { return new AuthResponseBuilder(); }

    public static class AuthResponseBuilder {
        private String username;
        private String email;
        private int pomodoroDuration = 25;
        private int shortBreakDuration = 5;
        private int longBreakDuration = 15;

        public AuthResponseBuilder username(String username) { this.username = username; return this; }
        public AuthResponseBuilder email(String email) { this.email = email; return this; }
        public AuthResponseBuilder pomodoroDuration(int pomodoroDuration) { this.pomodoroDuration = pomodoroDuration; return this; }
        public AuthResponseBuilder shortBreakDuration(int shortBreakDuration) { this.shortBreakDuration = shortBreakDuration; return this; }
        public AuthResponseBuilder longBreakDuration(int longBreakDuration) { this.longBreakDuration = longBreakDuration; return this; }
        public AuthResponse build() { return new AuthResponse(username, email, pomodoroDuration, shortBreakDuration, longBreakDuration); }
    }
}
