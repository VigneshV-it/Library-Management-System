import java.util.List;
import java.util.Scanner;

/**
 * Console entry point for the Library Management System.
 * Run this after setting up the database with sql/schema.sql
 * and updating the credentials in DBConnection.java.
 */
public class Main {

    private static final Scanner sc = new Scanner(System.in);
    private static final BookDAO bookDAO = new BookDAO();
    private static final MemberDAO memberDAO = new MemberDAO();
    private static final TransactionService txnService = new TransactionService();

    public static void main(String[] args) {
        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1: addBook(); break;
                case 2: viewAllBooks(); break;
                case 3: searchBooks(); break;
                case 4: addMember(); break;
                case 5: viewAllMembers(); break;
                case 6: issueBook(); break;
                case 7: returnBook(); break;
                case 8: txnService.listOverdueBooks(); break;
                case 0: System.out.println("Exiting. Goodbye!"); break;
                default: System.out.println("Invalid choice, try again.");
            }
        } while (choice != 0);

        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
        System.out.println("1. Add Book");
        System.out.println("2. View All Books");
        System.out.println("3. Search Book by Title");
        System.out.println("4. Register Member");
        System.out.println("5. View All Members");
        System.out.println("6. Issue Book");
        System.out.println("7. Return Book");
        System.out.println("8. View Overdue Books");
        System.out.println("0. Exit");
    }

    private static void addBook() {
        System.out.print("Title: ");
        String title = sc.nextLine();
        System.out.print("Author: ");
        String author = sc.nextLine();
        System.out.print("ISBN: ");
        String isbn = sc.nextLine();
        int copies = readInt("Number of copies: ");

        Book book = new Book(0, title, author, isbn, copies, copies);
        bookDAO.addBook(book);
    }

    private static void viewAllBooks() {
        List<Book> books = bookDAO.getAllBooks();
        System.out.println("\n--- All Books ---");
        if (books.isEmpty()) {
            System.out.println("No books found.");
        }
        for (Book b : books) {
            System.out.println(b);
        }
    }

    private static void searchBooks() {
        System.out.print("Enter title keyword: ");
        String keyword = sc.nextLine();
        List<Book> results = bookDAO.searchByTitle(keyword);
        System.out.println("\n--- Search Results ---");
        if (results.isEmpty()) {
            System.out.println("No matching books.");
        }
        for (Book b : results) {
            System.out.println(b);
        }
    }

    private static void addMember() {
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();
        System.out.print("Phone: ");
        String phone = sc.nextLine();

        memberDAO.addMember(new Member(0, name, email, phone));
    }

    private static void viewAllMembers() {
        List<Member> members = memberDAO.getAllMembers();
        System.out.println("\n--- All Members ---");
        if (members.isEmpty()) {
            System.out.println("No members found.");
        }
        for (Member m : members) {
            System.out.println(m);
        }
    }

    private static void issueBook() {
        int bookId = readInt("Book ID to issue: ");
        int memberId = readInt("Member ID: ");
        txnService.issueBook(bookId, memberId);
    }

    private static void returnBook() {
        int txnId = readInt("Transaction ID to return: ");
        txnService.returnBook(txnId);
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            sc.next();
        }
        int value = sc.nextInt();
        sc.nextLine(); // consume leftover newline
        return value;
    }
}
