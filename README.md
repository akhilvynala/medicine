  # MediFind Pharmacy Locator

MediFind helps users find participating pharmacies that have recorded a medicine in stock. Search by medicine, brand, strength, or form and optionally filter by city, address, state, or postal code. Results show the pharmacy address, a map-directions link, phone number, listed price in INR, stock quantity, and last update time.

## Technology

- Java 25 and Spring Boot 3.5
- Spring MVC, Thymeleaf, Spring Security, Spring Data JPA
- MySQL 8+
- Maven Wrapper

## Configure MySQL

The default connection uses `localhost:3306`, database `pharmacy_finder_db`, username `root`, and password `123456`. Override the credentials before starting if your MySQL setup differs:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/pharmacy_finder_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-mysql-password"
```

The database user needs permission to create/use the database. Change demo credentials before exposing the app outside your machine.

## Run

```powershell
.\mvnw.cmd spring-boot:run
```

Open `http://localhost:8080`. Public medicine search is available on the home page and at `/api/pharmacies/search?medicine=paracetamol&location=Boston`.

Register an owner account at `/register`. Registration creates your login and pharmacy profile. Sign in at `/login` with your email and password, then open `/manage` to enter medicine names, brands, strength, form, stock quantity, and price. Passwords are hashed; each owner can only view and edit inventory for pharmacies linked to their account.

## Availability data

This project does not connect to a pharmacy chain or external inventory provider. Search results come only from inventory entered by registered pharmacy owners. An empty result means no matching in-stock record has been entered. Users should call the pharmacy to confirm stock and price before travelling; listings can become outdated.
