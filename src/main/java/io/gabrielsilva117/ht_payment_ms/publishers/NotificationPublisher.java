package io.gabrielsilva117.ht_payment_ms.publishers;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.gabrielsilva117.ht_payment_ms.config.MQConfig;
import io.gabrielsilva117.ht_payment_ms.dto.NotificationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationPublisher {
    private final RabbitTemplate rabbitTemplate;

    // Sends the DTO directly - RabbitTemplate's Jackson2JsonMessageConverter (see MQConfig)
    // serializes it to JSON on the wire. Pre-serializing to a String here and sending that
    // would make the converter JSON-encode the String itself (wrapping it in quotes), double
    // encoding the payload and breaking the consumer's EmailDTO deserialization.
    // `throws JsonProcessingException` kept on the signature even though nothing here throws
    // it anymore, so existing callers' catch blocks still compile unchanged.
    public void publishNotification(NotificationDTO notificationDTO) throws JsonProcessingException {
        rabbitTemplate.convertAndSend(
                MQConfig.NOTIFICATION_EXCHANGE,
                "email.create",
                notificationDTO
        );
    }
}
