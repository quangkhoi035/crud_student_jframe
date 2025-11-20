package view;

import model.Student;
import service.StudentService;

import javax.swing.*;
import java.awt.*;

public class StudentDialog extends JDialog {
    private StudentService service;
    private StudentFrame parentFrame;
    private Student existingStudent; // Nếu null = Thêm mới, Nếu có = Update

    private JTextField tfName = new JTextField();
    private JTextField tfAge = new JTextField();
    private JTextField tfEmail = new JTextField();
    private JTextField tfAddress = new JTextField();
    private JButton btnSave = new JButton("Save");
    private JButton btnCancel = new JButton("Cancel");

    public StudentDialog(StudentFrame parent, StudentService service, Student student) {
        super(parent, true); // true = Modal (chặn không cho bấm ra ngoài khi đang mở)
        this.parentFrame = parent;
        this.service = service;
        this.existingStudent = student;

        // Setup giao diện Popup
        setTitle(student == null ? "Add New Student" : "Update Student");
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // Form nhập liệu
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 20));
        form.add(new JLabel("Name:")); form.add(tfName);
        form.add(new JLabel("Age:")); form.add(tfAge);
        form.add(new JLabel("Email:")); form.add(tfEmail);
        form.add(new JLabel("Address:")); form.add(tfAddress);

        // Panel nút bấm
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnSave);
        buttons.add(btnCancel);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        // Nếu là chế độ Update, điền dữ liệu cũ vào ô
        if (student != null) {
            tfName.setText(student.getName());
            tfAge.setText(String.valueOf(student.getAge()));
            tfEmail.setText(student.getEmail());
            tfAddress.setText(student.getAddress());
        }

        // Xử lý sự kiện nút save, cancel
        btnSave.addActionListener(e -> saveStudent());
        btnCancel.addActionListener(e -> dispose());
    }

    private void saveStudent() {
        String name = tfName.getText();
        String age = tfAge.getText();
        String email = tfEmail.getText();
        String address = tfAddress.getText();

        String msg;
        if (existingStudent == null) {
            msg = service.add(name, age, email, address);
        } else {
            msg = service.update(String.valueOf(existingStudent.getId()), name, age, email, address);
        }

        if (msg.contains("thành công")) {
            JOptionPane.showMessageDialog(this, msg);
            dispose();
            parentFrame.loadData(); // Gọi hàm load lại bảng ở màn hình cha
        } else {
            JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}