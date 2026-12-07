package com.riskshield.producer;


import com.riskshield.event.RiskBreachEvent;
import com.riskshield.model.MarketQuote;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RiskEventProducerUnitTest {

    @Mock
    private KafkaTemplate<String, RiskBreachEvent> kafkaTemplate;

    @InjectMocks
    private RiskEventProducer producer;

    @Test
    void shouldSendRiskeeventtoKafka()
    {
        MarketQuote quote =new MarketQuote(
                "AAPL",
                95.00,
                100.00,
                101.00,
                94.00
        );

        CompletableFuture future=CompletableFuture.completedFuture(null);

        when(kafkaTemplate.send(anyString(),anyString(),any(RiskBreachEvent.class))).thenReturn(future);

        RiskBreachEvent event=
                RiskBreachEvent.createEvent(
            quote,
                        -5.0,
                        5000.0,
                        "Test Breach"
        );

        producer.publish(event);

        verify(kafkaTemplate)
                .send("risk-breach-events",
                        "AAPL",
                        event
                );
    }

}
