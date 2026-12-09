import type { Chicken } from "../types/Chicken";
import type { EggRecord } from "../types/EggRecord";
import type { ChickenPerformance } from "../types/ChickenPerformance";
import type { BreedPerformance } from "../types/BreedPerformance";
import type { Breed } from "../types/Breed";
import type {
  LoginRequest,
  RegisterRequest,
  AuthResponse,
} from "../types/User";
import { authService } from "./authService";

const API_BASE_URL =
  import.meta.env.VITE_API_URL || "http://localhost:8080/api";

// ADMIN coop switcher — when set, appended as ?coopId=X to all scoped requests
let activeCoopOverride: number | undefined = undefined;

export function setActiveCoopId(coopId: number | undefined): void {
  activeCoopOverride = coopId;
}

function cp(url: string): string {
  if (activeCoopOverride === undefined) return url;
  return `${url}${url.includes('?') ? '&' : '?'}coopId=${activeCoopOverride}`;
}

function getAuthHeaders(): HeadersInit {
  const token = authService.getToken();
  const headers: HeadersInit = { "Content-Type": "application/json" };
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }
  return headers;
}

export const authApi = {
  async login(credentials: LoginRequest): Promise<AuthResponse> {
    const response = await fetch(`${API_BASE_URL}/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(credentials),
    });
    if (!response.ok) {
      throw new Error("Invalid credentials");
    }
    return response.json();
  },

  async register(data: RegisterRequest): Promise<AuthResponse> {
    const response = await fetch(`${API_BASE_URL}/auth/register`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data),
    });
    if (!response.ok) {
      const error = await response.text();
      throw new Error(error || "Registration failed");
    }
    return response.json();
  },
};

export const chickenApi = {
  async getAll(): Promise<Chicken[]> {
    const response = await fetch(cp(`${API_BASE_URL}/chickens`), {
      headers: getAuthHeaders(),
    });
    return response.json();
  },

  async getById(id: number): Promise<Chicken> {
    const response = await fetch(cp(`${API_BASE_URL}/chickens/${id}`), {
      headers: getAuthHeaders(),
    });
    return response.json();
  },

  async create(chicken: Chicken): Promise<Chicken> {
    const response = await fetch(cp(`${API_BASE_URL}/chickens`), {
      method: "POST",
      headers: getAuthHeaders(),
      body: JSON.stringify(chicken),
    });
    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(
        errorText || `Failed to create chicken (${response.status})`,
      );
    }
    return response.json();
  },

  async update(id: number, chicken: Chicken): Promise<Chicken> {
    const response = await fetch(cp(`${API_BASE_URL}/chickens/${id}`), {
      method: "PUT",
      headers: getAuthHeaders(),
      body: JSON.stringify(chicken),
    });
    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(
        errorText || `Failed to update chicken (${response.status})`,
      );
    }
    return response.json();
  },

  async delete(id: number): Promise<void> {
    await fetch(cp(`${API_BASE_URL}/chickens/${id}`), {
      method: "DELETE",
      headers: getAuthHeaders(),
    });
  },

  async getBreedPerformance(): Promise<BreedPerformance[]> {
    const response = await fetch(`${API_BASE_URL}/chickens/breed-performance`, {
      headers: getAuthHeaders(),
    });
    return response.json();
  },
};

export const eggRecordApi = {
  async getAll(): Promise<EggRecord[]> {
    const response = await fetch(cp(`${API_BASE_URL}/egg-records`), {
      headers: getAuthHeaders(),
    });
    return response.json();
  },

  async getByChicken(chickenId: number): Promise<EggRecord[]> {
    const response = await fetch(
      cp(`${API_BASE_URL}/egg-records/chicken/${chickenId}`),
      { headers: getAuthHeaders() },
    );
    return response.json();
  },

  async create(eggRecord: EggRecord): Promise<EggRecord> {
    const response = await fetch(cp(`${API_BASE_URL}/egg-records`), {
      method: "POST",
      headers: getAuthHeaders(),
      body: JSON.stringify(eggRecord),
    });
    return response.json();
  },

  async delete(id: number): Promise<void> {
    await fetch(cp(`${API_BASE_URL}/egg-records/${id}`), {
      method: "DELETE",
      headers: getAuthHeaders(),
    });
  },

  async getPerformance(yearMonth?: string): Promise<ChickenPerformance[]> {
    const url = yearMonth
      ? `${API_BASE_URL}/egg-records/performance?yearMonth=${yearMonth}`
      : `${API_BASE_URL}/egg-records/performance`;
    const response = await fetch(url);
    return response.json();
  },
};

export const breedApi = {
  async getAll(): Promise<Breed[]> {
    const response = await fetch(`${API_BASE_URL}/breeds`);
    if (!response.ok) {
      throw new Error("Failed to fetch breeds");
    }
    return response.json();
  },

  async getById(id: number): Promise<Breed> {
    const response = await fetch(`${API_BASE_URL}/breeds/${id}`);
    if (!response.ok) {
      throw new Error("Failed to fetch breed");
    }
    return response.json();
  },

  async create(breed: Omit<Breed, "id">): Promise<Breed> {
    const response = await fetch(`${API_BASE_URL}/breeds`, {
      method: "POST",
      headers: getAuthHeaders(),
      body: JSON.stringify(breed),
    });
    if (!response.ok) {
      throw new Error("Failed to create breed");
    }
    return response.json();
  },

  async delete(id: number): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/breeds/${id}`, {
      method: "DELETE",
      headers: getAuthHeaders(),
    });
    if (!response.ok) {
      throw new Error("Failed to delete breed");
    }
  },
};

export const coopApi = {
  async createInvite(): Promise<{ token: string; expiresAt: string }> {
    const response = await fetch(`${API_BASE_URL}/coop/invites`, {
      method: "POST",
      headers: getAuthHeaders(),
    });
    if (!response.ok) throw new Error("Failed to create invite");
    return response.json();
  },

  async listCoops(): Promise<{ id: number; name: string }[]> {
    const response = await fetch(`${API_BASE_URL}/admin/coops`, {
      headers: getAuthHeaders(),
    });
    if (!response.ok) return [];
    return response.json();
  },
};
