package models

type Order struct {
	OrderID   string    `json:"order_id"`
	Timestamp string    `json:"timestamp"`
	Products  []Product `json:"products"`
}
