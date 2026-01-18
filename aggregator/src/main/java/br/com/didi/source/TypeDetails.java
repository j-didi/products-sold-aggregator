package br.com.didi.source;

import org.apache.flink.api.common.typeinfo.TypeInformation;
import org.apache.flink.api.common.typeinfo.Types;

import java.util.Map;

public class TypeDetails {
    public static TypeInformation<Order> get() {
        return Types.POJO(Order.class, Map.of(
                "orderId", Types.STRING,
                "timestamp", Types.STRING,
                "products", Types.LIST(Types.POJO(Product.class))
        ));
    }
}
