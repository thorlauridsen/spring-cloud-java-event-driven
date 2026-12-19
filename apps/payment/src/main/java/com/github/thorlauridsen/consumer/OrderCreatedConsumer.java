package com.github.thorlauridsen.consumer;

import com.github.thorlauridsen.event.OrderCreatedEventDto;
import com.github.thorlauridsen.service.PaymentService;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/// Consumer for the [OrderCreatedEventDto].
/// This class will consume the specific event and process it in the [PaymentService].
@Component
public class OrderCreatedConsumer extends BaseEventConsumer<OrderCreatedEventDto> {

    private final PaymentService paymentService;

    /// Constructor for OrderCreatedConsumer.
    ///
    /// @param jsonMapper     FasterXML Jackson [JsonMapper] for serialization/deserialization.
    /// @param paymentService [PaymentService] to process consumed events.
    public OrderCreatedConsumer(
            JsonMapper jsonMapper,
            PaymentService paymentService
    ) {
        super(jsonMapper);
        this.paymentService = paymentService;
    }

    /// Process the event in the [PaymentService].
    /// The event is converted to a model and processed in the [PaymentService].
    ///
    /// @param event [OrderCreatedEventDto] to process.
    @Override
    protected void processEvent(OrderCreatedEventDto event) {
        paymentService.processOrderCreated(event.toModel());
    }

    /// Listen for messages on the SQS queue.
    /// The queue ARN is defined in application.yml.
    ///
    /// @param json The JSON message from the SQS queue as a String.
    @Override
    @SqsListener("${app.queues.order-created}")
    public void listen(String json) {
        super.listen(json);
    }

    /// Get the class of the event that this consumer consumes.
    /// This is used for FasterXML Jackson deserialization.
    ///
    /// @return [OrderCreatedEventDto].
    @Override
    protected Class<OrderCreatedEventDto> getEventClass() {
        return OrderCreatedEventDto.class;
    }
}
