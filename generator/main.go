package main

import (
	"flag"
	"fmt"
	"generator/services"
	"net/http"
	"os"
	"time"
)

func main() {
	fmt.Println("Starting Order Generator...")
	gatewayId := getGatewayId()
	client := &http.Client{Timeout: 10 * time.Second}

	for {
		order := services.GenerateOrder()
		services.SendOrder(gatewayId, client, order)
		time.Sleep(2 * time.Second)
	}
}

func getGatewayId() string {

	gatewayId := flag.String("gatewayId", "", "The gatewayId (Required)")
	flag.Parse()
	if *gatewayId == "" {
		_, _ = fmt.Fprintf(os.Stderr, "Error: Rhe -gatewayId parameter is required\n")
		flag.Usage()
		os.Exit(1)
	}

	return *gatewayId
}
