# 🏥 Hospital Management System

> **A console-based Hospital Management System built in Java that automates core hospital operations — patient registration, doctor management, appointment scheduling, ward management, billing, and prescriptions — using Object-Oriented Programming principles and file-based data persistence.**

---

## 📋 Table of Contents

1. [Project Overview](#project-overview)
2. [Key Features](#key-features)
3. [System Requirements](#system-requirements)
4. [OOP Concepts Applied](#oop-concepts-applied)
5. [Class Design](#class-design)
6. [File Persistence](#file-persistence)
7. [Project Structure](#project-structure)
8. [How to Run](#how-to-run)
9. [Main Menu](#main-menu)
10. [Module Breakdown](#module-breakdown)
11. [Sample Code](#sample-code)
12. [Future Roadmap](#future-roadmap)
13. [References](#references)

---

## 🏛️ Project Overview

Hospitals manage critical and sensitive data every day — patient records, doctor schedules, appointment slots, ward occupancy, and billing. Manual record-keeping is slow, error-prone, and hard to scale.

The **Hospital Management System** is a Java console application that provides a centralized platform to manage all these operations digitally. It uses **Object-Oriented Programming** principles throughout — with modular classes for each hospital entity — and persists all data locally using **Java Serialization**, eliminating the need for a database.

> **Course:** Object Oriented Programming with Java (23B15CS215) — B.Tech III Semester

---

## ✨ Key Features

| Feature | Description |
|---|---|
| 🧑‍⚕️ Patient Management | Register patients, update records, search by ID or name, delete entries |
| 👨‍⚕️ Doctor Management | Add doctors with specialization and consultation fee, manage schedules |
| 📅 Appointment Scheduling | Book, cancel, and list patient-doctor appointments with date/time |
| 🏥 Ward Management | Admit and discharge patients, track ward capacity and occupancy |
| 💰 Billing System | Create itemized bills, calculate totals, mark payments as paid |
| 💊 Prescription Management | Add and view prescriptions linked to patients |
| 📂 Data Persistence | All data saved to `.db` files using Java `Serializable` — no database needed |
| 📊 Reports & Export | Search records and export them to `.txt` report files |
| 🔑 Unique ID Generation | Auto-generates IDs for patients (`P-xxx`), bills (`B-xxx`), etc. |

---

## 🖥️ System Requirements

### Software Requirements

| Component | Requirement |
|---|---|
| **Language** | Java (JDK 17 or above) |
| **IDE** | IntelliJ IDEA / Eclipse / VS Code |
| **OS** | Windows / Linux / macOS |
| **Storage** | Local file system (no external DB needed) |

### Hardware Requirements

| Component | Minimum |
|---|---|
| Processor | Dual Core or higher |
| RAM | 4 GB |
| Disk Space | 100 MB free |

---

## 🧱 OOP Concepts Applied

| Concept | How It's Used |
|---|---|
| **Encapsulation** | Every entity (`Patient`, `Doctor`, `Bill`, etc.) has private fields with public getters/setters |
| **Abstraction** | The `App` class exposes simple menu options, hiding internal logic from the user |
| **Composition** | `DataStore` internally manages all entity lists (`patients`, `doctors`, `bills`, etc.) |
| **Serialization** | All classes implement `Serializable` — data is saved and loaded via Java I/O streams |
| **Modular Design** | Each class has a single, clear responsibility (SRP — Single Responsibility Principle) |

---

## 🗂️ Class Design

| Class | Description |
|---|---|
| `Patient` | Stores ID, name, DOB, gender, phone, address, emergency contact, ward status, and prescriptions |
| `Doctor` | Stores doctor ID, name, specialization, and consultation fee |
| `Appointment` | Manages appointment ID, patient ID, doctor ID, date/time, and status |
| `Bill` | Holds billing items (map of service → cost), calculates total, tracks payment status |
| `Ward` | Manages ward ID, type, capacity, and list of admitted patient IDs |
| `DataStore` | Central persistence manager — serializes and deserializes all lists to `.db` files |
| `Utils` | Helper methods — input reading, date parsing (`LocalDate`), unique ID generation |
| `App` | Entry point — renders all menus and integrates all modules |

---

## 💾 File Persistence

All data is persisted locally without any database. On every save, `DataStore.saveAll()` serializes all lists to binary files:

```
patients.db       ← All patient records
doctors.db        ← All doctor records
appointments.db   ← All appointment records
bills.db          ← All billing records
wards.db          ← All ward records
```

On startup, `DataStore.loadAll()` deserializes these files back into memory — so data survives between sessions.

---

## 📁 Project Structure

```
hospital-management-system-java/
├── src/
│   └── HospitalManagementApp.java    # Complete source code (all classes)
├── data/
│   ├── patients.db                   # Auto-generated on first run
│   ├── doctors.db
│   ├── appointments.db
│   ├── bills.db
│   └── wards.db
├── reports/                          # Exported .txt reports saved here
├── README.md
```

---

## 🚀 How to Run

### Prerequisites
- Java JDK 17 or above installed

### Compile

```bash
javac src/HospitalManagementApp.java
```

### Run

```bash
java -cp src HospitalManagementApp
```

> 💡 The `data/` directory and `.db` files are created automatically on the first run. No setup needed.

---

## 🗃️ Main Menu

```
===== HOSPITAL MANAGEMENT SYSTEM =====
1. Patient Management
2. Doctor Management
3. Appointment Management
4. Ward Management
5. Billing
6. Prescriptions
7. Reports
0. Exit

Select Option: _
```

---

## 📦 Module Breakdown

### 1. Patient Management
```
1. Add Patient          → Enter details; auto-generates Patient ID (e.g., P-001)
2. View All Patients    → Lists all registered patients
3. Search Patient       → Search by ID or name
4. Update Patient       → Modify existing patient details
5. Delete Patient       → Remove a patient record
```

### 2. Doctor Management
```
1. Add Doctor           → Enter name, specialization, consultation fee
2. View All Doctors     → Lists all doctors with specialization
3. Search Doctor        → Search by ID or name
4. Delete Doctor        → Remove a doctor record
```

### 3. Appointment Management
```
1. Schedule Appointment → Link a patient to a doctor with date/time
2. Cancel Appointment   → Remove a scheduled appointment
3. List Appointments    → View all upcoming appointments
```

### 4. Ward Management
```
1. Admit Patient        → Assign patient to a ward (checks capacity)
2. Discharge Patient    → Remove patient from ward
3. View Ward Status     → See occupancy and available beds
```

### 5. Billing
```
1. Create Bill          → Add itemized services (Consultation, Tests, etc.)
2. View Bill            → Display total payable amount
3. Mark as Paid         → Update payment status
```

### 6. Reports
```
1. Search Records       → Query patients, doctors, or appointments
2. Export to File       → Saves report as .txt in /reports folder
```

---

## 💻 Sample Code

### Adding a New Patient
```java
String name = Utils.input("Name: ");
LocalDate dob = Utils.parseDate(Utils.input("DOB (YYYY-MM-DD): "));
String id = Utils.generateId("P");
Patient p = new Patient(id, name, dob, gender, phone, address, emContact);
ds.patients.add(p);
ds.saveAll();
System.out.println("Patient added with ID: " + id);
```

### Creating a Bill
```java
Bill b = new Bill(Utils.generateId("B"), patientId);
b.items.put("Consultation", 300.0);
b.items.put("Blood Test", 250.0);
ds.bills.add(b);
ds.saveAll();
System.out.println("Total Bill: " + b.total());
```

---

## 🔭 Future Roadmap

- [ ] **GUI** — JavaFX or Swing interface for non-technical hospital staff
- [ ] **Database Integration** — Replace `.db` files with MySQL or SQLite via JDBC
- [ ] **Role-Based Login** — Separate access for Admin, Doctor, and Receptionist
- [ ] **PDF Bill Generation** — Printable billing receipts using iText library
- [ ] **Appointment Reminders** — Email/SMS notifications using JavaMail API
- [ ] **Multi-hospital Support** — Extend the system to manage multiple branches

---

## 📚 References

1. *Java Programming Language Documentation* — Oracle
2. *Effective Java* by Joshua Bloch
3. GeeksforGeeks — *File Handling and Serialization in Java*
4. Stack Overflow — *Java Serialization and OOP design patterns*

---

*Built with ❤️ · Object Oriented Programming with Java · B.Tech CSE Semester III*
