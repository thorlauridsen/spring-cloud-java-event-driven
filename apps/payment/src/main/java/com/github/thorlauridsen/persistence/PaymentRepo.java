package com.github.thorlauridsen.persistence;

import com.github.thorlauridsen.model.Payment;
import com.github.thorlauridsen.model.PaymentCreate;
import com.github.thorlauridsen.model.repository.IPaymentRepo;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.val;
import org.springframework.stereotype.Repository;

/// Payment event repository class.
///
/// This class implements the [IPaymentRepo] interface.
/// It is responsible for interacting with the payment table in the database.
/// A service class can use this to easily interact with the database
/// without needing to know about the database entity [PaymentEntity].
///
/// It is annotated with [Repository] to allow Spring to
/// automatically detect it as a bean and inject it where needed.
@Repository
@RequiredArgsConstructor
public class PaymentRepo implements IPaymentRepo {

    private final PaymentJpaRepo jpaRepo;

    /// Save a payment in the database.
    /// This will create a new [PaymentEntity] and save it to the database.
    ///
    /// @param payment [PaymentCreate] object for creating a payment.
    /// @return [Payment] model class.
    @Override
    public Payment save(PaymentCreate payment) {
        val entity = new PaymentEntity(
                payment.orderId(),
                payment.status(),
                payment.amount()
        );
        val saved = jpaRepo.save(entity);
        return saved.toModel();
    }

    /// Find a payment by order id.
    ///
    /// @param orderId UUID of the order related to the payment.
    /// @return [Optional] of [Payment].
    @Override
    public Optional<Payment> findByOrderId(UUID orderId) {
        val found = jpaRepo.findByOrderId(orderId);
        return found.map(PaymentEntity::toModel);
    }
}
