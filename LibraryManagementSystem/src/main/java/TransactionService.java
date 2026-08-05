import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Handles issuing and returning books, and fine calculation.
 * This is where the "business logic" of the library lives.
 */
public class TransactionService {

    private static final int LOAN_PERIOD_DAYS = 14;
    private static final double FINE_PER_DAY = 5.0; // rupees per day overdue

    private final BookDAO bookDAO = new BookDAO();

    /** Issue a book to a member if a copy is available. */
    public void issueBook(int bookId, int memberId) {
        String checkSql = "SELECT available_copies FROM books WHERE book_id = ?";
        String insertSql = "INSERT INTO transactions (book_id, member_id, issue_date, due_date) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                check.setInt(1, bookId);
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next() || rs.getInt("available_copies") <= 0) {
                        System.out.println("No copies available for this book.");
                        return;
                    }
                }
            }

            LocalDate issueDate = LocalDate.now();
            LocalDate dueDate = issueDate.plusDays(LOAN_PERIOD_DAYS);

            try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
                insert.setInt(1, bookId);
                insert.setInt(2, memberId);
                insert.setDate(3, Date.valueOf(issueDate));
                insert.setDate(4, Date.valueOf(dueDate));
                insert.executeUpdate();
            }

            bookDAO.updateAvailableCopies(bookId, -1);
            System.out.println("Book issued. Due date: " + dueDate);

        } catch (SQLException e) {
            System.out.println("Error issuing book: " + e.getMessage());
        }
    }

    /** Return a book and calculate any overdue fine. */
    public void returnBook(int txnId) {
        String selectSql = "SELECT book_id, due_date FROM transactions WHERE txn_id = ? AND return_date IS NULL";
        String updateSql = "UPDATE transactions SET return_date = ?, fine_amount = ? WHERE txn_id = ?";

        try (Connection conn = DBConnection.getConnection()) {

            int bookId;
            LocalDate dueDate;

            try (PreparedStatement select = conn.prepareStatement(selectSql)) {
                select.setInt(1, txnId);
                try (ResultSet rs = select.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("No active loan found for that transaction ID.");
                        return;
                    }
                    bookId = rs.getInt("book_id");
                    dueDate = rs.getDate("due_date").toLocalDate();
                }
            }

            LocalDate returnDate = LocalDate.now();
            double fine = calculateFine(dueDate, returnDate);

            try (PreparedStatement update = conn.prepareStatement(updateSql)) {
                update.setDate(1, Date.valueOf(returnDate));
                update.setDouble(2, fine);
                update.setInt(3, txnId);
                update.executeUpdate();
            }

            bookDAO.updateAvailableCopies(bookId, 1);

            if (fine > 0) {
                System.out.printf("Book returned. Overdue fine: Rs. %.2f%n", fine);
            } else {
                System.out.println("Book returned on time. No fine.");
            }

        } catch (SQLException e) {
            System.out.println("Error returning book: " + e.getMessage());
        }
    }

    /** Fine = days overdue x rate per day (0 if returned on/before due date). */
    private double calculateFine(LocalDate dueDate, LocalDate returnDate) {
        long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
        return daysLate > 0 ? daysLate * FINE_PER_DAY : 0.0;
    }

    /** Report of all books currently overdue and not yet returned. */
    public void listOverdueBooks() {
        String sql = "SELECT t.txn_id, b.title, m.name, t.due_date " +
                     "FROM transactions t " +
                     "JOIN books b ON t.book_id = b.book_id " +
                     "JOIN members m ON t.member_id = m.member_id " +
                     "WHERE t.return_date IS NULL AND t.due_date < CURDATE()";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- Overdue Books ---");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("Txn #%d | %s | Borrowed by %s | Due: %s%n",
                        rs.getInt("txn_id"), rs.getString("title"),
                        rs.getString("name"), rs.getDate("due_date"));
            }
            if (!any) System.out.println("No overdue books.");

        } catch (SQLException e) {
            System.out.println("Error fetching overdue books: " + e.getMessage());
        }
    }
}
