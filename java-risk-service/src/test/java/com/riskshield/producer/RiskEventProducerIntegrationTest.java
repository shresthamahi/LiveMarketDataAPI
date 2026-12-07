package com.riskshield.producer;

import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;

import com.riskshield.event.RiskBreachEvent;
import com.riskshield.model.MarketQuote;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;

import org.springframework.kafka.test.utils.KafkaTestUtils;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class RiskEventProducerIntegrationTest {

    @Autowired
    private RiskEventProducer producer;

    @Test
    void shouldPublishtoKafka()
    {
        MarketQuote testQuote=new MarketQuote("AAPL",95.00,100.00,100.50,94.80);
        RiskBreachEvent event=RiskBreachEvent.createEvent(
                testQuote,
                -5.00,
                5000.00,
                "Var Limit Breached:Integration test alert"
        );


        Map<String,Object> consumerProps = KafkaTestUtils.consumerProps(
                "localhost:19092",
                "test-consumer-group:"+ UUID.randomUUID(),
                true

        );
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, JacksonJsonDeserializer.class);
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,"earliest");

        consumerProps.put(
                JacksonJsonDeserializer.TRUSTED_PACKAGES,
                "com.riskshield.event"
        );

        consumerProps.put(

                JacksonJsonDeserializer.VALUE_DEFAULT_TYPE,
                RiskBreachEvent.class.getName()
        );



        var consumer=new DefaultKafkaConsumerFactory<String,RiskBreachEvent>(consumerProps).createConsumer();
        consumer.subscribe(java.util.List.of("risk-breach-events"));
        consumer.poll(Duration.ofMillis(500));



        producer.publish(event);

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        var records = KafkaTestUtils.getRecords(consumer, Duration.ofSeconds(10));

        RiskBreachEvent receivedEvent = java.util.stream.StreamSupport
                .stream(records.records("risk-breach-events").spliterator(), false)
                .map(ConsumerRecord::value)
                .filter(e -> e.eventId().equals(event.eventId()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Did not find event with ID: " + event.eventId()));

        assertEquals("AAPL", receivedEvent.symbol());
        assertEquals(event.breachReason(), receivedEvent.breachReason());


    }

}
