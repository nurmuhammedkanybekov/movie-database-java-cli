
# Nur_MovieTask — Project Documentation

## 1. Overview

Nur_MovieTask is a Java console application built to manage a movie database, fulfilling the "NokiaMovieTask" requirements.
It provides a simple yet powerful command-line interface (CLI) that allows users to manage movies, directors, and actors.

The application supports:
  - Adding new movies and people (actors/directors)
  - Deleting people (with constraints)
  - Listing and filtering movies dynamically through a flexible query command

## 2. Technology Stack

  - **Language:** Java 11
  - **Build Tool:** Apache Maven
  - **Database:** H2 (In-Memory)
  - **Data Access:** JDBC (Java Database Connectivity)
  - **Testing Framework:** JUnit 5

## 3. Database Design (ERD)

The database design follows a normalized relational schema consisting of three main tables to effectively manage relationships between movies, directors, and actors.

**Tables:**
  - **Person** – Stores all people (actors and directors). `name` serves as the Primary Key (PK).
  - **Movie** – Stores movie information. Includes a Foreign Key (FK) to Person for its director. Has a Unique Constraint on (title, director\_name).
  - **Movie\_Actor** – A join table implementing the many-to-many relationship between movies and actors.

**ER Diagram (Mermaid):**

To visualize the structure, paste the following into a Mermaid-compatible tool such as draw.io (Menu → Arrange → Insert → Advanced → Mermaid...):

```mermaid
erDiagram
    Person {
        VARCHAR name PK
        VARCHAR nationality
    }
    Movie {
        INT id PK "auto_increment"
        VARCHAR title
        INT length_seconds
        VARCHAR director_name FK
    }
    Movie_Actor {
        INT movie_id PK FK
        VARCHAR actor_name PK FK
    }

    Movie ||--o{ Movie_Actor : "has actors"
    Person ||--o{ Movie_Actor : "is actor"
    Person ||--o{ Movie : "directs"
}
````

## 4\. Build & Run Instructions

**Prerequisites:**

  * Java 11 or higher
  * Apache Maven

### Step 1 — Build the Project

1.  Open a terminal and navigate to the project’s root directory (where `pom.xml` is located).
2.  Run the following command:
    ```sh
    mvn clean package
    ```
3.  Maven will:
      * Compile the source code
      * Run unit tests
      * Generate an executable JAR file at:
        `target/Nur_MovieTask-1.0-SNAPSHOT.jar`

### Step 2 — Run the Application

1.  From the same directory, execute:
    ```sh
    java -jar target/Nur_MovieTask-1.0-SNAPSHOT.jar
    ```
2.  The application will:
      * Initialize the in-memory H2 database
      * Launch the interactive command-line interface (CLI)
      * Display the main menu for user interaction

## 5\. Code Documentation (Javadoc)

The source code includes detailed Javadoc comments for each class and method.

### Generate Javadoc:

1.  Run the following command from the project root:
    ```sh
    mvn javadoc:javadoc
    ```
2.  After generation, open the documentation in a web browser:
    `target/site/apidocs/index.html`