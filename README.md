# ☁️ CloudVault  
## Distributed Cloud File Storage System

<p align="center">
  <b>A scalable backend system inspired by Google Drive & Dropbox</b>
</p>

<p align="center">
  Built using Java, Spring Boot, PostgreSQL, Redis, Kafka, Docker & AWS
</p>


---

# 📌 Overview

**CloudVault** is a production-oriented distributed cloud storage backend designed to solve real-world file storage problems at scale.

The system provides:

- 📤 Reliable large file uploads
- 🔄 Resume-able chunk uploads
- 🔐 Secure authentication & authorization
- 📂 File management
- 🤝 Permission-based file sharing
- ⚡ High-performance caching
- 📨 Event-driven processing
- ☁️ Cloud object storage integration


The project focuses on applying:

- High Level Design (HLD)
- Low Level Design (LLD)
- Distributed Systems Concepts
- Backend Engineering Practices


---

# 🎯 Problem Statement

Modern cloud storage platforms handle millions of users and billions of files.

The major engineering challenges are:


## ❌ Challenge 1: Large File Upload Failure

Imagine uploading a 20GB video.

Traditional approach:

```mermaid
flowchart LR

A[📁 Upload Started]
-->B[⏳ 50% Completed]
-->C[❌ Network Failure]
-->D[🔁 Restart Upload]

```

Problems:

- Wasted bandwidth
- Poor user experience
- No recovery mechanism


## ✅ Solution: Chunk Based Upload

CloudVault divides files into smaller chunks.


```mermaid
flowchart TD

A[📦 Large File]

A --> B[✂️ Split Into Chunks]

B --> C1[Chunk 1]
B --> C2[Chunk 2]
B --> C3[Chunk 3]
B --> C4[Chunk 4]


C1 --> D[🚀 Parallel Upload]
C2 --> D
C3 --> D
C4 --> D


D --> E[🔗 Merge Chunks]

E --> F[☁️ Store Final File]

```


Benefits:

✅ Resume failed uploads  
✅ Faster upload speed  
✅ Better reliability  


---

# ❌ Challenge 2: Duplicate File Storage


Example:


```
User A → movie.mp4 → 2GB

User B → movie.mp4 → 2GB

User C → movie.mp4 → 2GB

Total Storage = 6GB
```


## ✅ Solution: File Deduplication


Generate file hash:

```mermaid
flowchart LR

A[📄 File]

-->B[🔐 SHA-256 Hash]

-->C{Already Exists?}


C -->|Yes| D[♻️ Reuse Existing Storage]

C -->|No| E[☁️ Store New File]

```


Benefits:

- Reduced storage cost
- Faster uploads
- Efficient resource usage


---

# 🏗️ System Architecture (High Level Design)


```mermaid
flowchart LR


U[👤 User]


U --> API[🌐 API Gateway]


API --> AUTH[🔐 Auth Service]

API --> FILE[📂 File Service]

API --> SHARE[🤝 Sharing Service]


FILE --> META[🗄️ Metadata Service]


META --> DB[(PostgreSQL)]


FILE --> REDIS[(⚡ Redis Cache)]


FILE --> S3[☁️ AWS S3 Storage]


FILE --> KAFKA[📨 Kafka Event Bus]


KAFKA --> NOTIFY[🔔 Notification Service]

KAFKA --> PROCESS[⚙️ Processing Service]


PROCESS --> THUMB[🖼️ Thumbnail Generator]

PROCESS --> SCAN[🛡️ File Scanner]

```

---

# 🧩 Service Responsibilities


## 🔐 Authentication Service


Handles:

- User registration
- Login
- JWT generation
- Role management
- Password encryption


Technology:

```
Spring Security
JWT
BCrypt
```


---

# 📂 File Service


Responsible for:

- File upload
- File download
- File deletion
- Chunk management
- File versioning


Flow:


```mermaid
flowchart TD

A[📤 Upload Request]

-->B[🔍 Validate User]

-->C[Create Upload Session]

-->D[✂️ Upload Chunks]

-->E[🔗 Merge Chunks]

-->F[☁️ Store File]

-->G[💾 Save Metadata]

-->H[📨 Publish Event]

```

---

# 🗄️ Metadata Service


Stores information about files.


Important:

> Actual files are never stored inside the database.


Architecture:


```mermaid
flowchart LR

A[📄 File]

-->B[☁️ AWS S3]

A --> C[🗄️ PostgreSQL Metadata]


C --> D[
File Name
Size
Owner
Hash
URL
Created Time
]

```

---

# 🤝 Sharing Service


Handles:

- File sharing
- Access permissions
- Secure file access


Permission Model:


