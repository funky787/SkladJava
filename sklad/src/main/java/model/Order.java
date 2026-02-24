package model;

public class Order {
    private Long id;
    private Long partId;
    private int qty;
    private String customerName;
    private OrderStatus status;
    private String createdAt; // SQLite datetime('now') -> "YYYY-MM-DD HH:MM:SS"

    public Order() {}

    public Order(Long id, Long partId, int qty, String customerName, OrderStatus status, String createdAt) {
        this.id = id;
        this.partId = partId;
        this.qty = qty;
        this.customerName = customerName;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPartId() { return partId; }
    public void setPartId(Long partId) { this.partId = partId; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Order{id=" + id +
                ", partId=" + partId +
                ", qty=" + qty +
                ", customerName='" + customerName + '\'' +
                ", status=" + status +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}