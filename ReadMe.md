# 🧭 Enhanced Inventory System

## 📘 Overview

The **Enhanced Inventory System** is a Java-based desktop application built with **Swing**. It provides a user-friendly graphical interface for managing inventory, orders, suppliers, manufacturing processes, and barcode scanning.  

Designed for small to medium-sized businesses, this system streamlines **inventory management** and **manufacturing workflows** while storing data efficiently in **CSV files**.

---

## ✨ Features

### 🏠 Dashboard

- Displays key metrics such as low-stock items, pending orders, and work orders.  
- Includes quick actions to process orders and refresh data.

### 📦 Product Management

- Add, edit, delete, search, and import products.  
- Filter by name, category, or barcode.

### 📋 Order Management

- Create, process, or cancel orders.  
- Searchable and sortable order tables.

### 🏭 Supplier Management

- Add and view suppliers in a simple table layout.

### ⚙️ Manufacturing Tools

- Manage **Kits**, **Bills of Materials (BOMs)**, and **Work Orders**.  
- Create and assemble kits, and process work orders efficiently.

### 🔍 Scan Center

- Dedicated panel for barcode scanning, stock adjustments, batch processing, and scan history.  
- Simulates camera-based scans for testing.

### 💾 Data Persistence

- Automatically saves and loads data from CSV files.  
- Includes an **auto-backup** system for data integrity.

### 🧠 UI Enhancements

- Sidebar navigation  
- Sortable tables  
- Real-time search  
- Status bar for updates  

---

## ⚙️ Installation

### 🧩 Prerequisites

- **Java Development Kit (JDK)**: Version **8** or later  
  Download from [Oracle](https://www.oracle.com/java/technologies/javase-downloads.html) or use [OpenJDK](https://openjdk.org/).  
- **No external libraries required** — only standard Java (Swing, AWT).

---

### 🪜 Steps

1. **Clone or download the repository:**

   ```bash
   git clone http://10.1.48.89/gogs/Onyour630/InventorySystem.git

2. **Navigate to the project directory:**

   ```bash
   cd enhanced-inventory-system

3. **Compile the Code:**

   ```bash
   javac EnhancedInventorySystem.java

4. **Run the Application:**

   ```bash
   java EnhancedInventorySystem

If you encounter errors, verify your JAVA_HOME environment variable and ensure file I/O permissions are granted for CSV access.

---

## 🚀 Usage

### 🔧 Launching the App

After running the program, the main window will appear with a sidebar for navigation.
Use the sidebar to switch between:

Home (Dashboard)

- Products

- Orders

- Suppliers

- Manufacturing

- Scan Center

## 💡 Key Interactions

### Functionality

- Dashboard View metrics, process orders, refresh data
- Products Add, edit, delete, import, or search products
- Orders Add, process, or cancel orders
- Suppliers Add and manage supplier information
- Manufacturing Manage kits, BOMs, and work orders
- Scan Center Process barcodes, adjust stock, and view scan logs

### 📂 Data Files

#### The application uses the following CSV files for data storage

- products.csv
- suppliers.csv
- orders.csv
- kits.csv
- boms.csv
- work_orders.csv
- work_orders_log.csv
- scan_history.csv

- These files are automatically created in the project directory.
- Manual edits will be reflected when the application reloads data.

## 💾 Saving and Exiting

- Use File → Save All (or Ctrl + S) to manually save data.

- When closing, the app will prompt to save unsaved changes.

## 🧰 Troubleshooting

- Issue Solution
- Compilation errors Ensure all .java files are in the same directory and JDK 8+ is installed.
- Runtime errors Missing CSV files are auto-created; check console for load errors.
- Permission issues Grant read/write access to the working directory.
- UI issues Try running on a different Java version or adjust display scaling settings.