```mermaid
flowchart TD

A[📄 File]

-->B[🔑 Permission]


B --> C[👤 User]

C --> D{Access Type}

D --> E[READ]

D --> F[WRITE]

D --> G[OWNER]

```

---

# 📨 Event Driven Architecture


CloudVault uses Kafka for asynchronous processing.


```mermaid
sequenceDiagram


participant U as 👤 User
participant FS as 📂 File Service
participant S3 as ☁️ AWS S3
participant DB as 🗄️ PostgreSQL
participant K as 📨 Kafka
participant N as 🔔 Notification Service


U->>FS: Upload File

FS->>S3: Store Object

FS->>DB: Save Metadata

FS->>K: FileUploaded Event

K->>N: Consume Event

N->>U: Upload Completed Notification

```

---

# ⚡ Redis Usage


## 1. Metadata Caching


Without Redis:


```
Request
   |
Database Query
   |
Response

```


With Redis:


```mermaid
flowchart LR

A[📱 Request]

-->B{Redis Cache}


B -->|Hit| C[⚡ Return Data]

B -->|Miss| D[(🗄️ Database)]

D --> E[Save Cache]

E --> C

```


---

## 2. Rate Limiting


Example:

```
100 API requests/minute/user
```


Redis stores counters:


```
user:123:requests

value = 45

TTL = 60 seconds
```


---

# 🗄️ Database Design


```mermaid
erDiagram


USER ||--o{ FILE : owns

USER ||--o{ PERMISSION : receives

FILE ||--o{ PERMISSION : contains

FOLDER ||--o{ FILE : contains


USER {

int id

string name

string email

string password

string role

}


FILE {

int id

string name

long size

string hash

string storageUrl

datetime createdAt

}


FOLDER {

int id

string name

int parentFolderId

}


PERMISSION {

int id

string accessType

}

```

---

# 🧠 Low Level Design


## Design Patterns Used


---

## Strategy Pattern


Used for multiple storage providers.


```mermaid
classDiagram


class StorageStrategy{

+upload()

+delete()

}


class AWSStorage

class LocalStorage


StorageStrategy <|-- AWSStorage

StorageStrategy <|-- LocalStorage

```

Benefits:

- Easy extension
- Loose coupling


---

## Factory Pattern


Used for file processing.


```mermaid
flowchart TD


A[File Processor Factory]


A --> B[Image Processor]

A --> C[Video Processor]

A --> D[Document Processor]

```

---

## Observer Pattern


Kafka event communication follows observer architecture.


```
File Uploaded Event

        |
        |

-----------------------

Notification Service

Analytics Service

Processing Service

-----------------------

```

---

# 📁 Project Structure


```
cloudvault

│

├── auth-service

│

├── file-service

│

├── metadata-service

│

├── sharing-service

│

├── notification-service

│

├── common-library

│

├── docker-compose.yml

│

└── README.md

```

---

# 🛠️ Tech Stack


## Backend

- Java 17
- Spring Boot 3
- Spring Security
- Spring Data JPA
- Hibernate


## Database

- PostgreSQL


## Cache

- Redis


## Messaging

- Apache Kafka


## Storage

- AWS S3


## DevOps

- Docker
- Docker Compose
- GitHub Actions


## Testing

- JUnit 5
- Mockito
- Testcontainers


---

# 🧪 Testing Strategy


## Unit Testing

Examples:


```
FileServiceTest

UploadServiceTest

PermissionServiceTest

```


## Integration Testing


Using:


```
Testcontainers

PostgreSQL Container

Redis Container

```


---

# 📈 Scalability Design


## Horizontal Scaling


```mermaid
flowchart LR


LB[⚖️ Load Balancer]


LB --> A[Server Instance 1]

LB --> B[Server Instance 2]

LB --> C[Server Instance 3]


A --> DB[(Database)]

B --> DB

C --> DB

```

---

# 🔐 Security


Implemented:


✅ JWT Authentication

✅ BCrypt Password Hashing

✅ Role Based Access Control

✅ API Rate Limiting

✅ Secure File Permissions


---

# 🚀 Future Enhancements


- Kubernetes deployment
- CDN integration
- Elasticsearch file search
- AI based file classification
- Virus scanning pipeline
- Real-time collaboration
- Multi-region storage
- File version history


---

# 🎯 Engineering Concepts Demonstrated


✅ Distributed Systems  
✅ System Design  
✅ REST API Design  
✅ Database Modeling  
✅ Event Driven Architecture  
✅ Caching Strategy  
✅ Cloud Storage Design  
✅ Security Architecture  
✅ Low Level Design Patterns  


---

# 👨‍💻 Author


**Yash Goswami**

Backend Developer | AI/ML Enthusiast


---
