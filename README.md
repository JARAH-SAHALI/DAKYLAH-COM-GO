<h1 align="center">💻 COM & GO\</h1>

<h3 align="center">Computer Laboratory Monitoring and Student Usage Management System</h3>

<p align="center">
<strong>A Java-Based Computer Laboratory Management System\</strong>

\</p>

---

## 📌 PROJECT DESCRIPTION

Com & Go is a Java-based application designed to monitor computer availability and manage student usage in the university's computer laboratory. The system provides separate student and administrator interfaces connected to a shared backend and database to make computer laboratory monitoring more organized and efficient.

The student interface allows students to view available computers and submit their usage information, while the administrator interface provides tools for monitoring computer statuses and managing student usage records.

## 🎯 PROBLEM BEING ADDRESSED

The project addresses the following problems:

- Difficulty monitoring available and occupied computers.
- Manual tracking of student computer assignments.
- Difficulty managing student usage records.
- Lack of an organized computer availability monitoring system.

## 🎯 PROJECT OBJECTIVES

- Develop an organized computer laboratory monitoring system.
- Allow students to select available computers.
- Monitor computer availability and usage.
- Manage student usage records.
- Provide administrators with an organized dashboard.
- Connect the student and administrator interfaces to a shared database.

## 👥 TARGET USERS

| **USER**       | **DESCRIPTION**                                        |
| -------------- | ------------------------------------------------------ |
| Students       | View available computers and submit usage information. |
| Administrators | Monitor computer statuses and manage student records.  |

## ⚙️ MAIN FEATURES

| **FEATURE**           | **DESCRIPTION**                                                              |
| --------------------- | ---------------------------------------------------------------------------- |
| Computer Availability | Displays the current status of laboratory computers.                         |
| Computer Selection    | Allows students to select available computers.                               |
| Student Information   | Collects student information before computer usage.                          |
| Admin Dashboard       | Provides administrators with an overview of computer usage and availability. |
| Usage Records         | Stores and displays student usage information.                               |
| Computer Management   | Allows administrators to manage computer statuses.                           |
| Time-Out Notification | Provides notifications related to expected student time-outs.                |
| Database Connection   | Connects the application to a shared database through the backend.           |

## 🧰 TECHNOLOGIES USED

| **TECHNOLOGY**      | **PURPOSE**                                                  |
| ------------------- | ------------------------------------------------------------ |
| Java                | Main programming language.                                   |
| Java Swing          | Development of the graphical user interfaces.                |
| Spring Boot         | Backend application and REST API.                            |
| Supabase PostgreSQL | Database for storing computer and student usage information. |
| Maven               | Backend project and dependency management.                   |
| Visual Studio Code  | Development environment.                                     |
| Git and GitHub      | Source code management and project collaboration.            |

## 👨‍💻 TEAM MEMBERS AND ROLES

| **TEAM MEMBER**               | **ASSIGNED TASKS**                                                                                                                                                                                                                          |
| ----------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Ramirez, Daniella V.**      | Responsible for project documentation and system testing, including organizing and formatting the written report, preparing test cases, recording testing results, preparing system screenshots, and assisting with the final presentation. |
| **Sahali, Princess Jarah E.** | Responsible for developing the Com & Go system using Java, creating the student and administrator graphical user interfaces (GUI), implementing system functionalities, connecting the system to the database, and fixing coding errors.    |
| **Valino, Kyle L.**           | Responsible for system analysis and technical documentation, including preparing the system background, objectives, scope, and limitations, identifying system requirements, and creating the flowcharts and other system diagrams.         |

---

## 🧩 OOP CONCEPTS DEMONSTRATED

