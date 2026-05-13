# Fix Notes

This fixed version corrects the backend Maven compilation errors.

## What was fixed

1. `RiskResult` and `DecisionResult` were declared as public top-level records inside files with different names.
   Java requires a public top-level class/record to be in a file with the same name.
   They are now package-private records.

2. On newer JDKs such as Java 25, Lombok annotation processing may not run automatically.
   The `pom.xml` now explicitly configures Lombok as an annotation processor through `maven-compiler-plugin`.

## Run backend

```bat
cd backend
mvn clean spring-boot:run
```

## Run frontend

```bat
cd frontend
npm install
npm run dev
```
