Workshop Scheduling with OptaPlanner and Spring Boot
This is a Spring Boot application that uses OptaPlanner to find an optimal schedule for workshops, considering participant interests and room availability.

Requirements
Java Development Kit (JDK) 17 or higher

Apache Maven

How to Run
Set up the project: Ensure all the provided Java and CSV files are in their correct locations relative to the pom.xml file.

Place input files: The application expects the following CSV files in the src/main/resources/ directory:

workshops.csv: Defines the workshops to be scheduled.

people.csv: Lists all the people.

unavailabilities.csv: Specifies when people are not available.

interests.csv: Details people's mandatory and optional interests in workshops.

Build the application using Maven:

mvn clean install

Run the Spring Boot application:

mvn spring-boot:run

API Endpoints
GET /schedule/solve: Starts the solving process.

The application will read data from the CSV files, solve the scheduling problem, and save the result to a new file named solution.csv in the src/main/resources/ directory.

The response will be a message confirming that the solving process has started.

The solving process is asynchronous and may take a few seconds to a few minutes depending on the complexity of the problem.
