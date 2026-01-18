package services

import (
	"generator/models"
	"math"
	"math/rand"
	"time"

	"github.com/google/uuid"
)

func GenerateOrder() models.Order {

	products := getDummyProducts()
	productsTypes := getProductTypes()
	keys := getKeys(products)
	productsLen := getMaxLength(len(keys))

	orderProducts := make([]models.Product, 0, productsLen)

	for i := 0; i < productsLen; i++ {
		name := keys[i]
		dummyProduct := products[name]

		discountFactor := 0.90 + rand.Float64()*(1.01-0.90)
		unitPrice := math.Round(dummyProduct.Price*discountFactor*100) / 100

		orderProducts = append(orderProducts, models.Product{
			ProductID:   dummyProduct.ID,
			ProductName: name,
			Type:        productsTypes[rand.Intn(len(productsTypes))],
			Quantity:    rand.Intn(5) + 1,
			UnitPrice:   unitPrice,
		})
	}

	return models.Order{
		OrderID:   uuid.New().String(),
		Timestamp: time.Now().UTC().Format("2006-01-02T15:04:05Z"),
		Products:  orderProducts,
	}
}

func getKeys(products map[string]DummyProduct) []string {
	keys := make([]string, 0, len(products))
	for k := range products {
		keys = append(keys, k)
	}

	rand.Shuffle(len(keys), func(i, j int) { keys[i], keys[j] = keys[j], keys[i] })
	return keys
}

func getMaxLength(size int) int {
	requestedLen := rand.Intn(5) + 1
	productsLen := requestedLen
	if productsLen > size {
		productsLen = size
	}
	return productsLen
}

func getProductTypes() []string {
	return []string{"Electronics", "Accessories", "Furniture"}
}
