package br.com.didi.handler;

import br.com.didi.sink.ProductsSold;
import org.apache.flink.api.common.functions.AggregateFunction;

public class ProductReducer implements AggregateFunction<ProductsSold, ProductsSold, ProductsSold> {

    @Override
    public ProductsSold createAccumulator() {
        return new ProductsSold(null, null, 0, 0.0, null);
    }

    @Override
    public ProductsSold add(ProductsSold value, ProductsSold acc) {
        acc.setEventDate(value.getEventDate());
        acc.setProductId(value.getProductId());
        acc.setProductName(value.getProductName());
        acc.setQuantity(acc.getQuantity() + value.getQuantity());
        acc.setTotalValue(acc.getTotalValue() + value.getTotalValue());
        return acc;
    }

    @Override
    public ProductsSold getResult(ProductsSold productsSold) {
        return productsSold;
    }

    @Override public ProductsSold merge(ProductsSold p1, ProductsSold p2) {
        return p1;
    }
}