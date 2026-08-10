import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CustomerQueryDemo {

    private static final String DB_URL = "jdbc:postgresql://localhost:5432/rikkei_erp_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "your_password"; // Thay đổi mật khẩu thực tế của bạn

    public static void main(String[] args) {
        String sql = "SELECT * FROM customers WHERE loyalty_points >= 500 ORDER BY loyalty_points DESC";
        List<Customer> vipCustomers = new ArrayList<>();

        // Sử dụng try-with-resources để tự động đóng Connection, Statement và ResultSet an toàn
        try (Connection connection = DriverManager.getConnection(DB_URL, USER, PASSWORD);
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            // Duyệt qua từng dòng dữ liệu bằng con trỏ resultSet.next()
            while (resultSet.next()) {
                int id = resultSet.getInt("customer_id");
                String name = resultSet.getString("full_name");
                String email = resultSet.getString("email");
                int points = resultSet.getInt("loyalty_points");
                boolean status = resultSet.getBoolean("is_active");

                // Khởi tạo đối tượng Customer và thêm vào danh sách
                Customer customer = new Customer(id, name, email, points, status);
                vipCustomers.add(customer);
            }

            // Hiển thị kết quả dạng bảng báo cáo định dạng đẹp mắt
            printReport(vipCustomers);

        } catch (SQLException e) {
            System.err.println("Lỗi truy vấn dữ liệu cơ sở dữ liệu!");
            System.err.println("Mã lỗi (SQLState): " + e.getSQLState());
            System.err.println("Chi tiết thông báo: " + e.getMessage());
        }
    }

    // Phương thức in báo cáo theo chuẩn định dạng bảng (Không sử dụng toán tử 3 ngôi)
    private static void printReport(List<Customer> customers) {
        System.out.println("=======================================================================================");
        System.out.println("        DANH SÁCH KHÁCH HÀNG VIP (ĐIỂM TÍCH LŨY >= 500) - RIKKEI STORE");
        System.out.println("=======================================================================================");
        System.out.printf("%-5s | %-25s | %-30s | %-10s | %-10s%n", "ID", "HỌ VÀ TÊN", "EMAIL", "ĐIỂM", "TRẠNG THÁI");
        System.out.println("---------------------------------------------------------------------------------------");

        for (Customer c : customers) {
            String statusText;
            if (c.isActive()) {
                statusText = "Hoạt động";
            } else {
                statusText = "Khóa";
            }

            System.out.printf("%-5d | %-25s | %-30s | %-10d | %-10s%n",
                    c.getCustomerId(),
                    c.getFullName(),
                    c.getEmail(),
                    c.getLoyaltyPoints(),
                    statusText);
        }

        System.out.println("=======================================================================================");
        System.out.println("Tổng số khách hàng VIP trong danh sách: " + customers.size());
        System.out.println("=======================================================================================");
    }
}