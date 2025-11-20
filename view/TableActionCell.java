package view;

import javax.swing.*;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.function.Consumer;

public class TableActionCell extends AbstractCellEditor implements TableCellRenderer, TableCellEditor {

    private JPanel panel;
    private JButton btnEdit;
    private JButton btnDelete;

    // Interface callback để báo cho Frame biết nút nào được bấm
    private Consumer<Integer> onEdit;
    private Consumer<Integer> onDelete;
    private JTable table; // Tham chiếu đến bảng để lấy ID

    public TableActionCell(JTable table, Consumer<Integer> onEdit, Consumer<Integer> onDelete) {
        this.table = table;
        this.onEdit = onEdit;
        this.onDelete = onDelete;

        // Vẽ giao diện chứa 2 nút sửa, xóa
        panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        panel.setBackground(Color.WHITE);

        btnEdit = new JButton("Edit");
        btnDelete = new JButton("Delete");

        btnEdit.setBackground(new Color(0, 184, 148));
        btnEdit.setForeground(Color.WHITE);
        btnEdit.setFocusable(false);

        btnDelete.setBackground(new Color(214, 48, 49));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFocusable(false);

        panel.add(btnEdit);
        panel.add(btnDelete);

        // Xử lý sự kiện click
        btnEdit.addActionListener(e -> {
            int row = table.convertRowIndexToModel(table.getEditingRow()); // Lấy dòng đang click
            if (row != -1) {
                stopCellEditing(); // Dừng edit để trả lại trạng thái bình thường
                onEdit.accept(row); // Gọi callback về Frame
            }
        });

        btnDelete.addActionListener(e -> {
            int row = table.convertRowIndexToModel(table.getEditingRow());
            if (row != -1) {
                stopCellEditing();
                onDelete.accept(row);
            }
        });
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        panel.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
        return panel;
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        panel.setBackground(table.getSelectionBackground());
        return panel;
    }

    @Override
    public Object getCellEditorValue() {
        return "";
    }
}