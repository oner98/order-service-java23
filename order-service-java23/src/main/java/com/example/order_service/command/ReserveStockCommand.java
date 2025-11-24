package com.example.order_service.command;

import com.example.order_service.dto.OrderItem;
import java.util.List;

public class ReserveStockCommand {
    private String correlationId;
    private String orderId;
    private List<OrderItem> items;

    public ReserveStockCommand(String correlationId, String orderId, List<OrderItem> items) {
        this.correlationId = correlationId;
        this.orderId = orderId;
        this.items = items;
    }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}
