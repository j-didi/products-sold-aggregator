# Products Sold Presenter

## About It
This application's business use case is explained in detail in the main README of this repository.

## Technical Details
This lambda receives requests via the `products-sold` **API Gateway** and read data from `products-sold` **DynamoDB table and indexes**. It is written in **Java 17** and uses **Lombok** for simplicity.
The build generates a self-contained artifact named `products-sold-presenter.jar`, located in the `packages` folder at the project root. This artifact is ready to run as a **Lambda**.

## Build
```
./gradlew shadowJar
```