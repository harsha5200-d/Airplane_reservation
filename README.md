# ✈️ Airplane Reservation System

[![Java](https://img.shields.io/badge/Java-8%2B-orange?logo=openjdk)](https://openjdk.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.x-blue?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![JUnit](https://img.shields.io/badge/Tests-JUnit%204-green)](https://junit.org/)
[![License](https://img.shields.io/badge/License-MIT-lightgrey)](LICENSE)

A **Core Java** console-based airline booking system with **JDBC + MySQL**, **HikariCP connection pooling**, user authentication, admin panel, and a full **JUnit test suite**.

Built as an academic portfolio project demonstrating OOP, layered architecture, database transactions, and real-world backend patterns.

---

## 🚀 Features

| Module | Capabilities |
|--------|--------------|
| **Flights** | View, search (source / destination / date), seat map by class |
| **Booking** | Multi-class seats (Economy, Premium Economy, Business), fare calculation |
| **Users** | Register, login, logout with SHA-256 salted passwords |
| **Admin** | Add flights, view all bookings, revenue statistics (PIN protected) |
| **Database** | MySQL persistence, transactional book/cancel, HikariCP pool |
| **Tests** | 19 JUnit tests — no database required for `test.bat` |

---

## 🛠️ Tech Stack

- **Java 8+** — Core Java (OOP, Collections, JDBC, Serialization)
- **MySQL 8.x** — Relational database
- **JDBC** — `PreparedStatement`, transactions
- **HikariCP** — Connection pooling
- **JUnit 4** — Unit testing
- **Maven** — Optional build support

---

## 📁 Project Structure

```
Airplane_Reservation/
├── src/main/java/com/airlinereservation/
│   ├── Main.java              # Entry point
│   ├── config/                # Sample data loader
│   ├── db/                    # HikariCP + schema initialization
│   ├── model/                 # Flight, Seat, User, Reservation...
│   ├── repository/            # JDBC data access (interfaces + impl)
│   ├── service/               # Business logic
│   ├── ui/                    # Console application
│   ├── util/                  # Validation, passwords, seat layout
│   └── exception/             # Custom exceptions
├── src/test/java/             # JUnit tests + in-memory test doubles
├── sql/schema.sql             # MySQL DDL
├── setup.bat / run.bat / test.bat
├── db.properties.example      # Copy to db.properties (not committed)
└── pom.xml
```

---

## ⚡ Quick Start

### Prerequisites

- JDK 8 or higher
- MySQL Server 8.x

### 1. Clone the repository

```bash
git clone https://github.com/harsha5200-d/Airplane_reservation.git
cd Airplane_reservation
```

### 2. Create the database

```sql
CREATE DATABASE airline_reservation;
```

### 3. Configure & setup (Windows)

```bat
setup.bat
```

Edit `db.properties` with your MySQL credentials:

```properties
jdbc.username=root
jdbc.password=YOUR_PASSWORD
admin.pin=admin123
```

### 4. Run the application

```bat
run.bat
```

### 5. Run unit tests

```bat
test.bat
```

Expected output: `OK (19 tests)`

---

## 🎮 Usage Guide

### Main Menu

| Option | Action |
|--------|--------|
| 1 | View all flights |
| 2 | Search flights |
| 3 | Flight details & seat map |
| 4 | Book a ticket |
| 5 | View booking by ID |
| 6 | My bookings |
| 7 | Cancel booking |
| 8 | Admin panel |
| 9 | Register |
| 10 | Login |
| 11 | Logout |
| 0 | Exit |

### Admin Panel (Option 8)

- Default PIN: `admin123` (change in `db.properties`)
- Add new flights with 80-seat standard layout
- View all bookings & revenue statistics

### Sample Booking Flow

1. **Register** (option 9) → create account  
2. **Login** (option 10)  
3. **Book a Ticket** (option 4) → choose flight `AR101`, seat `10A`  
4. **View My Bookings** (option 6)  

---

## 🗄️ Database Schema

| Table | Description |
|-------|-------------|
| `flights` | Flight schedule, route, base fare |
| `seats` | Seat number, class, booked status |
| `reservations` | Bookings with passenger details |
| `users` | Registered accounts (hashed passwords) |

Tables are auto-created on first run. Manual setup: run `sql/schema.sql`.

---

## 🧪 Testing

```bat
test.bat
```

| Test Class | Coverage |
|------------|----------|
| `ValidationUtilTest` | Email, phone, input validation |
| `PasswordUtilTest` | Hashing, salt, verification |
| `AuthServiceTest` | Register, login, duplicate email |
| `FlightServiceTest` | Flight validation rules |
| `SeatLayoutFactoryTest` | 80-seat layout integrity |

---

## 🏗️ Architecture

```
┌─────────────┐     ┌─────────────┐     ┌──────────────────┐     ┌────────┐
│  ConsoleApp │ ──► │   Service   │ ──► │   Repository     │ ──► │ MySQL  │
│    (UI)     │     │   Layer     │     │   (JDBC)         │     │        │
└─────────────┘     └─────────────┘     └──────────────────┘     └────────┘
                           │
                    HikariCP Pool
```

**Design patterns:** Layered architecture, Repository pattern, dependency interfaces for testability.

---

## 📚 Core Java Concepts

- Object-Oriented Programming (encapsulation, enums)
- JDBC with `PreparedStatement` (SQL injection safe)
- Connection pooling (HikariCP)
- Transaction management (`setAutoCommit`, commit/rollback)
- Password hashing (SHA-256 + salt)
- Custom exceptions & input validation
- Unit testing with in-memory repositories

---

## 👤 Author

**Harsha** — Sreyas Institute of Engineering and Technology  
Java internship portfolio project

---

## 📄 License

This project is open source under the [MIT License](LICENSE).

---

⭐ If you found this project helpful, consider starring the repository!
