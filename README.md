# netdex

![Java](https://img.shields.io/badge/Java-21-orange)
![Jakarta EE](https://img.shields.io/badge/Jakarta%20EE-10-blue)
![Tomcat](https://img.shields.io/badge/Tomcat-10.1-yellow)
![License](https://img.shields.io/badge/License-MIT-green)

Network and IT asset manager built with Jakarta EE, MVC and the DAO pattern. It keeps a structured inventory of devices, IP addresses, subnets and maintenance records, and will expose the same data through a REST API.

## Features

**Done**

- Account registration with server-side validation
- Login and logout with sessions; passwords hashed with BCrypt
- Every page protected by an authentication filter, except login, registration and the health check
- Full CRUD on network assets: add, view, edit, delete
- Rich asset form: text, choice lists, IP (IPv4/IPv6), MAC, number, email, dates and long text, all validated on the server
- Search across name, IP, MAC, location, vendor and serial number, filters by type and status, pagination

**Planned**

- Enrichment through external APIs (MAC vendor and IP geolocation lookup)
- Versioned REST API returning JSON, secured with API tokens
- Subnet and IP management with duplicate detection

## Tech stack

| Layer    | Technology                             |
| :------- | :------------------------------------- |
| Language | Java 21                                |
| Web      | Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0 |
| Server   | Apache Tomcat 10.1                     |
| Database | MySQL 8                                |
| Build    | Maven (war packaging)                  |

## Architecture

netdex follows the MVC pattern with a dedicated DAO layer.

- **Controller**: servlets only route requests and select views. No business logic.
- **Service**: business rules and validation.
- **DAO**: database access behind interfaces, with a JDBC implementation.
- **Model**: plain Java objects representing the business data.
- **View**: JSP pages with JSTL, stored under `WEB-INF` so the browser can only reach them through a servlet.

```text
src/main/java/com/netdex
├── controller  # Servlets (routing only)
├── service     # Business logic
├── dao         # Data access interfaces and JDBC implementations
├── model       # Business objects
├── filter      # Authentication and request filters
├── api         # REST endpoints (JSON)
└── util        # Shared helpers

src/main/webapp
└── WEB-INF/views # JSP pages
```

## Getting started

### Prerequisites

- JDK 21
- Apache Tomcat 10.1
- MySQL 8
- Maven (included in Eclipse IDE for Enterprise Java and Web Developers)

### Run locally

1. Clone the repository:

```bash
git clone https://github.com/ihcnabd/netdex.git
```

2. Import it in Eclipse as an existing Maven project.
3. Create the database and set the connection in `src/main/resources/db.properties`.
4. Run the project on Tomcat 10.1 (**Run As → Run on Server**).
5. Open `http://localhost:8080/netdex`.

### Build a WAR

```bash
mvn clean package
```

Deploy `target/netdex.war` to the `webapps` folder of any Tomcat 10.1 instance.

## REST API (planned)

Base path: `/api/v1`. Responses are JSON. Requests are authenticated with an API token sent in the `Authorization` header.

| Method | Endpoint        | Description     |
| :----- | :-------------- | :-------------- |
| GET    | `/devices`      | List devices    |
| GET    | `/devices/{id}` | Get one device  |
| POST   | `/devices`      | Create a device |
| PUT    | `/devices/{id}` | Update a device |
| DELETE | `/devices/{id}` | Delete a device |

## License

Released under the [MIT License](LICENSE).
