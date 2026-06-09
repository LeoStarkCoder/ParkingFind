# Comprehensive Project Report: ParkEasy
**Developers:** Lohith, Krupasham, Likhith, and Madhusudhan
**Date:** May 2026

---

# SECTION 1: ABSTRACT

### **1.1 Project Title**
**ParkEasy: A Cloud-Integrated Smart Parking Management System**

### **1.2 Executive Summary**
In the contemporary urban landscape, the rapid increase in vehicle ownership has outpaced the development of physical infrastructure, leading to a critical shortage of organized parking spaces. This shortage results in "parking cruising"—the act of driving around searching for a spot—which contributes to approximately 30% of city traffic congestion, increased carbon emissions, and significant user frustration. **ParkEasy** is an advanced Android application designed to bridge the gap between parking providers and vehicle owners through a seamless, real-time digital ecosystem. By digitizing the parking inventory, the application provides a transparent platform where users can discover, reserve, and navigate to parking slots with surgical precision.

### **1.3 Technical Framework**
Developed using the **Kotlin** programming language and the modern **Jetpack Compose** UI toolkit, ParkEasy prioritizes a high-performance, reactive user experience. The use of declarative UI allows for a fluid interface that adapts to complex data states without the overhead of traditional View-based systems. The backend architecture leverages **Firebase**, utilizing **Firebase Authentication** for secure user identity management and **Firebase Realtime Database** for instantaneous synchronization of parking slot availability across all client devices. This cloud-integrated approach ensures that data consistency is maintained even under high concurrent loads, preventing double-bookings.

### **1.4 Innovation in User Experience: The Spatial Selection Engine**
Unlike traditional parking apps that offer a simple list of available spots, ParkEasy introduces a **Spatial Selection Engine**. This feature provides users with a visual, map-like grid of a parking lot, complete with entry/exit indicators and inner road visualizations. This allows users to choose specific slots (e.g., S1, S15) based on their proximity to the entrance or terminal, rather than being assigned a random space. The system employs a sophisticated **Time-Overlap Algorithm**, ensuring that slots are marked as "Occupied" only during specific intervals. This temporal intelligence maximizes the utility of every parking space by allowing different users to book the same physical slot at different times of the day.

### **1.5 Key Results and Impact**
The implementation of ParkEasy demonstrates a significant reduction in the time required to secure a parking space. By allowing users to book in advance and navigate directly to a reserved slot, the application effectively digitizes the physical parking lot. Key features include:
*   **Dynamic Status Tracking:** Users can monitor their bookings through "Upcoming," "Active," and "Finished" states.
*   **Integrated Digital Tickets:** QR-capable tickets provide a paperless verification system.
*   **Automated Slot Recovery:** The system automatically re-lists slots as "Available" the moment a booking period expires or is cancelled, ensuring zero idle time for parking inventory.
*   **Comprehensive Profile Management:** Users can manage their security settings, including direct password updates and profile edits, directly within the app.

---

# SECTION 2: INTRODUCTION

### **2.1 Background of the Study**
The "Smart City" initiative is no longer a futuristic concept but a necessary evolution of urban living. One of the primary pillars of this evolution is Intelligent Transportation Systems (ITS). Within ITS, parking management remains one of the most manual and inefficient sectors. Traditional parking involves physical attendants, paper tickets, and a high degree of uncertainty regarding space availability. As cities grow denser, the need for an automated, transparent, and user-friendly parking reservation system becomes paramount. ParkEasy seeks to address these inefficiencies by applying cloud computing and mobile-first design to the parking industry.

### **2.2 Problem Statement**
Current parking challenges in metropolitan areas like Bengaluru can be categorized into three major areas:
1.  **Information Asymmetry:** Drivers have no way of knowing if a lot is full until they arrive, leading to wasted fuel and time. Existing apps often provide outdated information.
2.  **Lack of Visualization:** Most digital systems do not show the layout of the lot. For users with specific needs—such as those wanting to park near an elevator or an EV charging point—a simple list is insufficient.
3.  **Inefficient Space Recovery:** Traditional systems often fail to re-list a spot immediately after a vehicle leaves, or they do not account for time-based availability. If a slot is booked for the morning, it often remains blocked for the whole day in legacy systems, leading to under-utilized infrastructure.

