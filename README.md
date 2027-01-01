# OnCall Garage Mechanic (Fullstack Java + React + MySQL)

A college-friendly fullstack roadside assistance platform where stranded **Bike** or **Car** customers register/login, find nearby garages, submit breakdown requests with GPS coordinates, and track the assigned **mechanic's live GPS location** — while the **garage & mechanic** manage incoming requests and share live location.

---

## Tech Stack
* **Backend:** Java 21, Spring Boot 3.4, Spring Security (BCrypt + HMAC Token), Spring Data JPA, MySQL
* **Frontend:** React 18, Vite, Leaflet (OpenStreetMap)
* **Testing:** JUnit 5 + H2 in-memory test profile (`src/test/resources/application.yml`)

---

## How to Run the Project

### 1. Start MySQL
Make sure **MySQL Server** is running on port `3306`.
* Default credentials in `backend/src/main/resources/application.yml`:
  * Database: `oncall_mechanic_db` (created automatically on startup via `createDatabaseIfNotExist=true`)
  * Username: `root`
  * Password: `root` (or set `$env:DB_PASSWORD="your_mysql_password"` before running Spring Boot)

### 2. Start the Backend (Spring Boot)
```powershell
cd backend
$env:DB_PASSWORD="your_mysql_password"   # optional if your MySQL root password is 'root'
mvn spring-boot:run
```
* Backend API runs at `http://localhost:8080`
* Health check: `http://localhost:8080/api/status`

### 3. Start the Frontend (React + Vite)
Open a second terminal:
```powershell
cd frontend
npm install
npm run dev
```
* Open **`http://localhost:5173`** in your browser.

---

## Demo Login Accounts (Seeded Automatically)
| Role | Email | Password |
| :--- | :--- | :--- |
| **Customer** | `customer@oncall.com` | `password123` |
| **Garage Owner** | `garage@oncall.com` | `password123` |

You can also click **Register** to create a brand-new Customer or Garage account (saved in MySQL `users` table).

---

## Key REST APIs
| Method | Endpoint | Auth | Purpose |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register Customer or Garage account |
| `POST` | `/api/auth/login` | Public | Login & receive Bearer token |
| `GET` | `/api/auth/me` | Token | Get logged-in user profile |
| `GET` | `/api/garages/nearby` | Public | Find nearby garages sorted by distance |
| `POST` | `/api/garages` | Token | Register a new garage |
| `GET` | `/api/garages/{id}/requests` | Token | Garage views customer requests & location |
| `POST` | `/api/requests` | Token | Customer submits breakdown request |
| `GET` | `/api/requests/{id}` | Token | Live tracking (customer, garage & mechanic GPS) |
| `POST` | `/api/requests/{id}/accept` | Token | Garage accepts request & assigns mechanic |
| `PATCH` | `/api/mechanics/{id}/location` | Token | Mechanic updates live GPS location |
| `PATCH` | `/api/requests/{id}/status` | Token | Update status (`ON_THE_WAY`, `ARRIVED`, `COMPLETED`) |
