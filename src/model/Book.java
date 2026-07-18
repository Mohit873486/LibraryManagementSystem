package model;

public class Book {
  private int id;
  private String title, author, genre;
  private int copies;
  private double price;

  public Book(int id, String title, String author, String genre, int copies, double price) {
    this.id = id;
    this.title = title;
    this.author = author;
    this.genre = genre;
    this.copies = copies;
    this.price = price;
  }

  public int getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getAuthor() {
    return author;
  }

  public String getGenre() {
    return genre;
  }

  public int getCopies() {
    return copies;
  }

  public double getPrice() {
    return price;
  }
}
