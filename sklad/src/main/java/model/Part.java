package model;

public class Part {
    private Long id;
    private String name;
    private String sku;
    private int quantity;
    private int priceCents;

    public Part() {}

    public Part(Long id, String name, String sku, int quantity, int priceCents) {
        this.id = id;
        this.name = name;
        this.sku = sku;
        this.quantity = quantity;
        this.priceCents = priceCents;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getPriceCents() { return priceCents; }
    public void setPriceCents(int priceCents) { this.priceCents = priceCents; }

    @Override
    public String toString() {
        return "Part{id=" + id +
                ", name='" + name + '\'' +
                ", sku='" + sku + '\'' +
                ", quantity=" + quantity +
                ", price=" + priceCents +
                '}';
    }
}