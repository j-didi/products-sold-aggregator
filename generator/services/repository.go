package services

type DummyProduct struct {
	ID    string
	Price float64
}

func getDummyProducts() map[string]DummyProduct {
	return map[string]DummyProduct{
		"Laptop":          {ID: "550e8400-e29b-41d4-a716-446655440001", Price: 1200.00},
		"Mouse":           {ID: "550e8400-e29b-41d4-a716-446655440002", Price: 25.50},
		"Keyboard":        {ID: "550e8400-e29b-41d4-a716-446655440003", Price: 45.00},
		"Monitor":         {ID: "550e8400-e29b-41d4-a716-446655440004", Price: 300.00},
		"Headset":         {ID: "550e8400-e29b-41d4-a716-446655440005", Price: 80.00},
		"Webcam":          {ID: "550e8400-e29b-41d4-a716-446655440006", Price: 65.00},
		"USB-C Cable":     {ID: "550e8400-e29b-41d4-a716-446655440007", Price: 15.00},
		"Desk Pad":        {ID: "550e8400-e29b-41d4-a716-446655440008", Price: 20.00},
		"Chair":           {ID: "550e8400-e29b-41d4-a716-446655440009", Price: 250.00},
		"Docking Station": {ID: "550e8400-e29b-41d4-a716-446655440010", Price: 150.00},
	}
}
