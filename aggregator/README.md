# Products Sold Aggregator

## About It
This application's business use case is explained in detail in the main README of this repository.

## Technical Details
This job uses **Kinesis as the source connector** and **DynamoDB as the sink connector**. It is written in **Java 17** and uses **Lombok** for simplicity.
The build generates a self-contained artifact named `products-aggregator.jar`, located in the `packages` folder at the project root. This artifact is ready to be submitted to **Flink**.

## Build
```
./gradlew shadowJar
```