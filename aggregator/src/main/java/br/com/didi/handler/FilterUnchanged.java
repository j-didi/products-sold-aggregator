package br.com.didi.handler;

import br.com.didi.sink.ProductsSold;
import org.apache.flink.api.common.state.ValueState;
import org.apache.flink.api.common.state.ValueStateDescriptor;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.streaming.api.functions.windowing.ProcessWindowFunction;
import org.apache.flink.streaming.api.windowing.windows.TimeWindow;
import org.apache.flink.util.Collector;

public class FilterUnchanged extends ProcessWindowFunction<ProductsSold, ProductsSold, String, TimeWindow> {

    private transient ValueState<Double> lastEmittedValue;

    @Override
    public void open(Configuration parameters) {
        ValueStateDescriptor<Double> descriptor = new ValueStateDescriptor<>("last-value", Double.class);
        lastEmittedValue = getRuntimeContext().getState(descriptor);
    }

    @Override
    public void process(
            String key,
            Context context,
            Iterable<ProductsSold> elements,
            Collector<ProductsSold> out
    ) throws Exception {

        ProductsSold currentResult = elements.iterator().next();
        Double lastValue = lastEmittedValue.value();

        if (lastValue == null || !lastValue.equals(currentResult.getTotalValue())) {
            lastEmittedValue.update(currentResult.getTotalValue());
            out.collect(currentResult);
        }
    }

    @Override
    public void clear(Context context) {
        lastEmittedValue.clear();
    }
}