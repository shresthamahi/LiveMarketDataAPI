package com.riskshield.producer;

import com.riskshield.event.RiskBreachEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;



import java.util.Objects;


@Component
public class RiskEventProducer {

    private static final String TOPIC="risk-breach-events";
    private final KafkaTemplate<String,RiskBreachEvent> kafkaTemplate;


    public RiskEventProducer(KafkaTemplate<String, RiskBreachEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;

    }

    private static final Logger logger= LoggerFactory.getLogger(RiskEventProducer.class);

    public void  publish(RiskBreachEvent event)
    {

            Objects.requireNonNull(event, "Risk break event must not be null");


            kafkaTemplate.send(
                            TOPIC,
                            event.symbol(),
                            event)
                      .whenComplete((result, ex) -> {
                if(ex==null)
                {
                    //System.out.println("Published risk breach event!");
                    logger.info("Published Risk Breach event for [{}] for {} to partition {} offset{}",
                            event.eventId(),
                            event.symbol(),
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset()
                            );
                }
                else
                {
                    logger.error("Failed to publish event [{}] for symbol {}",
                            event.eventId(),event.symbol(),ex);
                }
            });



    }
}

