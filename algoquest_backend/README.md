# AlgoQuest Web App & REST API Backend 🌐  
### PHP & MySQL RESTful Web Backend for AI-Powered DSA Learning & Visualization App

[![PHP](https://img.shields.io/badge/PHP-8.0+-blue.svg?logo=php)](https://www.php.net/)
[![MySQL](https://img.shields.io/badge/Database-MySQL%20%2F%20MariaDB-orange.svg?logo=mysql)](https://www.mysql.com/)
[![Apache](https://img.shields.io/badge/Server-Apache--XAMPP-red.svg?logo=apache)](https://www.apachefriends.org/)
[![REST API](https://img.shields.io/badge/API-RESTful%20JSON-green.svg)](https://json.org/)
[![License](https://img.shields.io/badge/License-MIT-gold.svg)](LICENSE)

---

## 🌟 Overview

**AlgoQuest Web App & Backend** is the official web application and RESTful API backend powering **AlgoQuest**. Built with PHP 8+ and MySQL, this lightweight, high-performance web service manages user authentication, daily streak calculations, gamified XP tracking, topic roadmaps, quiz grading, and AI chat assistant capabilities.

---

## ✨ Key Backend Features

### 🔐 1. Authentication & Security
* **User Registration & Login**: Secure account creation with BCrypt password hashing.
* **Hashed Bearer Tokens**: Session tokens generated with cryptographic random bytes (`bin2hex(random_bytes(32))`) and stored as SHA-256 hashes in MySQL.
* **Cors & Security Headers**: Full Cross-Origin Resource Sharing (CORS) headers and input sanitization.

### 📊 2. Gamified Dashboard & Streak Engine
* **Streak Maintenance**: Automatic calculation of consecutive active days with streak reset on gap days.
* **Daily Quests**: Dynamic daily quest assignment with XP rewards (+150 XP) and step tracking.
* **User Leveling**: XP aggregation and global percentile ranking calculation.

### 🛣️ 3. Learning Path & Chapter Roadmap
* **Chapter Roadmap Engine**: 7-chapter roadmap progression (*Arrays*, *Two Pointers*, *Searching*, *Sorting*, *Linked Lists*, *Trees*, *Graphs*).
* **Lesson Progress**: Endpoint to complete lessons, update chapter progress percentage, and award bonus XP.

### 🎯 4. Quiz Grading & Mastery
* **Automated Quiz Grading**: Server-side grading of user answers, percentage calculation, and pass/fail determination (70% pass threshold).
* **Detailed Attempt Review**: Detailed review output including question text, correct answers, and explanations.

### 🤖 5. Quest AI Tutor Assistant
* **Algorithmic Assistant**: Keyword-aware response generator providing explanations, time/space complexity analysis, and code snippets.
* **Chat History**: Full conversation history persistence per user.

### 👤 6. Profile & Achievement Tracking
* **Skill Masteries**: Category-wise skill progress (*Arrays & Two Pointers 92%*, *Searching 85%*, *Sorting 60%*, *Trees 25%*).
* **Unlockable Badges**: Achievement system (*"Streak Master"*, *"Binary Searcher"*, *"AI Explorer"*, *"Array Legend"*).

---

## 📂 Backend Architecture & Directory Structure

```text
algoquest_backend/
├── api/
│   ├── .htaccess             # URL rewrite rules for clean REST routes
│   └── index.php             # Front controller & REST API router
├── config/
│   └── database.php          # PDO MySQL database connection
├── controllers/
│   ├── AuthController.php    # Auth & user personalization
│   ├── DashboardController.php # Dashboard stats & daily quests
│   ├── LearningController.php  # Chapters, lessons, and algorithms
│   ├── QuizController.php     # Quiz details and submission grading
│   ├── ProfileController.php  # User profile & achievements
│   └── AiChatController.php   # AI tutor assistant
├── database/
│   ├── schema.sql            # Full MySQL database schema (19 tables)
│   ├── seed.sql              # Seed data for topics, lessons, quizzes
│   ├── setup_database.bat    # Windows batch script for automated DB setup
│   └── setup_database.ps1    # PowerShell script for automated DB setup
├── middleware/
│   └── AuthMiddleware.php    # Bearer token validation middleware
├── utils/
│   └── Response.php          # Standardized JSON response wrapper
├── .htaccess                 # Apache rewrite configuration
├── deploy_to_xampp.bat       # One-click deployment script to XAMPP htdocs
└── run_local_server.bat      # PHP CLI dev server runner
```

---

## ⚡ Quick Start & Deployment Guide

### Option 1: Deploy to XAMPP (Recommended)

1. **Deploy to `htdocs`**:
   Run the included deployment script:
   ```cmd
   deploy_to_xampp.bat
   ```
   *Or manually copy the `algoquest_backend` folder to `C:\xampp\htdocs\algoquest_backend\`.*

2. **Start Apache & MySQL**:
   Open XAMPP Control Panel and click **Start** for both **Apache** and **MySQL**.

3. **Import Database**:
   Run the automated database setup script:
   ```cmd
   cd database
   setup_database.bat
   ```
   *Or via phpMyAdmin (`http://localhost/phpmyadmin/`): create database `algoquest_db` and import `database/schema.sql` followed by `database/seed.sql`.*

4. **Verify Operational Status**:
   Test the health check endpoint in your web browser:
   ```
   http://localhost/algoquest_backend/api/index.php?route=health
   ```
   *Expected Output:*
   ```json
   {
     "success": true,
     "message": "AlgoQuest API is operational.",
     "data": {
       "version": "1.0.0",
       "status": "ONLINE"
     }
   }
   ```

---

### Option 2: PHP Built-in CLI Server

Run directly inside the `algoquest_backend` directory:
```bash
php -S 0.0.0.0:8000 -t api
```
Access at: `http://localhost:8000/health`.

---

## 🔌 API Endpoints Summary

All requests and responses use `Content-Type: application/json`.  
Protected endpoints require HTTP header: `Authorization: Bearer <token>`.

| Method | Endpoint | Description | Auth Required |
| :--- | :--- | :--- | :---: |
| `GET` | `/health` | API operational health check | ❌ |
| `POST` | `/auth/register` | Register new user account | ❌ |
| `POST` | `/auth/login` | Authenticate and return bearer token | ❌ |
| `POST` | `/auth/logout` | Invalidate current session token | ✅ |
| `GET` | `/auth/me` | Fetch authenticated user profile | ✅ |
| `POST` | `/user/personalize` | Save onboarding learning goals | ✅ |
| `GET` | `/dashboard` | Fetch dashboard stats, streak, and active quest | ✅ |
| `GET` | `/topics` | List 7 roadmap chapters with progress | ✅ |
| `GET` | `/topics/{id}` | Fetch chapter details and lesson list | ✅ |
| `POST` | `/lessons/{id}/complete` | Complete lesson and award XP | ✅ |
| `GET` | `/algorithms` | Fetch algorithm metadata and complexity | ✅ |
| `GET` | `/quizzes/lesson/{id}` | Fetch quiz questions and options | ✅ |
| `POST` | `/quizzes/{id}/submit` | Submit answers and receive graded results | ✅ |
| `GET` | `/profile` | Fetch full profile, skill masteries, and badges | ✅ |
| `PUT` | `/profile` | Update user profile details | ✅ |
| `POST` | `/ai/chat` | Send query to Quest AI tutor assistant | ✅ |
| `GET` | `/ai/history` | Fetch conversation history with Quest AI | ✅ |

---

## 📄 License

```text
MIT License

Copyright (c) 2024 Kiruthiga Murugucholan
```
