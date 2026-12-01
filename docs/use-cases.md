# SET09803 DevOps Group Coursework
## World Population Reporting System — Formal Use Case Specifications & UML 2.5 Use Case Diagram

### Document Control

| Field | Details |
| :--- | :--- |
| **Module** | SET09803 DevOps (Edinburgh Napier University) |
| **Project & Repository** | World Population Reporting System (`napier-devops-group-10/devops-group-10`) |
| **Prepared By** | Ali Octave (Systems Analyst & Documentation Lead) — Revised by Group 10 |
| **Team Members** | Ashraf Hoque (Scrum Master), Adrian Riera Granada, Mohammad Hasan, Nicquan Jolly, Ali Octave, Emron Lessey |
| **Version & Date** | Version 2.0 (Aligned to 32 Coursework Requirements & UML 2.5) — November 2026 |
| **Source Location** | `docs/use-cases.md` & `docs/uml.png` |

---

## 1. Introduction & Architectural Scope

This document defines the formal functional requirements and UML 2.5 Use Case model for the **World Population Reporting System** developed by Group 10 for SET09803 DevOps. In accordance with the module specification, the application provides read-only analytical reporting over the canonical MySQL `world` database (32 reporting requirements covering countries, cities, capital cities, urban/non-urban distributions, geographic totals, and languages).

> **Revision Note (v1.0 to v2.0):** Unimplemented administrative CRUD record-maintenance functions (`UC-003`) and external file-export flows (`UC-004`) from Version 1.0 have been removed to maintain strict traceability with the implemented Java/Maven codebase and automated JUnit test suite. Furthermore, the internal MySQL database layer is encapsulated within the system boundary in compliance with UML 2.5 modelling rules.

---

## 2. UML 2.5 Use Case Diagram

Figure 2.1 illustrates the system boundary, external actors, primary reporting use cases (mapped directly to `REQ-01` through `REQ-32`), and shared `«include»` behaviours for scope/Top-N filtering and report formatting.

![UML 2.5 Use Case Diagram for the World Population Reporting System](uml.png)

*Figure 2.1: UML 2.5 Use Case Diagram for the World Population Reporting System (SET09803 Group 10)*

---

## 3. External System Actors

| Actor Name | Type | Description & System Interaction |
| :--- | :--- | :--- |
| **Report User** | Primary Actor (Human) | An analyst, researcher, or end user who selects population report types, specifies geographic scope (World, Continent, Region, Country, District) or Top-N limits, and views formatted population reports. |
| **Automated Test / CI Runner** | Secondary Actor (External System) | The JUnit 5 integration harness and GitHub Actions CI/CD workflow that automatically invokes report generation queries against the containerised MySQL `world` database to verify accuracy and JaCoCo coverage. |

---

## 4. Use Case to Coursework Requirements Mapping (`REQ-01` to `REQ-32`)

| Use Case ID & Name | Mapped Requirements | Functional Summary |
| :--- | :--- | :--- |
| **UC-01: Generate Country Population Reports** | `REQ-01` to `REQ-06` | All countries in the world, a continent, or a region ordered by largest to smallest population, plus Top-N populated countries in each scope. |
| **UC-02: Generate City Population Reports** | `REQ-07` to `REQ-16` | All cities and Top-N populated cities across the world, a continent, a region, a country, or a district ordered by descending population. |
| **UC-03: Generate Capital City Population Reports** | `REQ-17` to `REQ-22` | All capital cities and Top-N populated capital cities across the world, a continent, or a region ordered by largest to smallest population. |
| **UC-04: Analyse Urban vs. Non-Urban Population** | `REQ-23` to `REQ-25` | Total population, population living in cities (amount and %), and population not living in cities (amount and %) for each continent, region, and country. |
| **UC-05: Query Total Population by Geographic Scope** | `REQ-26` to `REQ-31` | Total aggregate population of the World, a specified Continent, Region, Country, District, or City. |
| **UC-06: Generate World Language Reports** | `REQ-32` | Total speakers and percentage of world population for Chinese, English, Hindi, Spanish, and Arabic ordered from greatest to smallest. |
| **UC-07: Apply Scope & Top-N Filtering (`«include»`)** | All Parameterised REQs | Validates geographic identifiers (e.g., continent/region/country/district names) and positive integer `N` limits before executing SQL queries. |
| **UC-08: Format & Display Report (`«include»`)** | `REQ-01` to `REQ-32` | Formats retrieved MySQL result sets into aligned tabular columns (e.g., Code, Name, Continent, Region, Population, Capital) or single population totals and handles empty results. |
| **UC-09: Execute Automated Report Verification** | CI/CD & Test Suite | Executes unit and integration tests via Apache Maven (`mvn verify`) in Docker and GitHub Actions to validate SQL outputs and JaCoCo coverage. |

