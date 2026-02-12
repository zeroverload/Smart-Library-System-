import { Book, User, BorrowRecord, Reservation, Review, SystemSettings, Role } from './types';
import { INITIAL_SETTINGS } from './constants';

// CONFIGURATION
// Assumes Spring Boot runs on port 8080 locally.
// Make sure to add @CrossOrigin(origins = "http://localhost:3000") to your Spring Boot Controllers.
const API_BASE_URL = 'http://localhost:8081/api';

const headers = {
  'Content-Type': 'application/json',
  'Accept': 'application/json'
};

// Helper to handle response
async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const errorText = await response.text();
    // Log for debugging during development
    console.error(`API Error ${response.status}: ${errorText}`);
    throw new Error(errorText || `HTTP Error: ${response.status}`);
  }
  // Handle empty responses (e.g. from void methods)
  const text = await response.text();
  try {
      return text ? JSON.parse(text) : {} as T;
  } catch(e) {
      console.warn("Failed to parse JSON response", e);
      return {} as T;
  }
}

export const api = {
  // --- Auth ---
  
  async login(username: string, role: Role): Promise<User | null> {
    try {
      const response = await fetch(`${API_BASE_URL}/auth/login`, {
        method: 'POST',
        headers,
        body: JSON.stringify({ username, role })
      });
      return await handleResponse<User>(response);
    } catch (e) {
      console.error("Login failed or backend unreachable", e);
      return null;
    }
  },

  async updateUserProfile(user: User): Promise<User> {
    const response = await fetch(`${API_BASE_URL}/users/${user.id}`, {
      method: 'PUT',
      headers,
      body: JSON.stringify(user)
    });
    return await handleResponse<User>(response);
  },

  // --- Books ---

  async getBooks(): Promise<Book[]> {
    const response = await fetch(`${API_BASE_URL}/books`, { headers });
    return await handleResponse<Book[]>(response);
  },

  async addBook(book: Book): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/books`, {
      method: 'POST',
      headers,
      body: JSON.stringify(book)
    });
    return await handleResponse<void>(response);
  },

  async deleteBook(bookId: number): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/books/${bookId}`, {
      method: 'DELETE',
      headers
    });
    return await handleResponse<void>(response);
  },

  // --- Users (Admin) ---

  async getUsers(): Promise<User[]> {
    const response = await fetch(`${API_BASE_URL}/users`, { headers });
    return await handleResponse<User[]>(response);
  },

  async addUser(user: Partial<User>): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/users`, {
      method: 'POST',
      headers,
      body: JSON.stringify(user)
    });
    return await handleResponse<void>(response);
  },

  async adminUpdateUser(user: User): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/users/${user.id}`, {
      method: 'PUT',
      headers,
      body: JSON.stringify(user)
    });
    return await handleResponse<void>(response);
  },

  async updateUserStatus(userId: number, status: string): Promise<void> {
    // We reuse the update endpoint or create a specific patch one. 
    // For simplicity, we assume the backend handles partial updates or we fetch-modify-save logic is handled in UI.
    // However, to be atomic, let's use a specific endpoint or just rely on adminUpdateUser which sends the whole object.
    // Here we will use a specific call for clarity if backend supports it, otherwise fallback to adminUpdateUser in logic.
    // Let's implement a specific patch for status to be safe.
    const response = await fetch(`${API_BASE_URL}/users/${userId}/status?status=${status}`, {
      method: 'PUT',
      headers
    });
    return await handleResponse<void>(response);
  },

  // --- Records & Borrowing ---

  async getRecords(): Promise<BorrowRecord[]> {
    const response = await fetch(`${API_BASE_URL}/records`, { headers });
    return await handleResponse<BorrowRecord[]>(response);
  },

  async borrowBook(userId: number, bookId: number): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/records/borrow`, {
      method: 'POST',
      headers,
      body: JSON.stringify({ userId, bookId })
    });
    return await handleResponse<void>(response);
  },

  async returnBook(recordId: number): Promise<void> {
    // Backend expects an object with id
    const response = await fetch(`${API_BASE_URL}/records/return`, {
      method: 'POST',
      headers,
      body: JSON.stringify({ id: recordId }) 
    });
    return await handleResponse<void>(response);
  },

  async renewBook(recordId: number): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/records/renew`, {
      method: 'POST',
      headers,
      body: JSON.stringify({ id: recordId })
    });
    return await handleResponse<void>(response);
  },

  // --- Reservations ---

  async getReservations(): Promise<Reservation[]> {
    const response = await fetch(`${API_BASE_URL}/reservations`, { headers });
    return await handleResponse<Reservation[]>(response);
  },

  async reserveBook(userId: number, bookId: number): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/reservations`, {
      method: 'POST',
      headers,
      body: JSON.stringify({ userId, bookId })
    });
    return await handleResponse<void>(response);
  },

  async cancelReservation(id: number): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/reservations/${id}`, {
      method: 'DELETE',
      headers
    });
    return await handleResponse<void>(response);
  },

  // --- Reviews ---

  async getReviews(bookId?: number): Promise<Review[]> {
    const url = bookId 
      ? `${API_BASE_URL}/reviews?bookId=${bookId}` 
      : `${API_BASE_URL}/reviews`;
    
    const response = await fetch(url, { headers });
    return await handleResponse<Review[]>(response);
  },

  async addReview(review: Review): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/reviews`, {
      method: 'POST',
      headers,
      body: JSON.stringify(review)
    });
    return await handleResponse<void>(response);
  },

  // --- Settings ---

  async getSettings(): Promise<SystemSettings> {
    try {
      const response = await fetch(`${API_BASE_URL}/settings`, { headers });
      return await handleResponse<SystemSettings>(response);
    } catch (e) {
      console.warn("Could not fetch settings (Backend might be offline)", e);
      throw e; 
    }
  },

  async updateSettings(settings: SystemSettings): Promise<void> {
    const response = await fetch(`${API_BASE_URL}/settings`, {
      method: 'PUT',
      headers,
      body: JSON.stringify(settings)
    });
    return await handleResponse<void>(response);
  }
};