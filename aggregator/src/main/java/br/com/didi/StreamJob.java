package br.com.didi;

import br.com.didi.handler.Handler;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

public class StreamJob {

    public static void main(String[] args) throws Exception {
        var environment = StreamExecutionEnvironment.getExecutionEnvironment();
        Handler.build(environment);
        environment.execute("Flink Kinesis Products");
    }
}