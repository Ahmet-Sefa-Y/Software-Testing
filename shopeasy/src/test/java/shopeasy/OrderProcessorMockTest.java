package shopeasy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Task 5 - Mocks and Stubs (Chapter 6)
 */
@ExtendWith(MockitoExtension.class)
class OrderProcessorMockTest {

    @Mock
    private InventoryService inventoryService;

    @Mock
    private PaymentGateway paymentGateway;

    @InjectMocks
    private OrderProcessor orderProcessor;

    private ShoppingCart cart;
    private Product widget;
    private Product keyboard;

    @BeforeEach
    void setUp() {
        cart = new ShoppingCart();
        widget = new Product("P001", "Widget", 25.0, 100);
        keyboard = new Product("P002", "Keyboard", 40.0, 30);
    }

    /** Happy path: inventory is available and payment succeeds. */
    @Test
    void processWhenInventoryAndPaymentSucceedReturnsOrder() {
        cart.addItem(widget, 2);

        when(inventoryService.isAvailable(widget, 2)).thenReturn(true);
        when(paymentGateway.charge("customer-1", 50.0)).thenReturn(true);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNotNull();
        assertThat(order.getCustomerId()).isEqualTo("customer-1");
        assertThat(order.getTotal()).isEqualTo(50.0);
        assertThat(order.getItems()).hasSize(1);
        verify(inventoryService).isAvailable(widget, 2);
        verify(paymentGateway).charge("customer-1", 50.0);
    }

    /** Inventory failure: payment should not be attempted. */
    @Test
    void processWhenInventoryFailsReturnsNullAndSkipsPayment() {
        cart.addItem(widget, 2);

        when(inventoryService.isAvailable(widget, 2)).thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNull();
        verify(inventoryService).isAvailable(widget, 2);
        verify(paymentGateway, never()).charge(anyString(), anyDouble());
    }

    /** Payment failure: inventory is available but the order is not created. */
    @Test
    void processWhenPaymentFailsReturnsNull() {
        cart.addItem(widget, 2);

        when(inventoryService.isAvailable(widget, 2)).thenReturn(true);
        when(paymentGateway.charge("customer-1", 50.0)).thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNull();
        verify(inventoryService).isAvailable(widget, 2);
        verify(paymentGateway).charge("customer-1", 50.0);
    }

    /** Partial quantity: if any cart line is unavailable, checkout stops. */
    @Test
    void processWhenOneItemIsUnavailableReturnsNullAndSkipsPayment() {
        cart.addItem(widget, 2);
        cart.addItem(keyboard, 1);

        when(inventoryService.isAvailable(widget, 2)).thenReturn(true);
        when(inventoryService.isAvailable(keyboard, 1)).thenReturn(false);

        Order order = orderProcessor.process("customer-1", cart);

        assertThat(order).isNull();
        verify(inventoryService).isAvailable(widget, 2);
        verify(inventoryService).isAvailable(keyboard, 1);
        verify(paymentGateway, never()).charge(anyString(), anyDouble());
    }

    /** Invalid input: an empty cart is rejected before dependencies are used. */
    @Test
    void processWithEmptyCartThrowsException() {
        assertThatThrownBy(() -> orderProcessor.process("customer-1", cart))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("empty");

        verifyNoInteractions(inventoryService, paymentGateway);
    }
}
