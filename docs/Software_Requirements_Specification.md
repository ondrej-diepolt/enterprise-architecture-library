## Library Management System

---

## 1. INTRODUCTION

### 1.1 Purpose
The purpose of this document is to specify the requirements for an online Library Management System that enables users to browse, borrow, and manage books, while allowing administrators to maintain the library catalog and monitor borrowing activities.

### 1.2 Document Conventions
This document uses the following conventions:

| Abbreviation | Meaning |
|--------------|---------|
| JPA | Java Persistence API |
| DAO | Data Access Object |
| CRUD | Create, Read, Update, Delete |
| ISBN | International Standard Book Number |

---

## 2. Types of users

The system supports two types of users with different permissions:

### MEMBER (Library Member)
Regular library user with the following permissions:
- Browse book catalog (by title, author, genre)
- Borrow books (max. 5 active loans simultaneously)
- Return borrowed books
- Extend borrowing period
- View personal borrowing history
- Add comments/reviews to books
- Delete own comments

**Constraints:**
- Cannot borrow more than 5 books simultaneously
- Cannot borrow books if having overdue loans
- Max. borrowing period: 30 days
- Max.  one extension: 30 days

### ADMIN (Administrator)
Library administrator with full permissions:
- All MEMBER permissions
- Add/edit/delete books in the catalog
- Add/edit/delete authors
- Manage user accounts
- View all active loans in the system
- View list of overdue loans
- Delete any comments (moderation)

---

## 3. SYSTEM FUNCTIONS

### Book Borrowing
A user can borrow an available book. The system checks:
- Book availability (availableCopies > 0)
- Active loan limit not exceeded (max 5)
- No overdue loans

After successful borrowing, the number of available copies decreases and an Order record is created with borrowing date and due date.

### Book Returning
A user can return a borrowed book. The system:
- Checks that the book has not already been returned
- Records the return date
- Increases the number of available book copies

### Borrowing Extension
A user can extend the borrowing period by max. 30 days if:
- The book has not been returned
- The loan is not overdue (dueDate >= today)

### Catalog Management (ADMIN only)
Administrator can:
- Add new books to the catalog
- Edit book information (title, ISBN, description, number of copies, genre)
- Delete books from the catalog
- Manage authors (M:N relationship with books)

### Comments and Reviews
- Members can add comments to books
- Members can delete their own comments
- Administrators can delete any comments

### User Registration (Checkpoint 2)
New users can register themselves:
- Self-service registration form
- Email validation (optional)
- Default role: MEMBER
- Admin can upgrade users to ADMIN role

---

## 4. SYSTEM LIMITATIONS

The system **WILL NOT** support the following features, although they might be expected:

1. **Payments and Fees** - The system does not include a module for calculating and paying late return fees
2. **Email Notifications** - No automatic reminders before due date or after overdue loans
3. **SMS Notifications** - No text message notifications for reservations or due dates
4. **Physical Book Tracking** - No integration with RFID, barcode scanners, or physical book location tracking
5. **Book Reservations** - Cannot reserve a book that is currently unavailable
6. **Digital Books** - The system manages only physical books, not e-books
---

## 5. OBJECT MODEL

### UML Class Diagram

![Model diagram](model.png)

---

## 6. IMPLEMENTATION

### ✅ IMPLEMENTED Features (Checkpoint 1):

**Persistence Layer:**
- JPA entities with inheritance (@MappedSuperclass - AbstractEntity)
- 5 entities: User, Book, Author, Order, Comment
- 2 enums: Role, Genre
- 1:N relationships (User→Order, User→Comment, Book→Order, Book→Comment)
- M:N relationship (Book↔Author with junction table book_author)
- **Cascade operations** (CascadeType.ALL on Order and Comment collections)
- DAO layer with BaseDao and specialized DAOs (OrderDao, BookDao, UserDao, CommentDao, AuthorDao)

**Business Logic - Service Layer:**
- **OrderService** with complex borrowing rules:
  - Maximum active loans validation (5)
  - Overdue books prevention check
  - Book availability validation
  - Automatic available copies management
  - Borrowing extension with validations (max 30 days)
  
- **BookService** with full CRUD and catalog management:
  - Complete CRUD operations (Create, Read, Update, Delete)
  - Update with role-based authorization (only ADMIN can edit)
  - Advanced search capabilities (by ISBN, title, genre, availability)
  
- **CommentService** with full CRUD:
  - Create comments (createComment)
  - Read operations (findComment, findAllComments, findCommentsByUser, findCommentsByBook)
  - Delete with role-based authorization (ADMIN can delete any, MEMBER only own)
  
- **UserService** with user management:
  - User CRUD operations (save, find, findAll)
  - Delete user with role-based authorization (ADMIN can delete any, users can delete themselves)
  - Integration with comment moderation

- **Transactional processing** (@Transactional on all services)

**Testing:**
- **OrderServiceTest**: 7 test cases
- **BookServiceTest**: 8 test cases  
- **CommentServiceTest**: 17 test cases
- **UserServiceTest**: 10 test cases
- **Total: 42 unit tests** with Mockito

### 🔄 TO BE Implemented (Checkpoint 2):

**Enhanced Persistence Layer):**
1. **Named queries** (@NamedQuery) - for frequently used searches
2. **Ordering** (@OrderBy) - sort collections (e.g., orders by borrowDate DESC, comments by createdAt DESC)
3. **Criteria API** - for dynamic filtering and complex queries

**User Registration** - Self-service user registration
  - Public registration endpoint
  - Email validation (optional)
  - UserService extension with registration logic

**REST API Layer:**
- RESTful controllers for all entities:
  - UserController - user management endpoints
  - BookController - catalog management endpoints
  - AuthorController - author management endpoints
  - OrderController - borrowing operations endpoints
  - CommentController - comment management endpoints
- DTOs (Data Transfer Objects) for request/response
- Global exception handling with proper HTTP status codes
- RESTful design following best practices (proper HTTP methods, status codes, URIs)

**Security Implementation:**
- Spring Security configuration
- Authentication mechanism (JWT tokens or session-based)
- Password encryption with BCrypt
- Role-based access control:
  - Method-level security (@PreAuthorize, @Secured)
  - ADMIN-only endpoints (user management, book/author CRUD)
  - MEMBER endpoints (borrowing, comments, personal data)
  - Public endpoints (book browsing)
---

## 7. Zkušenosti


Práca so Spring Bootom ma prekvapila, nečakal som, koľko vecí vyrieši za mňa a ako veľmi to zjednoduší návrh celého systému. Podobne to bolo s Dockerom. Z práce som mal zafixované, že je to komplikovaná vec, ktorú vždy nastavujú iní, ale keď som to nastaviť sám, zistil som, že je to vlastne celkom jednoduchá vec (Hlavne na tejto menšej škále).
Taktiež som si v praxi vyskúšal nastavovanie DAO a JPA vrstvy, čo mi vďaka Springu išlo omnoho hladšie, než som sa pôvodne obával.
Nenarazili sme na žiadne kritické problémy, ktoré by nás zastavili. Najviac sme asi riešili testy. Nechceli sme sa spoliehať len na mockovanie, preto nastavenie testovacie prostredie tak, aby nám cez testy prechádzala autentifikácia aj DB, nebolo najjednoduchšie, ale pomocou podkladov z cvičení a iných zdrojov sme to spravili.
Okrem technológií mi tento projekt dal aj lepší prehľad o tom, ako si správne aplikáciu rozdelit do packageov, aby to dávalo zmysel aj pri väčšom projekte.

