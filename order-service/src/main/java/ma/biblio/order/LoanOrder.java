package ma.biblio.order;

import jakarta.persistence.*;

@Entity
public class LoanOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long bookId;
    private String member;
    private double amount;
    private String status;
    private String detail;

    protected LoanOrder() {
    }

    public LoanOrder(Long bookId, String member, double amount) {
        this.bookId = bookId;
        this.member = member;
        this.amount = amount;
        this.status = "PENDING";
    }

    public void finish(String status, String detail) {
        this.status = status;
        this.detail = detail;
    }

    public Long getId() {
        return id;
    }

    public Long getBookId() {
        return bookId;
    }

    public String getMember() {
        return member;
    }

    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getDetail() {
        return detail;
    }
}