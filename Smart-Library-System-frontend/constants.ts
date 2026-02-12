import { Book, BorrowRecord, User, Reservation, Review, SystemSettings } from './types';

// Mock data has been removed to enforce usage of the Spring Boot Backend Database.
// These constants now only serve as empty/default templates if needed.

export const INITIAL_SETTINGS: SystemSettings = {
  dailyFine: 0.5,
  maxBorrowLimit: 10,
  libraryAnnouncement: "系统连接中...",
  maintenanceMode: false
};
