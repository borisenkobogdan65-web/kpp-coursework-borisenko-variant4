package ua.edu.nupp.kpp.server;

public class Loan {

    private Long id;
    private long reservationId;
    private String issueDate;
    private String dueDate;

    public Loan() {
    }

    public Loan(Long id, long reservationId, String issueDate, String dueDate) {
        this.id = id;
        this.reservationId = reservationId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getReservationId() { return reservationId; }
    public void setReservationId(long reservationId) { this.reservationId = reservationId; }

    public String getIssueDate() { return issueDate; }
    public void setIssueDate(String issueDate) { this.issueDate = issueDate; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
}