---

## 5. Formal Use Case Specifications

### UC-01: Generate Country Population Reports (`REQ-01` to `REQ-06`)

| Attribute | Specification |
| :--- | :--- |
| **Use Case ID & Name** | UC-01 — Generate Country Population Reports (`REQ-01` to `REQ-06`) |
| **Primary Actor** | Report User |
| **Goal** | Retrieve and view countries ordered from largest to smallest population globally, by continent, or by region, optionally restricted to the top N entries. |
| **Preconditions** | 1. The Java reporting application is running.<br>2. Connection to the containerised MySQL `world` database (port `3307`) is active. |
| **Postconditions** | A formatted country population report displaying Code, Name, Continent, Region, Population, and Capital is presented to the user. |
| **Trigger** | The Report User requests a country population ranking report (`REQ-01` through `REQ-06`). |
| **Main Success Scenario** | 1. The Report User selects a country population report option (World, Continent, or Region).<br>2. For scoped or Top-N variants (`REQ-02` to `REQ-06`), the user supplies the geographic filter and/or integer N.<br>3. The system executes UC-07 (Apply Scope & Top-N Filtering) to validate parameters.<br>4. The application queries the MySQL `country` and `city` tables ordered by `Population DESC`.<br>5. The system executes UC-08 (Format & Display Report) to render the results. |
| **Alternative Flow** | **Invalid Scope or `N <= 0`:** The system rejects invalid or non-positive Top-N parameters, logs a descriptive validation warning, and returns safely without throwing an unhandled exception. |
| **Exceptions** | • **Database Connection Failure:** Reports SQL connectivity error cleanly.<br>• **Empty Result Set:** Informs the user that no countries matched the supplied continent or region name. |

---

### UC-02: Generate City Population Reports (`REQ-07` to `REQ-16`)

| Attribute | Specification |
| :--- | :--- |
| **Use Case ID & Name** | UC-02 — Generate City Population Reports (`REQ-07` to `REQ-16`) |
| **Primary Actor** | Report User |
| **Goal** | Retrieve and view cities ordered from largest to smallest population across the world, a continent, a region, a country, or a district, including Top-N variants. |
| **Preconditions** | 1. The application is running.<br>2. The MySQL `world` database connection is established. |
| **Postconditions** | A formatted city report displaying Name, Country, District, and Population is output. |
| **Trigger** | The Report User requests a city population report (`REQ-07` through `REQ-16`). |
| **Main Success Scenario** | 1. The Report User selects the desired city report scope (World, Continent, Region, Country, or District).<br>2. The user provides the scope name and/or Top-N limit where required.<br>3. The system validates parameters via UC-07 (Apply Scope & Top-N Filtering).<br>4. The application executes the parameterised SQL join across `city` and `country` tables ordered by `city.Population DESC`.<br>5. The system renders the formatted city report via UC-08 (Format & Display Report). |
| **Alternative Flow** | **Unknown District or Country Name:** The query returns zero rows and UC-08 displays a clear `'No matching city records found'` message. |
| **Exceptions** | • **Database Unavailable:** Captures `SQLException` and terminates or returns an empty collection gracefully.<br>• **Invalid N Value:** Rejects `N <= 0` prior to query execution. |

---

### UC-03: Generate Capital City Population Reports (`REQ-17` to `REQ-22`)

| Attribute | Specification |
| :--- | :--- |
| **Use Case ID & Name** | UC-03 — Generate Capital City Population Reports (`REQ-17` to `REQ-22`) |
| **Primary Actor** | Report User |
| **Goal** | Retrieve and view capital cities ordered by descending population globally, by continent, or by region, including Top-N capital city rankings. |
| **Preconditions** | 1. The application is initialised.<br>2. Active JDBC connection to MySQL `world` database. |
| **Postconditions** | A formatted capital city report displaying Name, Country, and Population is presented. |
| **Trigger** | The Report User selects a capital city population report (`REQ-17` through `REQ-22`). |
| **Main Success Scenario** | 1. The Report User selects a capital city report (All or Top-N for World, Continent, or Region).<br>2. The system validates any continent/region filter and Top-N count via UC-07.<br>3. The application queries `country JOIN city ON country.Capital = city.ID` ordered by `city.Population DESC`.<br>4. The system outputs the formatted capital city report via UC-08 (Format & Display Report). |
| **Alternative Flow** | **Top-N Exceeds Available Capitals:** Returns all available matching capital cities in descending order without error. |
| **Exceptions** | • **JDBC Connection Error:** Logs connection failure and prevents application crash. |

