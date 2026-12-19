package com.github.thorlauridsen.consumer;

import com.github.thorlauridsen.event.PaymentFailedEventDto;
import com.github.thorlauridsen.service.OrderService;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/// Consumer for the [PaymentFailedEventDto].
/// This class will consume the specific event and process it in the [OrderService].
@Component
@Slf4j
public class PaymentFailedConsumer extends BaseEventConsumer<PaymentFailedEventDto> {

    private final OrderService orderService;

    /// Constructor for PaymentFailedConsumer.
    ///
    /// @param jsonMapper   FasterXML Jackson [JsonMapper] for serialization/deserialization.
    /// @param orderService [OrderService] to process consumed events.
    public PaymentFailedConsumer(
            JsonMapper jsonMapper,
            OrderService orderService
    ) {
        super(jsonMapper);
        this.orderService = orderService;
    }

    /// Process the event in the [OrderService].
    /// The event is converted to a model and processed in the [OrderService].
    ///
    /// @param event [PaymentFailedEventDto] to process.
    @Override
    protected void processEvent(PaymentFailedEventDto event) {
        try {
            orderService.processPaymentFailed(event.toModel());
        } catch (Exception ex) {
            log.error("Failed to process payment failed event: {} {}", event.getEventType(), event.getId(), ex);
        }
    }

    /// Listen for messages on the SQS queue.
    /// The queue ARN is defined in application.yml.
    ///
    /// @param json The JSON message from the SQS queue as a String.
    @Override
    @SqsListener("${app.queues.payment-failed}")
    public void listen(String json) {
        super.listen(json);
    }

    /// Get the class of the event that this consumer consumes.
    /// This is used for FasterXML Jackson deserialization.
    ///
    /// @return [PaymentFailedEventDto].
    @Override
    protected Class<PaymentFailedEventDto> getEventClass() {
        return PaymentFailedEventDto.class;
    }
}
