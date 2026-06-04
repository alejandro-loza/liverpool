package com.liverpool.orders.order.infrastructure.persistence;

import com.liverpool.orders.order.domain.model.Order;
import com.liverpool.orders.order.domain.port.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.core.query.TextQuery;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class MongoOrderRepositoryAdapter implements OrderRepository {

    private final SpringDataOrderRepository repository;
    private final MongoTemplate mongoTemplate;

    @Override
    public Order save(Order order) {
        return repository.save(OrderDocument.fromDomain(order)).toDomain();
    }

    @Override
    public Optional<Order> findById(String id) {
        return repository.findById(id).map(OrderDocument::toDomain);
    }

    @Override
    public Page<Order> searchByProductName(String productName, Pageable pageable) {
        TextCriteria criteria = TextCriteria.forDefaultLanguage().matching(productName);

        long count = mongoTemplate.count(TextQuery.queryText(criteria), OrderDocument.class);

        Query pageQuery = TextQuery.queryText(criteria).sortByScore().with(pageable);
        List<Order> results = mongoTemplate.find(pageQuery, OrderDocument.class)
                .stream()
                .map(OrderDocument::toDomain)
                .toList();

        return new PageImpl<>(results, pageable, count);
    }
}
