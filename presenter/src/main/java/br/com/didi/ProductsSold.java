package br.com.didi;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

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

    @JsonProperty("event_date")
    @DynamoDbPartitionKey
    @DynamoDbAttribute("event_date")
    @DynamoDbSecondaryPartitionKey(indexNames = {"GSI_Ranking_Value", "GSI_Ranking_Quantity"})
    @DynamoDbSecondarySortKey(indexNames = "GSI_Product_History")
    public String getEventDate() { return eventDate; }

    @JsonProperty("product_id")
    @DynamoDbSortKey
    @DynamoDbAttribute("product_id")
    @DynamoDbSecondaryPartitionKey(indexNames = {
            "GSI_Product_History",
            "GSI_History_By_Value",
            "GSI_History_By_Quantity"
    })
    public String getProductId() { return productId; }

    @JsonProperty("total_value")
    @DynamoDbAttribute("total_value")
    @DynamoDbSecondarySortKey(indexNames = {"GSI_Ranking_Value", "GSI_History_By_Value"})
    public double getTotalValue() { return totalValue; }

    @JsonProperty("quantity")
    @DynamoDbAttribute("quantity")
    @DynamoDbSecondarySortKey(indexNames = {"GSI_Ranking_Quantity", "GSI_History_By_Quantity"})
    public int getQuantity() { return quantity; }

    @JsonProperty("product_name")
    @DynamoDbAttribute("product_name")
    public String getProductName() { return productName; }
}
