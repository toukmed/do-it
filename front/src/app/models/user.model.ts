export interface User {
  username: string;
  email: string;
  pomodoroDuration: number;
  shortBreakDuration: number;
  longBreakDuration: number;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
}

export interface UserSettings {
  pomodoroDuration: number;
  shortBreakDuration: number;
  longBreakDuration: number;
}

