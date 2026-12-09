export interface User {
  email: string;
  fullName: string;
  token: string;
  role?: string;
  coopId?: number;
  coopName?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  fullName: string;
  inviteToken?: string;
}

export interface AuthResponse {
  token: string;
  email: string;
  fullName: string;
  role: string;
  coopId?: number;
  coopName?: string;
}