| **OOP CONCEPT**            | **APPLICATION IN COM & GO**                                                                                                                                                                                                                       |
| -------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Classes and Objects        | The system uses classes such as `Main`, `AdminLogin`, `AdminDashboard`, and `StudentInterface` to organize its different components and functionalities. Objects are created from these classes to run the application and manage its operations. |
| Encapsulation              | Class members and methods are organized within their respective classes. Access modifiers are used to control access to class members.                                                                                                            |
| Inheritance                | The `AdminLogin`, `AdminDashboard`, and `StudentInterface` classes inherit from `JFrame`. Other classes also extend Swing or Java classes, such as `DonutChart` extending `JPanel`.                                                               |
| Polymorphism               | Method overriding is demonstrated through customized behavior in inherited classes, such as overriding `paintComponent()` to display the dashboard chart.                                                                                         |
| Methods                    | Methods perform specific system operations, such as loading computer information, submitting student bookings, refreshing backend data, updating computer statuses, and displaying records.                                                       |
| Exception Handling         | Exception handling is used to manage possible errors during application operations, including backend communication and data processing.                                                                                                          |
| Arrays and Data Structures | Arrays and collections such as lists are used to organize computer information, student records, and other application data.                                                                                                                      |

## 🚀 INSTRUCTIONS FOR RUNNING THE PROGRAM

1. Download or clone the Com & Go repository.
2. Make sure Java and the required backend configuration are available.
3. Open the project using a Java IDE.
4. Run `Main.java` to access the Student Interface.
5. Run `AdminLogin.java` to access the Administrator Interface.
6. Make sure the backend and database are running for the system to function properly.

**Note:** A configured backend and database connection are required to use the complete system.

## 📸 System Screenshots

### 1. Student Interface
![Student Interface](screenshots/student-interface.png)

### 2. Administrator Login
![Admin Login](screenshots/admin-login.png)

### 3. Administrator Dashboard
![Admin Dashboard](screenshots/admin-dashboard.png)

### 4. Computer Availability
![Computer Availability](screenshots/computer-availability.png)

### 5. Student Usage Records
![Student Records](screenshots/student-records.png)


---

## 📊 UML CLASS DIAGRAM

The UML Class Diagram illustrates the structure of the Com & Go system, including its main classes, attributes, methods, and relationships. It provides a visual representation of how the different classes are organized and connected within the application.

\<p align="center">
&#x20; \<img src="./screenshots/UML-diagram.png" alt="Com & Go UML Class Diagram" width="900">
\</p>

---

## ⚠️ KNOWN LIMITATIONS

- Administrators must manually manage certain student session activities.
- The system cannot automatically detect hardware or software problems.
- The system does not provide remote computer control.
- A working network connection and accessible database are required.
- System operations that depend on the backend cannot be completed when the backend or database is unavailable.

## 🔮 FUTURE IMPROVEMENTS

- Improve the user interface and overall user experience.
- Add more detailed computer usage reports.
- Enhance database management and monitoring.
- Improve system performance and reliability.
- Add additional monitoring and notification capabilities.

## 🏆 PROJECT CONTRIBUTORS

**DAKYLAH – TEAM 5**

1. Ramirez, Daniella V.
2. Sahali, Princess Jarah E.
3. Valino, Kyle L.

**COURSE:** OOP101 – Object-Oriented Programming

**SECTION:** BSIT 2112

**INSTITUTION:** Batangas State University – The National Engineering University

---

## 🤝 GITHUB CONTRIBUTIONS

| **TEAM MEMBER**               | **CONTRIBUTION**                                                                |
| ----------------------------- | ------------------------------------------------------------------------------- |
| **Ramirez, Daniella V.**      | Project documentation and system testing.                                       |
| **Sahali, Princess Jarah E.** | Java development, GUI creation, system implementation, and database connection. |
| **Valino, Kyle L.**           | System analysis, technical documentation, requirements, and system diagrams.    |

---

<h1 align="center">💻 COM & GO\</h1>

<p align="center">  <strong>DEVELOPED BY DAKYLAH – TEAM 5</strong>   <br>   <strong>BSIT 2112 | OOP101</strong> </p>