---

### UC-04: Analyse Urban vs. Non-Urban Population (`REQ-23` to `REQ-25`)

| Attribute | Specification |
| :--- | :--- |
| **Use Case ID & Name** | UC-04 — Analyse Urban vs. Non-Urban Population (`REQ-23` to `REQ-25`) |
| **Primary Actor** | Report User |
| **Goal** | Compare total population against population living in cities and population not living in cities (both absolute numbers and percentages) for each continent, region, and country. |
| **Preconditions** | 1. Active JDBC connection to the MySQL `world` database containing `country` and `city` tables. |
| **Postconditions** | A breakdown report showing Area Name, Total Population, Urban Population (amount and %), and Non-Urban Population (amount and %) is displayed. |
| **Trigger** | The Report User requests an urban vs. non-urban population breakdown (`REQ-23` to `REQ-25`). |
| **Main Success Scenario** | 1. The Report User chooses the aggregation level (Continent, Region, or Country).<br>2. The application aggregates total country population and sums associated city populations per geographic grouping.<br>3. The application computes non-urban population (`Total - Urban`) and percentage shares, guarding against division by zero.<br>4. The system formats and displays the breakdown report via UC-08 (Format & Display Report). |
| **Alternative Flow** | **Zero Total Population Territory (e.g., Antarctica):** System safely handles zero population without `ArithmeticException`, reporting `0` and `0.0%`. |
| **Exceptions** | • **Database Query Error:** Logs SQL error and returns empty report list. |

---

### UC-05: Query Total Population by Geographic Scope (`REQ-26` to `REQ-31`)

| Attribute | Specification |
| :--- | :--- |
| **Use Case ID & Name** | UC-05 — Query Total Population by Geographic Scope (`REQ-26` to `REQ-31`) |
| **Primary Actor** | Report User |
| **Goal** | Retrieve the single aggregate population figure for the World, a specific Continent, Region, Country, District, or City. |
| **Preconditions** | 1. Active JDBC connection to the MySQL `world` database. |
| **Postconditions** | The exact total population figure for the requested geographic entity is displayed. |
| **Trigger** | The Report User requests a total population lookup (`REQ-26` through `REQ-31`). |
| **Main Success Scenario** | 1. The Report User specifies the geographic level (World, Continent, Region, Country, District, or City) and target name.<br>2. The system validates the non-empty target name via UC-07.<br>3. The application executes a `SUM(Population)` SQL query over the relevant table.<br>4. The system displays the formatted total population figure via UC-08 (Format & Display Report). |
| **Alternative Flow** | **Null or Blank Geographic Name:** Validation fails immediately via UC-07 and returns a zero/empty result safely. |
| **Exceptions** | • **Database Connection Lost:** Logs SQL error and reports inability to compute population total. |

---

### UC-06: Generate World Language Reports (`REQ-32`)

| Attribute | Specification |
| :--- | :--- |
| **Use Case ID & Name** | UC-06 — Generate World Language Reports (`REQ-32`) |
| **Primary Actor** | Report User |
| **Goal** | Calculate and display the number of speakers and percentage of world population for Chinese, English, Hindi, Spanish, and Arabic ordered from greatest to smallest. |
| **Preconditions** | 1. Active JDBC connection to the MySQL `world` database with populated `country` and `countrylanguage` tables. |
| **Postconditions** | A ranked language report for the five specified world languages with speaker totals and global percentages is displayed. |
| **Trigger** | The Report User requests the World Language Report (`REQ-32`). |
| **Main Success Scenario** | 1. The Report User selects the World Language Report option.<br>2. The application computes total world population from the `country` table.<br>3. The application joins `country` and `countrylanguage` to calculate total speakers (`Population * Percentage / 100`) for Chinese, English, Hindi, Spanish, and Arabic.<br>4. Results are sorted from greatest to smallest speaker count and rendered via UC-08 (Format & Display Report). |
| **Alternative Flow** | None — language set is fixed by `REQ-32` specification. |
| **Exceptions** | • **Database Connection Error:** Logs SQL exception and exits query gracefully. |
