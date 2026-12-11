package com.buxi.tyremart.dto;

import com.buxi.tyremart.entity.Order;
import com.buxi.tyremart.entity.OrderItem;

import java.util.List;

public record OrderView(Order order, List<OrderItem> items) {
}
