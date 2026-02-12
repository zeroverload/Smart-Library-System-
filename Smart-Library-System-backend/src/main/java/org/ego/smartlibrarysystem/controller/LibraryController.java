package org.ego.smartlibrarysystem.controller;

// src/main/java/com/lumilib/controller/LibraryController.java

import org.ego.smartlibrarysystem.model.*;
import org.ego.smartlibrarysystem.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // 允许前端跨域
public class LibraryController {

    @Autowired private BookRepository bookRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private BorrowRecordRepository recordRepo;
    @Autowired private ReservationRepository reservationRepo;
    @Autowired private ReviewRepository reviewRepo;
    @Autowired private SettingsRepository settingsRepo;

    // --- Auth ---
    @PostMapping("/auth/login")
    public User login(@RequestBody User loginRequest) {
        return userRepo.findByUsername(loginRequest.getUsername()).orElse(null);
    }

    // --- Books ---
    @GetMapping("/books")
    public List<Book> getBooks() { return bookRepo.findAll(); }

    @PostMapping("/books")
    public Book addBook(@RequestBody Book book) {
        if(book.getStatus() == null) book.setStatus("available");
        return bookRepo.save(book);
    }

    // 新增：删除图书 (下架)
    @DeleteMapping("/books/{id}")
    public void deleteBook(@PathVariable Long id) {
        // 软删除：标记为 lost 或 maintenance，或者硬删除
        // 这里采用硬删除，或根据业务需求改为 status update
        if (recordRepo.existsByBookIdAndStatus(id, "borrowed")) {
            throw new RuntimeException("该书已被借出，无法下架");
        }
        bookRepo.deleteById(id);

        // 如果想保留数据只是不显示，可以使用:
        // Book book = bookRepo.findById(id).orElseThrow();
        // book.setStatus("lost"); // 或者 "maintenance"
        // bookRepo.save(book);
    }

    // --- Users ---
    @GetMapping("/users")
    public List<User> getUsers() { return userRepo.findAll(); }

    @PostMapping("/users")
    public User addUser(@RequestBody User user) {
        if(user.getJoinedDate() == null) user.setJoinedDate(LocalDate.now());
        if(user.getStatus() == null) user.setStatus("active");
        return userRepo.save(user);
    }

    @PutMapping("/users/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        User user = userRepo.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        user.setName(userDetails.getName());
        user.setContact(userDetails.getContact());
        user.setAvatar(userDetails.getAvatar());
        user.setRole(userDetails.getRole());
        user.setStatus(userDetails.getStatus());
        if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
            user.setPassword(userDetails.getPassword());
        }
        return userRepo.save(user);
    }

    // 新增：更新用户状态 (冻结/解冻)
    @PutMapping("/users/{id}/status")
    public void updateUserStatus(@PathVariable Long id, @RequestParam String status) {
        User user = userRepo.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        user.setStatus(status);
        userRepo.save(user);
    }

    // --- Records (Borrow/Return) ---
    @GetMapping("/records")
    public List<BorrowRecord> getRecords() { return recordRepo.findAll(); }

    @PostMapping("/records/borrow")
    public void borrowBook(@RequestBody BorrowRecord req) {
        Book book = bookRepo.findById(req.getBookId()).orElseThrow();
        User user = userRepo.findById(req.getUserId()).orElseThrow();

        if ("frozen".equals(user.getStatus())) throw new RuntimeException("用户已被冻结");
        if (!"available".equals(book.getStatus())) throw new RuntimeException("书籍不可借阅");

        BorrowRecord record = new BorrowRecord();
        record.setUserId(req.getUserId());
        record.setBookId(req.getBookId());
        record.setBorrowDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(30)); // 默认借30天
        record.setStatus("borrowed");
        record.setFine(0.0);
        recordRepo.save(record);

        book.setStatus("borrowed");
        bookRepo.save(book);
    }

    @PostMapping("/records/return")
    public void returnBook(@RequestBody Map<String, Long> payload) {
        Long recordId = payload.get("id");
        BorrowRecord record = recordRepo.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        record.setReturnDate(LocalDate.now());
        record.setStatus("returned");

        if (LocalDate.now().isAfter(record.getDueDate())) {
            record.setFine(5.0);
        }
        recordRepo.save(record);

        Book book = bookRepo.findById(record.getBookId()).orElseThrow();
        book.setStatus("available");
        bookRepo.save(book);
    }

    // 新增：续借图书
    @PostMapping("/records/renew")
    public void renewBook(@RequestBody Map<String, Long> payload) {
        Long recordId = payload.get("id");
        BorrowRecord record = recordRepo.findById(recordId)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        if(!"borrowed".equals(record.getStatus())) {
            throw new RuntimeException("只有借阅中的书籍可以续借");
        }

        // 延长30天
        record.setDueDate(record.getDueDate().plusDays(30));
        recordRepo.save(record);
    }

    // --- Reviews ---
    @GetMapping("/reviews")
    public List<Review> getReviews(@RequestParam(required = false) Long bookId) {
        List<Review> reviews = (bookId != null) ? reviewRepo.findByBookId(bookId) : reviewRepo.findAll();
        reviews.forEach(r -> {
            userRepo.findById(r.getUserId()).ifPresent(u -> r.setUserName(u.getName()));
        });
        return reviews;
    }

    @PostMapping("/reviews")
    public Review addReview(@RequestBody Review review) {
        // 关键修改：强制清空 ID，防止前端传入 ID 导致 Hibernate 尝试合并更新不存在的记录
        review.setId(null);

        if(review.getDate() == null) review.setDate(LocalDate.now());
        return reviewRepo.save(review);
    }

    // --- Reservations ---
    @GetMapping("/reservations")
    public List<Reservation> getReservations() { return reservationRepo.findAll(); }

    @PostMapping("/reservations")
    public void reserveBook(@RequestBody Reservation req) {
        Reservation res = new Reservation();
        res.setUserId(req.getUserId());
        res.setBookId(req.getBookId());
        res.setReservationTime(LocalDateTime.now());
        res.setStatus("pending");
        reservationRepo.save(res);
    }

    @DeleteMapping("/reservations/{id}")
    public void cancelReservation(@PathVariable Long id) {
        reservationRepo.deleteById(id);
    }

    // --- Settings ---
    @GetMapping("/settings")
    public SystemSettings getSettings() {
        return settingsRepo.findById(1L).orElseGet(() -> {
            SystemSettings s = new SystemSettings();
            s.setId(1L);
            s.setDailyFine(0.5);
            s.setMaxBorrowLimit(10);
            s.setLibraryAnnouncement("欢迎来到图书馆");
            s.setMaintenanceMode(false);
            return settingsRepo.save(s);
        });
    }

    @PutMapping("/settings")
    public void updateSettings(@RequestBody SystemSettings settings) {
        settings.setId(1L);
        settingsRepo.save(settings);
    }
}