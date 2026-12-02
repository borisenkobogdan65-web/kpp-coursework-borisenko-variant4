package ua.edu.nupp.kpp.server;

public class Reader {

    private Long id;
    private String cardNumber;
    private String fullName;
    private String email;

    public Reader() {
    }

    public Reader(Long id, String cardNumber, String fullName, String email) {
        this.id = id;
        this.cardNumber = cardNumber;
        this.fullName = fullName;
        this.email = email;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
