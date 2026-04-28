# Campus Energy Intelligence System (CEIS)
### ⚡ Smart Sustainability Analytics Platform

A high-performance Java desktop application designed to monitor, analyze, and optimize energy consumption across a campus environment. This project demonstrates advanced Object-Oriented Programming (OOP), professional GUI design using Swing, and robust data persistence.

---

## 📸 Overview
The Campus Energy Intelligence System provides a "majestic" dashboard for campus administrators to track device energy usage, identify high-consumption patterns, and generate actionable sustainability reports.

## ✨ Key Features
- **Intelligent Dashboard**: Real-time stats and visual analytics.
- **Advanced OOP Design**: Utilizes Abstraction, Inheritance, and Encapsulation.
- **Custom Graphics**: Hand-drawn charts (Bar, Donut, Line) using `Java 2D Graphics`.
- **Hybrid Data Layer**: Seamlessly supports both **MySQL (JDBC)** and **CSV File Storage**.
- **Report Engine**: Generates professional `.txt` summaries including CO2 emission estimates.
- **Dark Mode UI**: Professional navy-glassmorphism aesthetic.

## 🚀 Getting Started

### Prerequisites
- **Java JDK 8** or higher installed.
- (Optional) **MySQL 8.x** for database support.

### Installation & Launch
1. **Clone/Download** the project repository.
2. **Setup Database (Optional)**:
   - Run the provided `schema.sql` in your MySQL instance.
   - Update `src/utils/AppConstants.java` with your MySQL credentials.
3. **Launch the app**:
   - Double-click `run.bat` on Windows.
   - Or run: `java -cp "out;lib/*" main.Main`

## 📁 Project Structure
```text
CampusEnergyIntelligence/
├── src/
│   ├── main/       # Entry point & Splash screen
│   ├── models/     # Device OOP hierarchy (Abstract Device, HVAC, etc.)
│   ├── db/         # JDBC & MySQL Connection Manager
│   ├── services/   # Business Logic layer
│   ├── fileio/     # CSV & Text Report Generator
│   ├── gui/        # Custom-painted Swing components & Theme
│   └── utils/      # Constants & Energy math
├── lib/            # External dependencies (MySQL Connector)
├── out/            # Compiled .class files
├── reports/        # Folder for generated TXT reports
├── data/           # Folder for CSV storage (fallback mode)
├── schema.sql      # Database DDL script
├── run.bat         # Launch script
└── compile.bat     # Compilation script
```

## 📊 Sample Data
The system includes an automatic **Seed Data Engine** that populates the application with sample devices (ACs, PC Labs, Lighting) and usage logs on the first launch for a complete demonstration experience.

---
*Created as a Majestic Java Lab Project.*
