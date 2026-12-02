package com.r2s.service;

import com.r2s.dto.OrderDtos.CustomerProfileResponse;
import com.r2s.entity.Customer;
import com.r2s.util.KycMaskingLogger;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CleanInventoryService {

    public interface CustomerRepository {
        Optional<Customer> findById(Long id);
        List<Customer> findAllById(Set<Long> ids);
    }

    public interface ProductRepository {
        int decreaseStockAtomic(Long productId, int quantity);
    }

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public CleanInventoryService(
            CustomerRepository customerRepository,
            ProductRepository productRepository) {
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerProfileResponse> getCustomersBatch(List<Long> customerIds) {
        Set<Long> uniqueIds = Set.copyOf(customerIds);
        Map<Long, Customer> byId = customerRepository.findAllById(uniqueIds).stream()
                .collect(Collectors.toMap(Customer::getId, Function.identity()));

        return customerIds.stream()
                .map(id -> {
                    Customer c = byId.get(id);
                    return c != null
                            ? new CustomerProfileResponse(
                                    c.getId(),
                                    c.getFullName(),
                                    KycMaskingLogger.maskPhone(c.getPhoneNumber()))
                            : new CustomerProfileResponse(id, "Guest", "***");
                })
                .toList();
    }

    @Transactional
    public void decreaseStockSafely(Long productId, int quantity) {
        int rows = productRepository.decreaseStockAtomic(productId, quantity);
        if (rows == 0) {
            throw new IllegalStateException("Insufficient stock for product " + productId);
        }
    }
}
