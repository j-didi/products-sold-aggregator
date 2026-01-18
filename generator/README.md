# Order Generator

## Use Case
This is a simple fake order generator written in Go. It runs every 2 seconds and sends fake order data via HTTP to the `orders-gateway`.
## Build

### For Linux
```
$env:GOOS="linux"; $env:GOARCH="amd64"; go build -ldflags="-s -w" -o ../packages/order-generator main.go;
```

### For Windows
```
$env:GOOS="windows"; $env:GOARCH="amd64"; go build -ldflags="-s -w" -o ../packages/order-generator.exe main.go;
```

## Command Line Parameter
The `gatewayId` parameter is required and is available as an output named `orders_gatewayId` in Terraform.

## Running Example (Windows)
```
../packages/order-generator.exe -gatewayId puvo4arbcd
```