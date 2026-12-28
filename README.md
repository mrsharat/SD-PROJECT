# Veterinary Clinic Management System

- **Domain:** Community and Services
- **Core Tables:** `owners`, `patients_pets`, `treatments`
- **Tech Stack:** Java 21, `javax.servlet` (Embedded Apache Tomcat 9), Swing (`javax.swing`), JDBC, MySQL

## Project Structure

```text
SD PROJECT/
├── config/
│   └── db.properties              # MySQL connection settings
├── lib/
│   └── README.txt                 # Place mysql-connector-j-*.jar here
├── sql/
│   ├── schema.sql                 # Creates vet_clinic_db and core tables
│   └── sample_data.sql            # Optional realistic seed data
├── src/
│   └── com/vetclinic/
│       ├── GuiMain.java           # Swing (javax) GUI entry point
│       ├── Main.java              # Optional console CLI entry point
│       ├── config/
│       │   └── DBConnection.java  # JDBC connection manager
│       ├── model/
│       │   ├── Owner.java         # Model for owners table
│       │   ├── Pet.java           # Model for patients_pets table
│       │   └── Treatment.java     # Model for treatments table
│       ├── dao/
│       │   ├── OwnerDAO.java      # CRUD & search for owners
│       │   ├── PetDAO.java        # CRUD, owner filter & search for patients_pets
│       │   └── TreatmentDAO.java  # CRUD, status filter, follow-ups & reports
│       ├── ui/
│       │   ├── UITheme.java       # Shared colors, fonts, styled buttons & tables
│       │   ├── MainFrame.java     # Main window with header, DB badge & tabs
│       │   ├── DashboardPanel.java# KPI cards, status summary & follow-ups
│       │   ├── OwnersPanel.java   # Owners table, search & form CRUD
│       │   ├── PetsPanel.java     # Pets table, filters & form CRUD
│       │   └── TreatmentsPanel.java# Treatments table, badges, filters & form CRUD
│       ├── service/
│       │   └── ClinicService.java # Interactive CLI workflows & table printing
│       └── util/
│           └── InputUtil.java     # Validated console input helpers
├── compile.bat                    # Compiles Java source files into bin/
├── run.bat                        # Launches the javax.swing GUI
├── run-cli.bat                    # Launches the console version
└── .gitignore
```

## Database Schema

1. **`owners`**
   - `owner_id` (PK, `AUTO_INCREMENT`), `full_name`, `phone`, `email` (`UNIQUE`), `address`, `created_at`
2. **`patients_pets`**
   - `pet_id` (PK, `AUTO_INCREMENT`), `owner_id` (FK → `owners.owner_id`, `ON DELETE CASCADE`), `pet_name`, `species`, `breed`, `gender` (`ENUM`), `date_of_birth`, `weight_kg`, `medical_notes`, `created_at`
3. **`treatments`**
   - `treatment_id` (PK, `AUTO_INCREMENT`), `pet_id` (FK → `patients_pets.pet_id`, `ON DELETE CASCADE`), `treatment_date`, `vet_name`, `diagnosis`, `treatment_description`, `medication`, `cost`, `follow_up_date`, `status` (`ENUM`), `created_at`

## Setup & Run Instructions

### 1. Create the MySQL Database
Open MySQL Workbench or the MySQL CLI and execute:
1. `sql/schema.sql`
2. `sql/sample_data.sql` *(optional sample records)*

### 2. Add the MySQL JDBC Driver
Download **MySQL Connector/J** (Platform Independent) from:
https://dev.mysql.com/downloads/connector/j/

Extract `mysql-connector-j-x.x.x.jar` and place it inside the `lib/` folder.

### 3. Configure Database Credentials
Edit `config/db.properties` and set your MySQL `db.username` and `db.password` (or create `config/db.local.properties` to override locally).

You can also override via environment variables:
- `VET_DB_URL`
- `VET_DB_USER`
- `VET_DB_PASSWORD`

### 4. Compile & Run (Windows)
```bat
compile.bat
run-web.bat   :: Launches the javax.servlet web app at http://localhost:8080
run.bat       :: Launches the javax.swing desktop GUI
run-cli.bat   :: Optional: launches the console menu version
```

## Features
- **Owners Management:** Add, view all, search (by name/phone/email), update, delete (cascades to pets & treatments).
- **Patients / Pets Management:** Register pet linked to an owner, view all with owner names, filter by owner, search (by name/species/breed/owner), update, delete.
- **Treatments Management:** Record treatment for a pet, view all with pet & owner names, filter by pet or status, update details or status only, delete.
- **Reports & Summary:** Overall clinic counts, completed revenue, breakdown by treatment status, pet medical history, and upcoming follow-up appointments.
- **Security & Reliability:** Uses `PreparedStatement` for all SQL queries, `try-with-resources` for safe resource cleanup, and validated console input.
