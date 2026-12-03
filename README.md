# Bus Travel Booking Management System

A college mini-project: a full-stack bus ticket booking app built with **Spring Boot 3, Spring Data JPA, MySQL** and a **Bootstrap 5 + Vanilla JavaScript** frontend.

## 1. Introduction
Admins can book, view, edit and cancel bus tickets, and search bookings by route, travel date or passenger. A database constraint plus service-layer checks guarantee that the same seat is never sold twice for the same bus on the same date.

## 2. Objectives
- Implement a clean 4-layer Spring Boot REST API.
- Persist data in MySQL through JPA (no mock data).
- Enforce business rules (seat range, dates, duplicate seats).
- Provide a responsive dashboard that talks to the API using `fetch()`.

## 3. Technologies
JDK 17 · Spring Boot 3.3.5 · Maven · Spring Data JPA/Hibernate · MySQL 8 · HTML5/CSS3 · Bootstrap 5 · Vanilla JS · JUnit 5 + Mockito · Postman

## 4. Architecture (4 layers)
```
Browser (index.html + app.js)
   │ fetch() JSON
Layer 1  BusBookingController      REST endpoints, request/response, status codes
Layer 2  BusBookingService(+Impl)  validation, business rules, duplicate-seat check
Layer 3  BusRepository             Spring Data JPA (JpaRepository)
Layer 4  MySQL  bus_booking_db.BusBookings
```
Support classes: `BusBooking` (entity), `BusBookingDTO`, `BusBookingMapper`, `GlobalExceptionHandler` + custom exceptions.

## 5. Database design
Table `BusBookings`: BookingID (PK, AUTO_INCREMENT), PassengerName VARCHAR(100), BusNumber VARCHAR(20), Source VARCHAR(50), Destination VARCHAR(50), TravelDate DATE, SeatNumber INT, TicketFare DECIMAL(10,2) — all NOT NULL.
- `UNIQUE (BusNumber, TravelDate, SeatNumber)` prevents double booking, even for two simultaneous requests.
- Indexes on (Source, Destination), TravelDate and PassengerName speed up reports.

## 6. Entity & repository
`BusBooking` maps to `BusBookings` with `@Entity`, `@Table`, `@Id`, `@GeneratedValue(IDENTITY)`, `@Column`. `BusRepository extends JpaRepository<BusBooking,Integer>` with:
`findBySourceIgnoreCaseAndDestinationIgnoreCase`, `findByTravelDate`, `findByPassengerNameIgnoreCase`, plus
`existsBy…SeatNumber` (new booking) and `existsBy…SeatNumberAndBookingIdNot` (update — excludes the booking being edited).

## 7. Service validations
Passenger/bus/source/destination not blank · inputs trimmed (bus number upper-cased) · source ≠ destination (case-insensitive) · seat 1–50 · travel date today or future · fare > 0 · duplicate seat rejected (409) · booking must exist for get/update/delete (404). A DB unique-violation caused by concurrent requests is also converted to a clean 409 message.

## 8. API (base `/api/v1/bus-bookings`)
| Operation | Method & Path | Success |
|---|---|---|
| Add | POST `/` | 201 + DTO |
| List | GET `/` | 200 |
| Get | GET `/{id}` | 200 / 404 |
| Update | PUT `/{id}` | 200 |
| Cancel | DELETE `/{id}` | 204 |
| Route report | GET `/reports/route?source=Mangalore&dest=Bangalore` | 200 |
| Date report | GET `/reports/date?travelDate=2026-12-15` | 200 |
| Passenger report | GET `/reports/passenger?passengerName=Chetan` | 200 |

Sample body:
```json
{"passengerName":"Chetan Shetty","busNumber":"KA19-F1234","source":"Mangalore",
 "destination":"Bangalore","travelDate":"2026-12-15","seatNumber":12,"ticketFare":850.00}
```
Errors return JSON: `{"timestamp":…,"status":409,"error":"Conflict","message":"Seat 12 on bus … is already booked …"}`
(400 validation, 404 not found, 409 duplicate seat, 500 unexpected).

## 9. Configure MySQL
1. Install MySQL Server + Workbench; make sure the server is running.
2. (Optional) run `database.sql` in Workbench. The app also auto-creates the DB/table on first start.
3. Edit `src/main/resources/application.properties`: set `spring.datasource.username` and replace `YOUR_MYSQL_PASSWORD`.

## 10. Import into Eclipse
`File → Import → Maven → Existing Maven Projects` → select the extracted `Bus-Travel-Booking-Management` folder → Finish. Wait for dependencies to download. Project JDK must be 17 (`Project → Properties → Java Compiler`).

## 11. Run
Right-click `BusTravelBookingApplication.java` → *Run As → Java Application* (or `mvn spring-boot:run`). Console should show "Started BusTravelBookingApplication" on port 8080.
Run tests: right-click `BusBookingServiceImplTest` → *Run As → JUnit Test* (or `mvn test`; no database needed).

