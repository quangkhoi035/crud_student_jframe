package view;

import model.Student;
import service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentFrame extends JFrame {
    private StudentService service = new StudentService();
    private JTable table = new JTable();
    private DefaultTableModel tableModel;

    public StudentFrame() {
        setTitle("Student Management System");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(new Color(45, 52, 54));
        JButton btnAdd = new JButton("Add Student");
        btnAdd.setBackground(new Color(9, 132, 227));
        btnAdd.setForeground(Color.WHITE);
        headerPanel.add(btnAdd);
        add(headerPanel, BorderLayout.NORTH);

        // Khởi tạo thông tin bảng
        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Age", "Email", "Address", "Actions"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // cho phép edit cột cuối cùng để bấm nút 2 nút sửa, xóa được
            }
        };
        table.setModel(tableModel);
        table.setRowHeight(40);

        TableActionCell actionCell = new TableActionCell(table,
                this::onEditClick,
                this::onDeleteClick
        );

        table.getColumnModel().getColumn(5).setCellRenderer(actionCell);
        table.getColumnModel().getColumn(5).setCellEditor(actionCell);
        table.getColumnModel().getColumn(5).setMinWidth(150);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Sự kiện nút add (mở popup trống)
        btnAdd.addActionListener(e -> {
            new StudentDialog(this, service, null).setVisible(true);
        });

        loadData();
    }

    private void onEditClick(int row) {
        // Lấy dữ liệu từ model tại dòng row
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String name = tableModel.getValueAt(row, 1).toString();
        int age = Integer.parseInt(tableModel.getValueAt(row, 2).toString());
        String email = tableModel.getValueAt(row, 3).toString();
        String address = tableModel.getValueAt(row, 4).toString();

        Student s = new Student(id, name, age, email, address);

        new StudentDialog(this, service, s).setVisible(true);
    }

    private void onDeleteClick(int row) {
        String id = tableModel.getValueAt(row, 0).toString();
        String name = tableModel.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this, "Xóa nhân viên: " + name + "?");
        if (confirm == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this, service.delete(id));
            loadData();
        }
    }

    public void loadData() {
        tableModel.setRowCount(0);
        List<Student> list = service.getAll();
        for (Student s : list) {
            tableModel.addRow(new Object[]{s.getId(), s.getName(), s.getAge(), s.getEmail(), s.getAddress(), ""});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentFrame().setVisible(true));
    }
}