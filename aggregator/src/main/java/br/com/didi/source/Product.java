package br.com.didi.source;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.apache.flink.shaded.jackson2.com.fasterxml.jackson.annotation.JsonProperty;

@Setter
@Getter
@ToString
@NoArgsConstructor
public class Product {
    @JsonProperty("product_id")
    private String productId;
    @JsonProperty("product_name")
    private String name;
    private String type;
    private int quantity;
    @JsonProperty("unit_price")
    private double unitPrice;
}

