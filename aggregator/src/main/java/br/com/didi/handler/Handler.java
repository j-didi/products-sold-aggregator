package br.com.didi.handler;

import br.com.didi.sink.ProductsSold;
import br.com.didi.sink.Sink;
import br.com.didi.source.Order;
import br.com.didi.source.Source;
import br.com.didi.source.TypeDetails;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.typeinfo.TypeInformation;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.streaming.api.windowing.assigners.TumblingProcessingTimeWindows;
import org.apache.flink.streaming.api.windowing.triggers.ContinuousProcessingTimeTrigger;

import java.time.Duration;

public class Handler {

    public static void build(StreamExecutionEnvironment environment) {

        DataStream<Order> productsStream = environment.fromSource(
                Source.get(),
                WatermarkStrategy.noWatermarks(),
                "Kinesis source",
                TypeDetails.get()
        );

        DataStream<ProductsSold> flattenedStream = productsStream.flatMap(
                new OrderFlatter(),
                TypeInformation.of(ProductsSold.class)
        );

        DataStream<ProductsSold> aggregatedStream  = flattenedStream
                .keyBy(ProductsSold::getProductId)
                .window(TumblingProcessingTimeWindows.of(Duration.ofDays(1)))
                .trigger(ContinuousProcessingTimeTrigger.of(Duration.ofSeconds(30)))
                .aggregate(new ProductReducer(), new FilterUnchanged());

        aggregatedStream.print();
        aggregatedStream.sinkTo(Sink.get());
    }

}
