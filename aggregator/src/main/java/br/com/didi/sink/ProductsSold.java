package br.com.didi.sink;

import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

@DynamoDbBean
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ProductsSold {
    private String productId;
    private String productName;
    private int quantity;
    private double totalValue;
    private String eventDate;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("event_date")
    public String getEventDate() { return eventDate; }

    @DynamoDbSortKey
    @DynamoDbAttribute("product_id")
    public String getProductId() { return productId; }

    @DynamoDbAttribute("product_name")
    public String getProductName() { return productName; }

    @DynamoDbAttribute("quantity")
    public int getQuantity() { return quantity; }

    @DynamoDbAttribute("total_value")
    public double getTotalValue() { return totalValue; }
}
