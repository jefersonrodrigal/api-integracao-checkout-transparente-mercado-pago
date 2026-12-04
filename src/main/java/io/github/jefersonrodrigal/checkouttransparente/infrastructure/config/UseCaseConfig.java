package io.github.jefersonrodrigal.checkouttransparente.infrastructure.config;

import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OAuthTokenGateway;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.OrderGateway;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.IdentificationTypeGateway;
import io.github.jefersonrodrigal.checkouttransparente.application.port.out.PaymentMethodGateway;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.identificationtypes.ListIdentificationTypesUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.paymentmethods.ListPaymentMethodsUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.auth.CreateOrRefreshTokenUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.AddTransactionsUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.CancelOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.CaptureOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.CreateOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.DeleteTransactionUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.GetOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.ProcessOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.RefundOrderUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.SearchOrdersUseCase;
import io.github.jefersonrodrigal.checkouttransparente.application.usecase.orders.UpdateTransactionUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Liga os casos de uso (Java puro) às implementações das portas. */
@Configuration
public class UseCaseConfig {

    @Bean
    public CreateOrRefreshTokenUseCase createOrRefreshTokenUseCase(OAuthTokenGateway gateway) {
        return new CreateOrRefreshTokenUseCase(gateway);
    }

    @Bean
    public CreateOrderUseCase createOrderUseCase(OrderGateway gateway) {
        return new CreateOrderUseCase(gateway);
    }

    @Bean
    public GetOrderUseCase getOrderUseCase(OrderGateway gateway) {
        return new GetOrderUseCase(gateway);
    }

    @Bean
    public ProcessOrderUseCase processOrderUseCase(OrderGateway gateway) {
        return new ProcessOrderUseCase(gateway);
    }

    @Bean
    public AddTransactionsUseCase addTransactionsUseCase(OrderGateway gateway) {
        return new AddTransactionsUseCase(gateway);
    }

    @Bean
    public UpdateTransactionUseCase updateTransactionUseCase(OrderGateway gateway) {
        return new UpdateTransactionUseCase(gateway);
    }

    @Bean
    public DeleteTransactionUseCase deleteTransactionUseCase(OrderGateway gateway) {
        return new DeleteTransactionUseCase(gateway);
    }

    @Bean
    public CancelOrderUseCase cancelOrderUseCase(OrderGateway gateway) {
        return new CancelOrderUseCase(gateway);
    }

    @Bean
    public CaptureOrderUseCase captureOrderUseCase(OrderGateway gateway) {
        return new CaptureOrderUseCase(gateway);
    }

    @Bean
    public RefundOrderUseCase refundOrderUseCase(OrderGateway gateway) {
        return new RefundOrderUseCase(gateway);
    }

    @Bean
    public SearchOrdersUseCase searchOrdersUseCase(OrderGateway gateway) {
        return new SearchOrdersUseCase(gateway);
    }

    @Bean
    public ListPaymentMethodsUseCase listPaymentMethodsUseCase(PaymentMethodGateway gateway) {
        return new ListPaymentMethodsUseCase(gateway);
    }

    @Bean
    public ListIdentificationTypesUseCase listIdentificationTypesUseCase(IdentificationTypeGateway gateway) {
        return new ListIdentificationTypesUseCase(gateway);
    }
}
