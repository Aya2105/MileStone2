/** One customer order. The customer name is confidential (manager only). */
public class Order {
    private final String id;
    private final String customerName;
    private final String perfumeCode;
    private final int bottleCount;
    private String status;

    public Order(String id, String customerName, String perfumeCode, int bottleCount, String status) {
        this.id = id;
        this.customerName = customerName;
        this.perfumeCode = perfumeCode;
        this.bottleCount = bottleCount;
        this.status = status;
    }
    public String getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getPerfumeCode() { return perfumeCode; }
    public int getBottleCount() { return bottleCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}