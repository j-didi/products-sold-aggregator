package br.com.didi.handler;

import br.com.didi.sink.ProductsSold;
import br.com.didi.source.Order;
import br.com.didi.source.Product;
import org.apache.flink.api.common.functions.FlatMapFunction;
import org.apache.flink.util.Collector;

import javax.annotation.Nonnull;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class OrderFlatter implements FlatMapFunction<Order, ProductsSold> {

    @Override
    public void flatMap(Order order, Collector<ProductsSold> out) {
        String today = getFormattedTodayDate();

        for (Product product : order.getProducts()) {

            double totalValue = product.getQuantity() * product.getUnitPrice();

            ProductsSold productsSold = new ProductsSold(
                    product.getProductId(),
                    product.getName(),
                    product.getQuantity(),
                    totalValue,
                    today
            );

            out.collect(productsSold);
        }
    }

    @Nonnull
    private static String getFormattedTodayDate() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
    }
}
