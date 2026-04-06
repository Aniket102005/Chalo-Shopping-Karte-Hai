package com.aniket.Ecomm.service;

import com.aniket.Ecomm.dto.OrderDTO;
import com.aniket.Ecomm.dto.OrderItemDT0;
import com.aniket.Ecomm.model.OrderItem;
import com.aniket.Ecomm.model.Orders;
import com.aniket.Ecomm.model.Product;
import com.aniket.Ecomm.model.User;
import com.aniket.Ecomm.repo.OrderRepository;
import com.aniket.Ecomm.repo.ProductRepository;
import com.aniket.Ecomm.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    public OrderDTO placeOrder(Long userId, Map<Long, Integer> productQuantities, double totalAmount) {
        User user = userRepository.findById(userId)
                .orElseThrow(()-> new RuntimeException("User not find"));

        Orders order=new Orders();
        order.setUser(user);
        order.setOrderDate(new Date());
        order.setStatus("Pending");
        order.setTotalAmount(totalAmount);

        List<OrderItem> orderItems=new ArrayList<>();
        List<OrderItemDT0> orderItemDT0S = new ArrayList<>();

        for (Map.Entry<Long,Integer> entry:productQuantities.entrySet())
        {
            Product product = productRepository.findById(entry.getKey())
                    .orElseThrow(()->new RuntimeException("Product Not Found"));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(entry.getValue());
            orderItems.add(orderItem);

            orderItemDT0S.add(new OrderItemDT0(product.getName(),product.getPrice(),entry.getValue()));
        }

        order.setOrderItems(orderItems);
        Orders saveOrder = orderRepository.save(order);
        return new OrderDTO(saveOrder.getId(), saveOrder.getTotalAmount(), saveOrder.getStatus(),saveOrder.getOrderDate(),orderItemDT0S);

    }

    public List<OrderDTO> getAllOrders() {
      List<Orders> orders=  orderRepository.findAllOrdersWithUsers();
      return orders.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    private OrderDTO convertToDTO(Orders orders) {
        List<OrderItemDT0> OrderItems = orders.getOrderItems().stream()
                .map(item -> new OrderItemDT0(
                        item.getProduct().getName(),
                        item.getProduct().getPrice(),
                        item.getQuantity())).collect(Collectors.toList());
        return new OrderDTO(
                orders.getId(),
                orders.getTotalAmount(),
                orders.getStatus(),
                orders.getOrderDate(),
                orders.getUser()!=null ? orders.getUser().getName():"Unknown",
                orders.getUser()!=null ? orders.getUser().getEmail():"Unknown",
                OrderItems
        );

    }

    public List<OrderDTO> getOrderByUser(Long userId) {
        Optional<User> userOp = userRepository.findById(userId);
        if (userOp.isEmpty())
        {
          throw new RuntimeException("user not found");
        }
        User user = userOp.get();
        List<Orders> ordersList = orderRepository.findByUser(user);
        return ordersList.stream().map(this::convertToDTO).collect(Collectors.toList());

    }
}
