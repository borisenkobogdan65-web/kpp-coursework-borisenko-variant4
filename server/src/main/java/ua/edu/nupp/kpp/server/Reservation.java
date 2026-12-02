package ua.edu.nupp.kpp.server;

public class Reservation {

    private Long id;
    private long editionId;
    private long readerId;
    private ReservationState state;
    private int waitingDays;
    private double f1;
    private double f2;
    private double f3;
    private double priorityIndex;

    public Reservation() {
    }

    public Reservation(Long id, long editionId, long readerId,
                       ReservationState state, int waitingDays,
                       double f1, double f2, double f3, double priorityIndex) {
        this.id = id;
        this.editionId = editionId;
        this.readerId = readerId;
        this.state = state;
        this.waitingDays = waitingDays;
        this.f1 = f1;
        this.f2 = f2;
        this.f3 = f3;
        this.priorityIndex = priorityIndex;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getEditionId() { return editionId; }
    public void setEditionId(long editionId) { this.editionId = editionId; }

    public long getReaderId() { return readerId; }
    public void setReaderId(long readerId) { this.readerId = readerId; }

    public ReservationState getState() { return state; }
    public void setState(ReservationState state) { this.state = state; }

    public int getWaitingDays() { return waitingDays; }
    public void setWaitingDays(int waitingDays) { this.waitingDays = waitingDays; }

    public double getF1() { return f1; }
    public void setF1(double f1) { this.f1 = f1; }

    public double getF2() { return f2; }
    public void setF2(double f2) { this.f2 = f2; }

    public double getF3() { return f3; }
    public void setF3(double f3) { this.f3 = f3; }

    public double getPriorityIndex() { return priorityIndex; }
    public void setPriorityIndex(double priorityIndex) { this.priorityIndex = priorityIndex; }
}
