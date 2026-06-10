# 🏥 Wellness General Hospital System

A Java-based Hospital Management System with a pastel-themed GUI (Java Swing), MySQL database integration, and **7 core Data Structures & Algorithms** implemented from scratch.

> **Course:** Data Structures & Algorithms (DSA) — BS Cybersecurity, STMU  
> **Developer:** Zaynab Abbasi

---

## 📌 Features

### 🗄️ Hospital Management Modules
| Module | Description |
|---|---|
| 👤 Patient Management | Add, view, and manage patient records |
| 👨‍⚕️ Doctor Management | Doctor profiles and specializations |
| 📅 Appointment Scheduling | Book and manage appointments |
| 🧾 Billing System | Patient billing and invoices |
| 👥 Staff Management | Hospital staff records |
| 📦 Inventory Management | Medical supplies tracking |
| 🛏️ Room Allocation | Patient room assignments |

### 🧠 DSA Implementations (7 Structures)
| # | Data Structure | Used For |
|---|---|---|
| 1 | **Stack** | Undo/action history tracking |
| 2 | **Linked List** | Patient waiting queue |
| 3 | **Circular Queue** | Appointment scheduling |
| 4 | **Binary Search Tree (BST)** | Patient search and sorted display |
| 5 | **Bubble Sort & Merge Sort** | Sorting patient/doctor lists |
| 6 | **Binary Search** | Fast patient lookup |
| 7 | **Graph (Adjacency List)** | Doctor–Patient relationship mapping |

---

## 🖥️ Tech Stack

- **Language:** Java (JDK 8+)
- **GUI:** Java Swing
- **Database:** MySQL
- **Connector:** MySQL Connector/J 9.4.0

---

## ⚙️ Setup & Installation

### Prerequisites
- Java JDK 8 or higher
- MySQL Server running locally
- Any Java IDE (IntelliJ IDEA, NetBeans, Eclipse)

### Step 1 — Set Up the Database
1. Open MySQL Workbench or any MySQL client
2. Run the script in `hospital_sql.txt`:
```sql
CREATE DATABASE hospital;
USE hospital;
-- (rest of the script sets up all tables and sample data)
```

### Step 2 — Configure the Connection
Open `connection.php` (or update the DB credentials in `WellnessGeneralHospitalSystem.java`):
```java
String url  = "jdbc:mysql://localhost:3306/hospital";
String user = "root";
String pass = "your_password";
```

### Step 3 — Add MySQL Connector
Add `mysql-connector-j-9.4.0.jar` to your project's build path/classpath.

### Step 4 — Run the Project
Compile and run `WellnessGeneralHospitalSystem.java` — the login window will appear.

---

## 📂 Project Structure

```
WellnessGeneralHospitalSystem/
│
├── WellnessGeneralHospitalSystem.java   # Main source file (all modules + DSA)
├── hospital_sql.txt                     # SQL script to create DB and tables
├── connection.php                       # Database connection reference
└── README.md
```

---

## 🎨 UI Theme

The system features a custom **pastel color theme** with:
- Soft purple sidebar
- Blue header
- Color-coded module buttons (purple, pink, blue, mint, peach)

---

## 📊 Database Schema

The system uses **7 MySQL tables:**
`patients` · `doctors` · `appointments` · `staff` · `rooms` · `inventory` · `bills`

---

## 📃 License

This project was developed for academic purposes at STMU.  
Feel free to fork or reference for learning.