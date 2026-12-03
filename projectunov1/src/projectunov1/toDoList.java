package projectunov1;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class toDoList extends JFrame {

    private static final long serialVersionUID = 1L;

    private JPanel contentPane;
    private JTextField taskInputField;
    private DefaultListModel<Tasks> taskListModel;
    private JList<Tasks> taskList;
    private int currentUserId;
    private Map<Integer, String> userNames = new HashMap<>();

    public toDoList() {
        this(0);
    }

    public toDoList(int userId) {
        this.currentUserId = userId;
        initialize();
    }

    // Helper to fetch and cache usernames so we don't query SQLite on every UI repaint
    private String resolveUsername(int userId) {
        return userNames.computeIfAbsent(userId, DatabaseConnection::getUsernameById);
    }

    // Loads/reloads tasks and sorts them by priority descending (High -> Medium -> Low -> None)
    private void refreshTaskList() {
        try {
            List<Tasks> tasks = DatabaseConnection.getTasks(currentUserId);
            tasks.sort(Comparator.comparingInt(Tasks::getPriority).reversed());

            taskListModel.clear();
            for (Tasks task : tasks) {
                taskListModel.addElement(task);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load saved tasks: " + ex.getMessage(),
                "Load error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    private void showConfettiOverlay(int durationMs) {
        javax.swing.ImageIcon confettiIcon = new javax.swing.ImageIcon("videos/confetti.gif");
        javax.swing.JLabel gifLabel = new javax.swing.JLabel(confettiIcon);

        javax.swing.JWindow overlay = new javax.swing.JWindow(this);
        overlay.setBackground(new Color(0, 0, 0, 0)); // Transparent background if your GIF has transparency
        overlay.getContentPane().add(gifLabel);
        overlay.pack();
        overlay.setLocationRelativeTo(this); // Center over the To-Do List window
        overlay.setVisible(true);

        javax.swing.Timer timer = new javax.swing.Timer(durationMs, e -> overlay.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    private void initialize() {
        String currentUsername = resolveUsername(currentUserId);

        setTitle("My To-Do List (" + currentUsername + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 350, 500);

        contentPane = new JPanel();
        contentPane.setBackground(new Color(33, 33, 33));
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // Title header
        JTextField lblTitle = new JTextField();
        lblTitle.setText("YOUR TO-DO LIST (" + currentUsername.toUpperCase() + ")");
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblTitle.setColumns(10);
        lblTitle.setBackground(new Color(33, 33, 33));
        lblTitle.setBounds(50, 20, 240, 20);
        lblTitle.setEditable(false);
        contentPane.add(lblTitle);

        // Scroll pane and task list
        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        taskList.setCellRenderer((list, task, index, isSelected, cellHasFocus) -> {
            DefaultListCellRenderer renderer = new DefaultListCellRenderer();
            String[] priorities = {"None", "Low", "Medium", "High"};
            int priorityIndex = task.getPriority();
            String assignedName = resolveUsername(task.getAssignedTo());

            String text = task.toString()
                    + " | Assigned to " + assignedName
                    + " | " + priorities[priorityIndex]
                    + (task.getDueDate() == null
                            ? ""
                            : " | Due " + task.getDueDate()
                    );

            return renderer.getListCellRendererComponent(
                list,
                text,
                index,
                isSelected,
                cellHasFocus
            );
        });
        taskList.setBackground(new Color(45, 45, 45));
        taskList.setForeground(Color.WHITE);
        taskList.setFont(new Font("Tahoma", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(taskList);
        scrollPane.setBounds(30, 60, 275, 280);
        contentPane.add(scrollPane);

        // Text field to enter new task
        taskInputField = new JTextField();
        taskInputField.setBounds(30, 360, 275, 25);
        contentPane.add(taskInputField);
        taskInputField.setColumns(10);

        // Edit button
        JButton btnEditTask = new JButton("Edit Selected");
        btnEditTask.setFont(new Font("Tahoma", Font.BOLD, 10));
        btnEditTask.setBounds(30, 435, 130, 25);
        contentPane.add(btnEditTask);

        // Add task button
        JButton btnAddTask = new JButton("Add Task");
        btnAddTask.setFont(new Font("Tahoma", Font.BOLD, 10));
        btnAddTask.setBounds(30, 400, 130, 25);
        contentPane.add(btnAddTask);

        // Delete selected task button
        JButton btnDeleteTask = new JButton("Delete Selected");
        btnDeleteTask.setFont(new Font("Tahoma", Font.BOLD, 10));
        btnDeleteTask.setBounds(175, 400, 130, 25);
        contentPane.add(btnDeleteTask);

     // Motivation button (secret sshhhhhh)
        JButton btnMotivation = new JButton("MOTIVATION");
        btnMotivation.setFont(new Font("Tahoma", Font.BOLD, 10));
        btnMotivation.setBounds(175, 435, 130, 25);
        contentPane.add(btnMotivation);
        
        // Button listeners
        
        btnMotivation.addActionListener(e -> showMotivationOverlay(3000)); // Displays for 3 seconds
        
        btnEditTask.addActionListener(e -> {
            Tasks selectedTask = taskList.getSelectedValue();
            if (selectedTask == null) {
                JOptionPane.showMessageDialog(
                    contentPane,
                    "Please select a task to edit.",
                    "No Task Selected",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            try {
                Tasks updatedTask = DatabaseConnection.getTask(selectedTask.getId(), currentUserId);
                if (updatedTask == null) {
                    JOptionPane.showMessageDialog(this, "Task is unavailable");
                    return;
                }
                Tasks saved = TaskCreationDialog.showEditDialog(this, currentUserId, updatedTask);
                if (saved != null) {
                    refreshTaskList(); // Sorts based on priority and updates the list
                }
            } catch (java.sql.SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not load the task: " + ex.getMessage());
            }
        });

        btnAddTask.addActionListener(e -> {
            Tasks created = TaskCreationDialog.showDialog(
                this,
                currentUserId,
                taskInputField.getText()
            );

            if (created != null) {
                taskInputField.setText("");
                refreshTaskList(); // Re-sort so the new task lands in its priority spot
            }
        });

        taskInputField.addActionListener(e -> btnAddTask.doClick());

        btnDeleteTask.addActionListener(e -> {
            Tasks selectedTask = taskList.getSelectedValue();

            if (selectedTask == null) {
                return;
            }

            boolean deleted = DatabaseConnection.deleteTask(
                selectedTask.getId(),
                currentUserId
            );

            if (deleted) {
                taskListModel.removeElement(selectedTask);
                showConfettiOverlay(2000);
            } else {
                JOptionPane.showMessageDialog(
                    contentPane,
                    "Could not delete task. Only its creator can delete it."
                );
            }
        });

        refreshTaskList();
        setVisible(true);
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                toDoList frame = new toDoList(1);
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    
    private void showMotivationOverlay(int durationMs) {
        javax.swing.ImageIcon catIcon = new javax.swing.ImageIcon("videos/cat.gif");
        javax.swing.ImageIcon confettiIcon = new javax.swing.ImageIcon("videos/confetti.gif");

        int width = Math.max(catIcon.getIconWidth(), confettiIcon.getIconWidth());
        int height = Math.max(catIcon.getIconHeight(), confettiIcon.getIconHeight());

        // Fallback size if either file isn't found
        if (width <= 0) width = 250;
        if (height <= 0) height = 250;

        javax.swing.JLayeredPane layeredPane = new javax.swing.JLayeredPane();
        layeredPane.setPreferredSize(new java.awt.Dimension(width, height));

        // Bottom layer: cat.gif
        javax.swing.JLabel catLabel = new javax.swing.JLabel(catIcon);
        catLabel.setBounds(0, 0, width, height);
        layeredPane.add(catLabel, javax.swing.JLayeredPane.DEFAULT_LAYER);

        // Top layer: confetti.gif
        javax.swing.JLabel confettiLabel = new javax.swing.JLabel(confettiIcon);
        confettiLabel.setBounds(0, 0, width, height);
        layeredPane.add(confettiLabel, javax.swing.JLayeredPane.PALETTE_LAYER);

        javax.swing.JWindow overlay = new javax.swing.JWindow(this);
        overlay.setBackground(new Color(0, 0, 0, 0));
        overlay.getContentPane().add(layeredPane);
        overlay.pack();
        overlay.setLocationRelativeTo(this);
        overlay.setVisible(true);

        javax.swing.Timer timer = new javax.swing.Timer(durationMs, e -> overlay.dispose());
        timer.setRepeats(false);
        timer.start();
    }
    
}
