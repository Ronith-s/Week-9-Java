package jdbc;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class jdbcExample {
    static Connection conn;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new jdbcExample().landingPage());
    }

    jdbcExample() {
        try {
            String baseUrl = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC";
            String dbName = "Assigned_Student_RA2411026010508";
            String dbUrl = "jdbc:mysql://localhost:3306/" + dbName + "?useSSL=false&serverTimezone=UTC";
            String user = "root";
            String pass = "We!come123";

            // Load driver and create DB if not exists
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection tmpConn = DriverManager.getConnection(baseUrl, user, pass);
            Statement stmt = tmpConn.createStatement();
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName);
            stmt.close();
            tmpConn.close();

            // Connect to the DB
            conn = DriverManager.getConnection(dbUrl, user, pass);
            stmt = conn.createStatement();
            String createTable = "CREATE TABLE IF NOT EXISTS Patients (" +
                    "patient_id INT PRIMARY KEY, " +
                    "name VARCHAR(50), " +
                    "age INT, " +
                    "doctor_assigned VARCHAR(50))";
            stmt.executeUpdate(createTable);
            stmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void landingPage() {
        JFrame f = new JFrame("Patient Record Management System");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(400, 300);
        f.setLayout(new BorderLayout());

        JLabel title = new JLabel("Patient Record Management System", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 36));
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        f.add(title, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 150, 10, 150));

        String[] options = {"Insert Patient", "Update Patient", "Delete Patient", "View Patients", "Exit"};

        for (String opt : options) {
            JButton btn = new JButton(opt);
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setMaximumSize(new Dimension(400, 60));  
            btn.setPreferredSize(new Dimension(400, 60));
            btn.setFont(new Font("Arial", Font.PLAIN, 12));
            buttonPanel.add(btn);
            buttonPanel.add(Box.createRigidArea(new Dimension(0, 10))); 

            switch (opt) {
                case "Insert Patient" -> btn.addActionListener(e -> insertPage());
                case "Update Patient" -> btn.addActionListener(e -> updatePage());
                case "Delete Patient" -> btn.addActionListener(e -> deletePage());
                case "View Patients" -> btn.addActionListener(e -> viewPage());
                case "Exit" -> btn.addActionListener(e -> System.exit(0));
            }
        }

        f.add(buttonPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }

    void insertPage() {
        JFrame f = new JFrame("Insert Patient");
        f.setSize(350, 250);
        f.setLayout(new GridLayout(5, 2, 8, 8));

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField age = new JTextField();
        JTextField doctor = new JTextField();

        f.add(new JLabel("Patient ID:")); f.add(id);
        f.add(new JLabel("Name:")); f.add(name);
        f.add(new JLabel("Age:")); f.add(age);
        f.add(new JLabel("Doctor Assigned:")); f.add(doctor);

        JButton save = new JButton("Insert");
        save.addActionListener(e -> {
            try {
                PreparedStatement ps = conn.prepareStatement("INSERT INTO Patients VALUES (?, ?, ?, ?)");
                ps.setInt(1, Integer.parseInt(id.getText()));
                ps.setString(2, name.getText());
                ps.setInt(3, Integer.parseInt(age.getText()));
                ps.setString(4, doctor.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(f, "Patient Inserted!");
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        f.add(new JLabel()); f.add(save);
        f.setVisible(true);
    }

    void updatePage() {
        JFrame f = new JFrame("Update Patient");
        f.setSize(350, 250);
        f.setLayout(new GridLayout(5, 2, 8, 8));

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField age = new JTextField();
        JTextField doctor = new JTextField();

        f.add(new JLabel("Patient ID (to update):")); f.add(id);
        f.add(new JLabel("New Name:")); f.add(name);
        f.add(new JLabel("New Age:")); f.add(age);
        f.add(new JLabel("New Doctor:")); f.add(doctor);

        JButton update = new JButton("Update");
        update.addActionListener(e -> {
            try {
                PreparedStatement ps = conn.prepareStatement(
                        "UPDATE Patients SET name=?, age=?, doctor_assigned=? WHERE patient_id=?");
                ps.setString(1, name.getText());
                ps.setInt(2, Integer.parseInt(age.getText()));
                ps.setString(3, doctor.getText());
                ps.setInt(4, Integer.parseInt(id.getText()));
                int r = ps.executeUpdate();
                if(r>0) JOptionPane.showMessageDialog(f, "Patient Updated!");
                else JOptionPane.showMessageDialog(f, "No patient found with that ID");
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        f.add(new JLabel()); f.add(update);
        f.setVisible(true);
    }

    void deletePage() {
        JFrame f = new JFrame("Delete Patient");
        f.setSize(300, 180);
        f.setLayout(new GridLayout(2, 2, 8, 8));

        JTextField id = new JTextField();
        f.add(new JLabel("Patient ID:")); f.add(id);

        JButton delete = new JButton("Delete");
        delete.addActionListener(e -> {
            try {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM Patients WHERE patient_id=?");
                ps.setInt(1, Integer.parseInt(id.getText()));
                int r = ps.executeUpdate();
                if(r>0) JOptionPane.showMessageDialog(f, "Patient Deleted!");
                else JOptionPane.showMessageDialog(f, "No patient found with that ID");
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        f.add(new JLabel()); f.add(delete);
        f.setVisible(true);
    }

    void viewPage() {
        JFrame f = new JFrame("View Patients");
        f.setSize(500, 300);

        String[] cols = {"Patient ID", "Name", "Age", "Doctor"};
        String[][] data = new String[0][];
        try {
            Statement stmt = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            ResultSet rs = stmt.executeQuery("SELECT * FROM Patients");
            rs.last();
            int rows = rs.getRow();
            rs.beforeFirst();
            data = new String[rows][4];
            int i = 0;
            while (rs.next()) {
                data[i][0] = String.valueOf(rs.getInt(1));
                data[i][1] = rs.getString(2);
                data[i][2] = String.valueOf(rs.getInt(3));
                data[i][3] = rs.getString(4);
                i++;
            }
        } catch (Exception e) { e.printStackTrace(); }

        JTable table = new JTable(data, cols);
        f.add(new JScrollPane(table));
        f.setVisible(true);
    }
}
