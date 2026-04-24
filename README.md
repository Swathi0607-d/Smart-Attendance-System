# 📷 Smart Attendance Tracker (QR Android App)

A modern QR-based smart attendance system developed as an Android application using Jetpack Compose. The app enables real-time, contactless attendance tracking through QR code generation and scanning, with separate workflows for Faculty and Students.

---

## 🎯 What It Does

📷 Generates time-based QR codes for attendance sessions
📱 Scans QR codes using camera in real time
👨‍🏫 Faculty can create sessions and monitor attendance
🎓 Students can scan and mark attendance instantly
📊 Displays attendance reports and subject-wise statistics

---

## 📊 Features

* QR code-based attendance system
* Real-time QR scanning using CameraX & ML Kit
* Role-based login (Faculty / Student)
* Attendance percentage tracking with alerts (<75%)
* Session-based attendance management
* Countdown timer for QR validity
* Attendance report generation

---

## 📱 Application Screens

1. Login Screen
2. Student Dashboard (attendance overview)
3. QR Code Scanner (camera-based scanning)
4. Faculty Dashboard (session management)
5. QR Code Display (session QR with timer)
6. Attendance Report (student presence list)

---

## 🛠️ Tech Stack

| Tool                  | Purpose                   |
| --------------------- | ------------------------- |
| Kotlin                | Core programming language |
| Jetpack Compose       | UI development            |
| Material Design 3     | UI styling and theming    |
| NavController         | Screen navigation         |
| ViewModel + StateFlow | State management          |
| CameraX               | Camera integration        |
| ML Kit                | QR code scanning          |

---

## 📁 Project Structure

SmartAttendance/
│
├── ui/                ← Compose UI screens
├── viewmodel/        ← State management logic
├── navigation/       ← Navigation setup
├── camera/           ← QR scanning (CameraX + ML Kit)
├── utils/            ← Helper functions
└── README.md

---

## ⚙️ How to Run

1. Clone the repository

git clone https://github.com/YOUR_USERNAME/SmartAttendance.git

2. Open in **Android Studio**

3. Build and run the project on:

* Physical Android device (recommended)
* Emulator

---

## ▶️ How It Works

1. Faculty logs in and creates a session
2. QR code is generated with a countdown timer
3. Students scan the QR using the app
4. Attendance is recorded instantly
5. Faculty can view attendance report

---

## 📋 Sample Output

* Student Name: V Swathi
* Status: Present
* Time: 01:26 PM
* Subject: XYZ

---

## 🎯 Purpose

This project demonstrates how QR-based systems can be used to automate attendance tracking in a fast, secure, and contactless way using modern Android technologies.

---

## 🧠 Skills Demonstrated

* Android app development using Jetpack Compose
* QR code generation and scanning
* Real-time camera integration (CameraX + ML Kit)
* State management using ViewModel and StateFlow
* Role-based navigation and UI design
* Data visualization (attendance statistics)

---

## 🎯 Use Cases

* Colleges and universities
* Office attendance systems
* Workshops and events
* Contactless check-in systems

---

## 🚀 Future Enhancements

* Firebase integration for cloud sync
* Multi-device attendance tracking
* Admin dashboard
* Data analytics and reports

---

## 👩‍💻 Author

V Swathi

---

## 📄 License

This project is open source and available under the MIT License.
