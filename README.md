# Employee Management System

A desktop-based Employee Management System built using **Java**, **JavaFX**, **MySQL**, and **JDBC**.  
This project was developed to provide a secure, scalable solution for managing employee data at Company Z.

## 📌 Project Overview

Company Z required a replacement for their manual employee management process, which relied on direct MySQL scripts and had minimal security.  
This application introduces:

- Role-based authentication
- Secure access to employee records
- Centralized database interaction
- A user-friendly desktop interface

The system supports both **HR Admin users** and **General Employees**, each with different permissions.

## 🚀 Features

### 🔐 Authentication & Authorization
- Secure login system
- **HR Admin**
  - Full CRUD access to employee data
  - Salary updates and report generation
- **Employee**
  - View-only access to personal data and pay history

### 👥 Employee Management
- Search employees by:
  - Employee ID
  - Name
  - Date of Birth
  - SSN
- Update employee details (HR only)
- Increase salary by percentage within a defined salary range

### 📊 Reports
- Employee pay statement history (Employee access)
- Monthly payroll totals by:
  - Job Title
  - Division
- Employees hired within a specified date range