## 12. Test with Postman
Import `Bus_Travel_Booking_API.postman_collection.json`. Run requests 1→8 in order (IDs assume the first booking has ID 1). The folder *Negative test examples* shows 400/404/409 cases. Run request 1 twice to see the duplicate-seat 409.

## 13. Open the frontend
Start the app, then browse to **http://localhost:8080/** (served from `src/main/resources/static`). Bootstrap loads from a CDN, so internet access is needed for styling.

## 14. Common errors
| Problem | Fix |
|---|---|
| `Access denied for user 'root'` | Wrong password in application.properties |
| `Communications link failure` | MySQL not running / wrong port |
| `Port 8080 already in use` | Stop other app or change `server.port` |
| Eclipse red errors / `release version 17 not supported` | Use JDK 17 and *Maven → Update Project* |
| Table `busbookings` doesn't exist (Linux) | Keep the `physical-strategy` line in application.properties |
| 400 on date | Use `yyyy-MM-dd` |

## 15. Folder structure
```
Bus-Travel-Booking-Management/
├── pom.xml
├── database.sql
├── README.md
├── Bus_Travel_Booking_API.postman_collection.json
└── src/
    ├── main/java/com/college/busbooking/
    │   ├── BusTravelBookingApplication.java
    │   ├── controller/BusBookingController.java
    │   ├── service/BusBookingService.java, BusBookingServiceImpl.java
    │   ├── repository/BusRepository.java
    │   ├── entity/BusBooking.java
    │   ├── dto/BusBookingDTO.java
    │   ├── mapper/BusBookingMapper.java
    │   └── exception/ (GlobalExceptionHandler + 3 custom exceptions)
    ├── main/resources/
    │   ├── application.properties
    │   └── static/ index.html, css/style.css, js/app.js
    └── test/java/com/college/busbooking/service/BusBookingServiceImplTest.java
```
----------------------------------------------------------------------------------------------------
---

## Screenshots Of Outputs

### 1. Eclipse Project Structure

![Eclipse Project Structure](SCREENSHOTS/01-eclipse-project.png)

### 2. Application Dashboard

![Application Dashboard](SCREENSHOTS/02-dashboard.png)

### 3. Create Booking API

![Create Booking API](SCREENSHOTS/03-postman-create-booking.png)

### 4. Display Bookings API

![Display Bookings API](SCREENSHOTS/04-postman-get-bookings.png)

### 5. MySQL Database Output

![MySQL Database Output](SCREENSHOTS/05-mysql-database.png)

### 6. Route Report

![Route Report](SCREENSHOTS/06-route-report.png)

### 7. Date and Passenger Reports

![Date and Passenger Reports](SCREENSHOTS/07-report-outputs.png)

### 8. Update and Cancel Operations

**Update output:**

![Update Output](SCREENSHOTS/09-update.png)

**Cancel (delete) output:**

![Delete Output](SCREENSHOTS/08-delete.png)

*Seat Arrangement output:**

![Seat Arrangement Output](SCREENSHOTS/SeatArrangementSetup.png)

----------------------------------------------------------------------------------------------------
Screenshots Of Outputs.

1. Eclipse Project Structure

URL : https://github.com/chetangurappamali-creator/bus-travel-booking-management/blob/master/SCREENSHOTS/01-eclipse-project.png

2. Application Dashboard

URL : https://github.com/chetangurappamali-creator/bus-travel-booking-management/blob/master/SCREENSHOTS/02-dashboard.png

3. Create Booking API

URL : https://github.com/chetangurappamali-creator/bus-travel-booking-management/blob/master/SCREENSHOTS/03-postman-create-booking.png

4. Display Bookings API

URL : https://github.com/chetangurappamali-creator/bus-travel-booking-management/blob/master/SCREENSHOTS/04-postman-get-bookings.png

5. MySQL Database Output

URL : https://github.com/chetangurappamali-creator/bus-travel-booking-management/blob/master/SCREENSHOTS/05-mysql-database.png

6. Route Report

URL : https://github.com/chetangurappamali-creator/bus-travel-booking-management/blob/master/SCREENSHOTS/06-route-report.png

7. Date and Passenger Reports

URL : https://github.com/chetangurappamali-creator/bus-travel-booking-management/blob/master/SCREENSHOTS/07-report-outputs.png

8. Update and Cancel Operations

URL FOR UPDATE OUTPUT : https://github.com/chetangurappamali-creator/bus-travel-booking-management/blob/master/SCREENSHOTS/09-update.png

URL FOR DELETE OUTPUT : https://github.com/chetangurappamali-creator/bus-travel-booking-management/blob/master/SCREENSHOTS/08-delete.png


---------------------------------------------------------------------------------------------------------------------------------------
