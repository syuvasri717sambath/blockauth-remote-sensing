# 🛡️ BlockAuth – Blockchain-Assisted Verifiable & Secure Remote Sensing Image Retrieval

A web-based secure remote sensing image sharing and verification platform developed using **Java 21**, **Spring Boot**, **Thymeleaf**, and **MySQL**. **BlockAuth** implements **AES-128 encryption**, **SHA-256 cryptographic block hashing**, and **dual-network blockchain verification** to ensure tamper-evident storage, key-controlled authorization, and verifiable image retrieval across cloud environments.

---

## 🌐 Live Demo

- **Live Application:** [https://blockauth-remote-sensing.onrender.com](https://blockauth-remote-sensing.onrender.com)
- **GitHub Repository:** [https://github.com/syuvasri717sambath/blockauth-remote-sensing](https://github.com/syuvasri717sambath/blockauth-remote-sensing)

---

## 📌 Project Overview

Remote sensing satellite and aerial imagery often contain sensitive geospatial data that require strict access control, integrity verification, and secure cloud storage. **BlockAuth** addresses these challenges by combining symmetric cryptographic encryption with immutable blockchain ledger tracking.

The application follows a **Spring Boot MVC layered architecture**, with **Thymeleaf** used for role-based dynamic dashboards and **MySQL** used for persistent storage of user accounts, encrypted file metadata, access requests, and linked blockchain blocks across two independent networks.

---

## ✨ Key Features

- **Role-Based Access Control (RBAC):** Dedicated authentication and dashboards for **Data Owners**, **Cloud Server Administrators**, and **Data Users**.
- **AES-128 File Encryption & Decryption:** Remote sensing images are encrypted before cloud storage using deterministic AES secret keys and decrypted only upon verified key authorization.
- **SHA-256 Blockchain Integrity Ledger:** Every uploaded file generates a cryptographically linked block containing the block index, timestamp, file hash, previous block hash, current block hash, and validator node ID.
- **Dual Blockchain Network Support:** Supports appending and auditing blocks across **Network 1 (Main Chain)** and **Network 2 (Sidechain)** with real-time chain integrity validation.
- **Cloud Server Authorization Workflow:** Cloud administrators review and approve Data Owner and Data User registrations, issue cryptographic secret keys, and authorize file access requests.
- **Verifiable Image Retrieval:** Data Users browse available encrypted files, submit access requests, verify released file keys, and download original decrypted images.
- **Interactive Blockchain Explorer:** Public network views displaying complete block hash chains, genesis blocks, and tamper-detection status.

---

## 🛠️ Technology Stack

| Category | Technologies |
| :--- | :--- |
| **Programming Language** | Java 21 |
| **Backend Framework** | Spring Boot 3.4.0 |
| **Frontend** | HTML5, CSS3, JavaScript |
| **Template Engine** | Thymeleaf |
| **Database** | MySQL 8.0 (Local MySQL & Aiven Cloud MySQL) |
| **ORM & Persistence** | Spring Data JPA, Hibernate ORM 6.6 |
| **Cryptography & Security** | Java JCA (`javax.crypto` AES-128, `MessageDigest` SHA-256) |
| **Build Tool** | Apache Maven (with Maven Wrapper) |
| **Containerization** | Docker (Multi-stage Eclipse Temurin 21 build) |
| **Version Control** | Git & GitHub |
| **Cloud Deployment** | Render Web Service & Aiven Managed MySQL |

---

## 🏗️ Application Architecture

The application follows a layered Spring Boot MVC and cryptographic service architecture.

```text
                        USERS
         (Data Owner | Cloud Server | Data User)
                          |
                          v
                 FRONTEND INTERFACE
                 HTML5 / CSS3 / UI
                          |
                          v
                 THYMELEAF TEMPLATES
                          |
                          v
               SPRING BOOT CONTROLLERS
      (Home | Owner | Cloud | User Controllers)
                          |
                          v
                    SERVICE LAYER
         (PortalService & CryptoBlockchainService)
                          |
           +--------------+--------------+
           |                             |
           v                             v
    CRYPTO & STORAGE                 JPA LAYER
 (AES-128 + SHA-256 + Uploads)    (Spring Data JPA)
                                         |
                                         v
                                     MYSQL 8.0
                         (Users, Files, Requests, Blocks)
```

---

## 📂 Project Structure

```text
blockauth-remote-sensing/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/yuvasri/blockauth/
│       │       │
│       │       ├── BlockAuthApplication.java
│       │       │
│       │       ├── config/
│       │       │   └── WebConfig.java
│       │       │
│       │       ├── controller/
│       │       │   ├── HomeController.java
│       │       │   ├── OwnerController.java
│       │       │   ├── CloudController.java
│       │       │   └── UserController.java
│       │       │
│       │       ├── model/
│       │       │   ├── UserAccount.java
│       │       │   ├── RemoteFileRecord.java
│       │       │   ├── AccessRequestRecord.java
│       │       │   └── BlockchainBlock.java
│       │       │
│       │       ├── repository/
│       │       │   ├── UserAccountRepository.java
│       │       │   ├── RemoteFileRepository.java
│       │       │   ├── AccessRequestRepository.java
│       │       │   └── BlockchainBlockRepository.java
│       │       │
│       │       └── service/
│       │           ├── CryptoBlockchainService.java
│       │           └── PortalService.java
│       │
│       └── resources/
│           ├── templates/
│           │   ├── index.html
│           │   ├── portal.html
│           │   ├── owner-register.html
│           │   ├── owner-login.html
│           │   ├── owner-dashboard.html
│           │   ├── cloud-login.html
│           │   ├── cloud-dashboard.html
│           │   ├── user-register.html
│           │   ├── user-login.html
│           │   ├── user-dashboard.html
│           │   └── network-view.html
│           │
│           ├── application.properties.example
│           └── application-prod.properties
│
├── .mvn/wrapper/
├── Dockerfile
├── mvnw.cmd
├── pom.xml
├── .gitignore
└── README.md
```

*Note: Sensitive local configuration (`application.properties`) and runtime encrypted file storage (`uploads/`) are excluded from version control via `.gitignore`.*

---

## ⚙️ Prerequisites

Make sure the following software is installed for local execution:

- Java Development Kit (JDK) 21
- MySQL Server 8.0+
- Apache Maven (or use the included `mvnw.cmd` Maven Wrapper)
- Git
- IntelliJ IDEA, Eclipse, or Visual Studio Code

---

## 🚀 Installation and Local Setup

### 1. Clone the Repository
```bash
git clone https://github.com/syuvasri717sambath/blockauth-remote-sensing.git
```

### 2. Navigate to the Project Folder
```bash
cd blockauth-remote-sensing
```

### 3. Configure Database Credentials
Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties` and update your local MySQL password:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/blockauth_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```
*Do not commit `application.properties` or database credentials to GitHub.*

### 4. Build the Application
```bash
mvnw.cmd clean install
```

### 5. Run the Application
```bash
mvnw.cmd spring-boot:run
```

### 6. Open in Your Browser
```text
http://localhost:8080
```

---

## 🔐 Cryptographic & Blockchain Workflow

1. **Registration & Cloud Authorization:** Data Owners and Data Users register on the portal and await approval from the **Cloud Server** (`cloud` / `cloud123` default demo credentials).
2. **Key Issuance:** Once authorized, the Cloud Server issues cryptographic secret keys to participants.
3. **Encryption & Block Mining:** When a Data Owner uploads a remote sensing image, `CryptoBlockchainService` encrypts the binary payload with **AES-128**, computes the **SHA-256** hash of the file and block metadata, links it to the previous block's hash, and appends the block to **Network 1** or **Network 2**.
4. **Access Request & Key Release:** A Data User requests access to an uploaded file; upon Cloud Server approval, the verified File Key is released to the user.
5. **Verifiable Decryption:** The Data User enters the File Key to decrypt the ciphertext and download the verified remote sensing image.

---

## 🐳 Docker Deployment

Build the Docker image:
```bash
docker build -t blockauth-remote-sensing .
```

Run the container with production environment variables:
```bash
docker run -p 8080:8080 \
  -e DB_URL="jdbc:mysql://YOUR_DB_HOST:YOUR_DB_PORT/defaultdb?sslMode=REQUIRED" \
  -e DB_USER="YOUR_DB_USER" \
  -e DB_PASS="YOUR_DB_PASSWORD" \
  blockauth-remote-sensing
```

---

## ☁️ Cloud Deployment

The application is deployed using **Render** (Docker runtime) connected to a managed **Aiven Cloud MySQL 8** database.

- **Live URL:** [https://blockauth-remote-sensing.onrender.com](https://blockauth-remote-sensing.onrender.com)

### Deployment Workflow
1. Push the Spring Boot source code and `Dockerfile` to GitHub.
2. Provision a cloud MySQL database on Aiven and obtain connection credentials.
3. Connect the GitHub repository to a Render Web Service using the Docker runtime.
4. Configure `DB_URL`, `DB_USER`, and `DB_PASS` securely in Render Environment Variables.
5. Deploy the service and access the live application via the Render URL.

*(Note: On Render's free tier, inactive instances typically spin down after 15 minutes of inactivity and may take ~30–50 seconds to wake up on the initial request.)*

---

## 🔒 Security and Reliability

- Database credentials and cloud secrets are externalized using Spring Boot profiles (`application-prod.properties`) and environment variables.
- Sensitive local property files and uploaded binary files are ignored via `.gitignore`.
- Tamper detection validates cryptographic SHA-256 hash links across consecutive blocks in both blockchain networks.
- Symmetric AES encryption protects remote sensing files at rest on the server filesystem.

---

## 🔮 Future Enhancements

- Integrate cloud object storage (AWS S3 / Cloudflare R2) for persistent encrypted file storage across container restarts.
- Add asymmetric RSA/ECC key exchange for end-to-end key distribution.
- Implement IPFS (InterPlanetary File System) content-addressed storage for decentralized remote sensing imagery.
- Add smart-contract-based automated access policy enforcement.
- Introduce audit log exports and visual analytics for blockchain transaction metrics.

---

## 🎯 Project Objective

The primary objective of **BlockAuth** is to design and implement a verifiable, tamper-evident, and secure remote sensing image sharing framework in cloud environments using Java, Spring Boot, AES cryptography, and SHA-256 blockchain principles.

---

## 👩‍💻 Developer

Developed by **S Yuvasri** as a Java Full Stack & Cloud Security Project.

**Technologies:** Java 21 | Spring Boot 3.4 | Thymeleaf | MySQL 8 | AES-128 & SHA-256 | Docker | Render

⭐ **If you find this project useful, consider giving the repository a star on GitHub!**  
Repository: [https://github.com/syuvasri717sambath/blockauth-remote-sensing](https://github.com/syuvasri717sambath/blockauth-remote-sensing)