### **2.3 The Proposed Solution: ParkEasy**
**ParkEasy** is formulated as a comprehensive mobile solution to these challenges. It serves as a dual-sided platform: it allows parking lot owners to list their facilities and manage their inventory, while providing users with a "Search, Select, and Park" workflow.

**The core philosophy of ParkEasy is built on three pillars:**
*   **Accessibility:** Making parking information available at the user's fingertips with a robust search engine that filters locations by area and name.
*   **Transparency:** Real-time pricing and slot status visualization. Users see exactly what they are paying for and where they will be parking.
*   **Security:** Utilizing industry-standard encryption through Firebase to protect user credentials and booking history.

### **2.4 Project Objectives**
The primary objectives of this project are:
*   **UI/UX Excellence:** To design a modern, **Dark Mode-compatible** UI that minimizes driver distraction while providing all necessary information.
*   **Spatial Mapping:** To implement a **Visual Slot Grid** that represents the physical layout of the parking lot, including roads and traffic flow markers.
*   **Dynamic Inventory Management:** To develop an automated **Slot Recovery System** that increases the `availableSlots` count as soon as a booking period expires.
*   **Verified Transactions:** To provide a centralized **History Management** system where users can track their spending and access digital tickets for verification.

### **2.5 Scope of the Study**
This report details the full software development life cycle (SDLC) of the ParkEasy application:
*   **Requirement Analysis:** Identifying the needs of both end-users and parking lot admins.
*   **System Design:** Designing the NoSQL database schema in Firebase and the reactive UI components in Kotlin.
*   **Implementation:** Building the core modules, including Authentication, Search, Slot Selection, and Payment Simulation.
*   **Testing:** Ensuring real-time synchronization and data integrity across multiple devices.

### **2.6 About the Development Team**
ParkEasy is the collaborative effort of **Lohith, Krupasham, Likhith, and Madhusudhan**. The team combined expertise in Android development, cloud databases, and UI/UX design to create an application that is not only functional but also aesthetically aligned with modern design standards.

---

# SECTION 3: SYSTEM ARCHITECTURE & DATABASE DESIGN

### **3.1 Entity-Relationship Overview**
The system is built on a non-relational Firebase structure, optimized for real-time reads and writes.

**ENTITIES & ATTRIBUTES:**

1. **User**
   - UID (PK): Unique Firebase Auth ID
   - Name: User's full name
   - Email: Registered email address
   - Phone: Contact number

2. **ParkingSpot**
   - ID (PK): Unique identifier for the location
   - Name: Name of parking area (e.g., "BMSCE Ground")
   - Area: Local neighborhood (e.g., "Basavanagudi")
   - Address: Full street address
   - TotalSlots: Total capacity of the lot
   - AvailableSlots: Current free count (updated dynamically)
   - PricePerHour: Hourly rate for reservation
   - ImageUrl: Remote URL for the location's photo
   - OwnerId (FK): Links to the User who manages the spot

3. **Booking**
   - ID (PK): Unique transaction identifier
   - UserId (FK): Links to the User who made the booking
   - SpotId (FK): Links to the ParkingSpot being booked
   - Date: Reservation date (DD-MM-YYYY)
   - Time: Start time (HH:MM AM/PM)
   - Duration: Hours booked
   - Total: Final price calculated (Slots * Price * Duration)
   - Status: Current state (UPCOMING | ACTIVE | FINISHED | CANCELLED)
   - Slots: List of selected IDs (e.g., ["S1", "S2"])
   - Snapshots: (SpotName, Address, ImageUrl) for persistent offline history

### **3.2 Key Logic Flows**
*   **Temporal Occupancy:** When a user selects a date and time, the system queries all `Bookings` for that `SpotId`. Any booking whose interval overlaps with the user's selection causes those specific `Slots` to be marked as "Occupied" (Gray) in the UI.
*   **Automatic Availability:** The `availableSlots` count is not a static number. It is recalculated based on the current time and active bookings, ensuring users always see the true capacity of the lot.
