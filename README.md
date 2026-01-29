# copilot-workshop

A Spring Boot 4.0 application written in Kotlin for string modulation.

## Features
- Exposes a POST endpoint `/processing` that accepts and returns JSON with the property `modulation-text`.
- Simple service layer for string processing (currently echoes input).

## Running the Application

### Prerequisites
- Java 17+
- Gradle (or use the Gradle wrapper)

### Build and Run

```
gradle bootRun
```

Or with the Gradle wrapper:

```
./gradlew bootRun
```

### Example Request

POST http://localhost:8080/processing

Request body:
```
{
  "modulation-text": "your string here"
}
```

Response body:
```
{
  "modulation-text": "your string here"
}
```
