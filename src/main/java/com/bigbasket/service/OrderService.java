package com.bigbasket.service;

import com.bigbasket.dao.OrderRepository;
import com.bigbasket.modal.Order;
import com.bigbasket.util.OrderRequestDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    @Autowired
    private OrderRepository repo;

    public Order createOrder(
            Integer userId,
            OrderRequestDTO dto){

        Order order = new Order();

        order.setUserId(userId);
        order.setTotalAmount(dto.getTotalAmount());
        order.setStatus("PLACED");

        return repo.save(order);
    }
}

