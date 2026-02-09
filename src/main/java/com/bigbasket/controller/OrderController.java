package com.bigbasket.controller;

import com.bigbasket.modal.Order;
import com.bigbasket.security.SecurityUtil;
import com.bigbasket.service.OrderService;
import com.bigbasket.util.OrderRequestDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private SecurityUtil securityUtil;

    @PostMapping("/checkout")
    public ResponseEntity<Order> checkout(
            @RequestBody OrderRequestDTO dto,
            HttpServletRequest request){

        Integer userId =
                securityUtil.getUserIdFromRequest(request);

        Order order =
                orderService.createOrder(userId,dto);

        return ResponseEntity.ok(order);
    }
}

