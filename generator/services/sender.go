package services

import (
	"bytes"
	"encoding/json"
	"fmt"
	"generator/models"
	"log"
	"net/http"
	"time"
)

func SendOrder(
	gatewayId string,
	client *http.Client,
	order models.Order,
) {

	orderJson, err := json.Marshal(order)
	if err != nil {
		log.Printf("Error marshaling JSON: %v", err)
		return
	}

	resp, err := client.Post(
		fmt.Sprintf("http://localhost:4566/restapis/%s/prod/_user_request_/orders", gatewayId),
		"application/json",
		bytes.NewBuffer(orderJson),
	)

	if err != nil {
		log.Printf("[%s] POST Error: %v", time.Now().Format("15:04:05"), err)
		return
	}

	defer resp.Body.Close()

	if resp.StatusCode >= 200 && resp.StatusCode < 300 {
		fmt.Printf("[%s] >>> SENT ORDER: %s (Status: %d)\n", time.Now().Format("15:04:05"), order.OrderID, resp.StatusCode)
		fmt.Printf("    %s\n", string(orderJson))
	} else {
		log.Printf("[%s] Server returned error: %d", time.Now().Format("15:04:05"), resp.StatusCode)
	}
}
