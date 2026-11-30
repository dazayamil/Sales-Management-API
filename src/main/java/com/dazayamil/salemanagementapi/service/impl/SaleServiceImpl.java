package com.dazayamil.salemanagementapi.service.impl;

import com.dazayamil.salemanagementapi.dto.request.SaleCreateRequestDTO;
import com.dazayamil.salemanagementapi.dto.request.SaleItemRequestDTO;
import com.dazayamil.salemanagementapi.dto.request.SaleUpdateRequestDTO;
import com.dazayamil.salemanagementapi.dto.response.DailyReportResponseDTO;
import com.dazayamil.salemanagementapi.dto.response.PaymentBreakdownDTO;
import com.dazayamil.salemanagementapi.dto.response.SaleDetailResponseDTO;
import com.dazayamil.salemanagementapi.dto.response.SaleResponseDTO;
import com.dazayamil.salemanagementapi.exception.ProductNotFoundException;
import com.dazayamil.salemanagementapi.exception.SaleNotEditableException;
import com.dazayamil.salemanagementapi.exception.SaleNotFoundException;
import com.dazayamil.salemanagementapi.mapper.SaleMapper;
import com.dazayamil.salemanagementapi.model.entity.Product;
import com.dazayamil.salemanagementapi.model.entity.Sale;
import com.dazayamil.salemanagementapi.model.entity.SaleItem;
import com.dazayamil.salemanagementapi.model.entity.User;
import com.dazayamil.salemanagementapi.model.enums.Payment;
import com.dazayamil.salemanagementapi.model.enums.Status;
import com.dazayamil.salemanagementapi.repository.ProductRepository;
import com.dazayamil.salemanagementapi.repository.SaleRepository;
import com.dazayamil.salemanagementapi.repository.UserRepository;
import com.dazayamil.salemanagementapi.service.SaleService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SaleServiceImpl implements SaleService {
    private final SaleRepository saleRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final SaleMapper saleMapper;

    public SaleServiceImpl(SaleRepository saleRepository, UserRepository userRepository, ProductRepository productRepository, SaleMapper saleMapper){
        this.saleRepository = saleRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.saleMapper = saleMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SaleResponseDTO> getAllSales() {
        List<Sale> sales = this.saleRepository.findAll();
        return this.saleMapper.toResponseDTOList(sales);
    }

    @Override
    @Transactional(readOnly = true)
    public SaleDetailResponseDTO getSaleById(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new SaleNotFoundException(id));
        return this.saleMapper.toDetailDTO(sale);
    }

    private List<SaleItem> buildSaleItems(Sale sale, List<SaleItemRequestDTO> itemsDTO){
        List<SaleItem> items = new ArrayList<>();

        for (SaleItemRequestDTO itemDTO : itemsDTO){
            Product product = productRepository
                    .findByIdAndActiveTrue(itemDTO.productId())
                    .orElseThrow( () -> new ProductNotFoundException(itemDTO.productId()));

            BigDecimal finalPrice = itemDTO.priceAtMoment();
            if(finalPrice == null){
                finalPrice = product.getPrice();
            }

            SaleItem item = new SaleItem();
            item.setSale(sale);
            item.setProduct(product);
            item.setQuantity(itemDTO.quantity());
            item.setProductSize(itemDTO.productSize());
            item.setPriceAtMoment(finalPrice);
            items.add(item);
        }
        return items;
    }

    private BigDecimal calculateTotal(List<SaleItem> items){
        return items.stream()
                .map(item -> item.getPriceAtMoment().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    @Transactional
    public SaleDetailResponseDTO createSale(SaleCreateRequestDTO request) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new UsernameNotFoundException(currentUsername));

        Sale sale = new Sale();
        sale.setUser(user);
        sale.setCreatedAt(LocalDateTime.now());
        sale.setPaymentMethod(request.paymentMethod());
        sale.setStatus(Status.COMPLETED);

        List<SaleItem> items = buildSaleItems(sale, request.items());
        BigDecimal total = calculateTotal(items);

        sale.setItems(items);
        sale.setTotalAmount(total);
        Sale savedSale = saleRepository.save(sale);
        return this.saleMapper.toDetailDTO(savedSale);
    }

    private Sale findEditableSale(Long id) {
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new SaleNotFoundException(id));      // 404
        if (sale.getStatus() != Status.COMPLETED) {
            throw new SaleNotEditableException();                       // 409
        }
        return sale;
    }

    @Override
    @Transactional
    public SaleDetailResponseDTO updateSaleById(Long id, SaleUpdateRequestDTO request) {
        Sale sale = findEditableSale(id);
        //1. Primero contruir y validar los items nuevos (si falla, nose tocó nada)
        List<SaleItem> newItems = buildSaleItems(sale, request.items());

        //2. Recién ahora modificar la venta
        sale.setPaymentMethod(request.paymentMethod());
        sale.getItems().clear(); // hibernate marca los viejos por borrar
        sale.getItems().addAll(newItems);  // misma lista, contenido nuevo
        sale.setTotalAmount(calculateTotal(newItems));

        Sale savedSale = saleRepository.save(sale);
        return saleMapper.toDetailDTO(savedSale);
    }

    @Override
    @Transactional
    public SaleDetailResponseDTO cancelSale(Long id) {
        Sale sale = findEditableSale(id);
        sale.setStatus(Status.CANCELED);
        return saleMapper.toDetailDTO(saleRepository.save(sale));
    }

    private List<PaymentBreakdownDTO> buildPaymentBreakdown(List<Sale> sales) {

        Map<Payment, List<Sale>> salesByPaymentMethod = sales.stream()
                .collect(Collectors.groupingBy(sale -> sale.getPaymentMethod()));

        return salesByPaymentMethod.entrySet().stream()
                .map(entry -> mapToPaymentBreakdown(entry))
                .collect(Collectors.toList());
    }

    private PaymentBreakdownDTO mapToPaymentBreakdown(Map.Entry<Payment, List<Sale>> entry) {

        Payment paymentMethod = entry.getKey();
        List<Sale> salesGroup = entry.getValue();

        BigDecimal totalAmount = salesGroup.stream()
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new PaymentBreakdownDTO(
                paymentMethod,
                salesGroup.size(),
                totalAmount
        );
    }

    @Override
    @Transactional(readOnly = true)
    public DailyReportResponseDTO getDailyReport(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);

        List<Sale> sales = saleRepository.findByCreatedAtBetweenAndStatus(start, end, Status.COMPLETED);

        BigDecimal totalRevenue = sales.stream()
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<PaymentBreakdownDTO> breakdown = buildPaymentBreakdown(sales);

        return new DailyReportResponseDTO(
                date,
                sales.size(),
                totalRevenue,
                breakdown
        );
    }
}
