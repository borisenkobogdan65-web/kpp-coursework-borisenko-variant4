package ua.edu.nupp.kpp.server;

public class Edition {

    private Long id;
    private String title;
    private String author;
    private int publicationYear;
    private int totalCopies;
    private int availableCopies;
    private double demandScore;

    public Edition() {
    }

    public Edition(Long id, String title, String author, int publicationYear,
                   int totalCopies, int availableCopies, double demandScore) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.demandScore = demandScore;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public int getPublicationYear() { return publicationYear; }
    public void setPublicationYear(int publicationYear) { this.publicationYear = publicationYear; }

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public double getDemandScore() { return demandScore; }
    public void setDemandScore(double demandScore) { this.demandScore = demandScore; }
}
