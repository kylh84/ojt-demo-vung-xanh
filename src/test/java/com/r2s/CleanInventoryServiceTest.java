package com.r2s;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.r2s.dto.OrderDtos.CustomerProfileResponse;
import com.r2s.service.CleanInventoryService;
import com.r2s.service.CleanInventoryService.CustomerRepository;
import com.r2s.service.CleanInventoryService.ProductRepository;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CleanInventoryServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CleanInventoryService service;

    @Test
    void decreaseStockSafely_WhenOutOfStock_ShouldThrowException() {
        when(productRepository.decreaseStockAtomic(1L, 10)).thenReturn(0);
        assertThrows(IllegalStateException.class, () -> service.decreaseStockSafely(1L, 10));
        verify(productRepository, times(1)).decreaseStockAtomic(1L, 10);
    }

    @Test
    void getCustomersBatch_WhenNotFound_ShouldReturnGuestDto() {
        when(customerRepository.findAllById(Set.of(42L))).thenReturn(List.of());
        List<CustomerProfileResponse> res = service.getCustomersBatch(List.of(42L));
        assertEquals("Guest", res.get(0).fullName());
    }
}
