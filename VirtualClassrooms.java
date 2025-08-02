import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

abstract class User implements Serializable {
    protected String username, password;
    public User(String username, String password) {
        this.username = username; this.password = password;
    }
    public String getUsername() { return username; }
    public boolean checkPassword(String pass) { return password.equals(pass); }
    public abstract String getRole();

    public void setPassword(String newPass) {
        this.password = newPass;
    }
}

class Student extends User {
    public Student(String username, String password) { super(username, password); }
    public String getRole() { return "Student"; }
}

class Teacher extends User {
    public Teacher(String username, String password) { super(username, password); }
    public String getRole() { return "Teacher"; }
}

class Announcement implements Serializable {
    String message, postedBy;
    String timestamp;

    public Announcement(String message, String postedBy) {
        this.message = message;
        this.postedBy = postedBy;
        this.timestamp = getBangladeshTime();
    }

    private String getBangladeshTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy hh:mm a");
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Dhaka"));
        return sdf.format(new Date());
    }

    public String toString() {
        return "[" + timestamp + "] " + postedBy + ": " + message;
    }
}

class Assignment implements Serializable {
    String title, details, postedBy;
    String timestamp;

    public Assignment(String title, String details, String postedBy) {
        this.title = title;
        this.details = details;
        this.postedBy = postedBy;
        this.timestamp = getBangladeshTime();
    }

    private String getBangladeshTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy hh:mm a");
        sdf.setTimeZone(TimeZone.getTimeZone("Asia/Dhaka"));
        return sdf.format(new Date());
    }

    public String toString() {
        return "[" + timestamp + "] " + title + " (By: " + postedBy + ")\n" + details;
    }
}

class FileStorage {
    static final String USERS = "users.dat";
    static final String ANNOUNCES = "announcements.dat";
    static final String ASSIGNS = "assignments.dat";

    public static <T> void saveList(ArrayList<T> list, String filename) {
        try (ObjectOutputStream o = new ObjectOutputStream(new FileOutputStream(filename))) {
            o.writeObject(list);
        } catch (Exception e) { e.printStackTrace(); }
    }

    @SuppressWarnings("unchecked")
    public static <T> ArrayList<T> loadList(String filename) {
        try (ObjectInputStream o = new ObjectInputStream(new FileInputStream(filename))) {
            return (ArrayList<T>) o.readObject();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void saveUser(User u) {
        ArrayList<User> users = loadList(USERS);
        users.add(u);
        saveList(users, USERS);
    }

    public static User findUser(String username, String pass) {
        ArrayList<User> users = loadList(USERS);
        for (User u : users) {
            if (u.getUsername().equals(username) && u.checkPassword(pass)) return u;
        }
        return null;
    }

    public static void saveAnnouncement(Announcement a) {
        ArrayList<Announcement> ann = loadList(ANNOUNCES);
        ann.add(a);
        saveList(ann, ANNOUNCES);
    }
    public static ArrayList<Announcement> getAnnouncements() {
        return loadList(ANNOUNCES);
    }

    public static void saveAssignment(Assignment a) {
        ArrayList<Assignment> assigns = loadList(ASSIGNS);
        assigns.add(a);
        saveList(assigns, ASSIGNS);
    }
    public static ArrayList<Assignment> getAssignments() {
        return loadList(ASSIGNS);
    }
}

class DashboardFrame extends JFrame {
    private JTextArea announceArea, assignArea;
    private JList<String> uploadList;
    private DefaultListModel<String> uploadListModel;
    private static final String UPLOAD_DIR = "uploads";
    private User user;

    public DashboardFrame(User user) {
        this.user = user;

        setTitle("Dashboard - " + user.getUsername() + " (" + user.getRole() + ")");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(15, 15));
        setContentPane(content);

        JLabel welcomeLabel = new JLabel("Welcome, " + user.getUsername() + " (" + user.getRole() + ")", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        content.add(welcomeLabel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        announceArea = new JTextArea();
        announceArea.setEditable(false);
        announceArea.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        assignArea = new JTextArea();
        assignArea.setEditable(false);
        assignArea.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        uploadListModel = new DefaultListModel<>();
        uploadList = new JList<>(uploadListModel);
        uploadList.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        tabs.addTab("Announcements", new JScrollPane(announceArea));
        tabs.addTab("Assignments", new JScrollPane(assignArea));
        tabs.addTab("Uploads", new JScrollPane(uploadList));

        JPanel profilePanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel usernameLabel = new JLabel("Username:");
        JTextField usernameField = new JTextField(user.getUsername());
        usernameField.setEditable(false);

        JLabel roleLabel = new JLabel("Role:");
        JTextField roleField = new JTextField(user.getRole());
        roleField.setEditable(false);

        JLabel currentPassLabel = new JLabel("Current Password:");
        JPasswordField currentPassField = new JPasswordField();

        JLabel newPassLabel = new JLabel("New Password:");
        JPasswordField newPassField = new JPasswordField();

        JLabel confirmPassLabel = new JLabel("Confirm New Password:");
        JPasswordField confirmPassField = new JPasswordField();

        JButton changePassBtn = new JButton("Change Password");

        gbc.gridx = 0; gbc.gridy = 0;
        profilePanel.add(usernameLabel, gbc);
        gbc.gridx = 1;
        profilePanel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        profilePanel.add(roleLabel, gbc);
        gbc.gridx = 1;
        profilePanel.add(roleField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        profilePanel.add(currentPassLabel, gbc);
        gbc.gridx = 1;
        profilePanel.add(currentPassField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        profilePanel.add(newPassLabel, gbc);
        gbc.gridx = 1;
        profilePanel.add(newPassField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        profilePanel.add(confirmPassLabel, gbc);
        gbc.gridx = 1;
        profilePanel.add(confirmPassField, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        profilePanel.add(changePassBtn, gbc);

        tabs.addTab("Profile", profilePanel);

        content.add(tabs, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));

        if (user instanceof Teacher) {
            JButton postAnnounceBtn = new JButton("Post Announcement");
            JButton addAssignBtn = new JButton("Add Assignment");
            JButton uploadFileBtn = new JButton("Upload File");
            JButton viewSubsBtn = new JButton("View Submissions");

            bottomPanel.add(postAnnounceBtn);
            bottomPanel.add(addAssignBtn);
            bottomPanel.add(uploadFileBtn);
            bottomPanel.add(viewSubsBtn);

            postAnnounceBtn.addActionListener(e -> {
                String msg = JOptionPane.showInputDialog(this, "Enter announcement:");
                if (msg != null && !msg.trim().isEmpty()) {
                    FileStorage.saveAnnouncement(new Announcement(msg.trim(), user.getUsername()));
                    loadData();
                }
            });

            addAssignBtn.addActionListener(e -> {
                String title = JOptionPane.showInputDialog(this, "Assignment Title:");
                String details = JOptionPane.showInputDialog(this, "Assignment Details:");
                if (title != null && details != null && !title.trim().isEmpty() && !details.trim().isEmpty()) {
                    FileStorage.saveAssignment(new Assignment(title.trim(), details.trim(), user.getUsername()));
                    loadData();
                }
            });

            uploadFileBtn.addActionListener(e -> {
                JFileChooser fc = new JFileChooser();
                if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                    File selected = fc.getSelectedFile();
                    new File(UPLOAD_DIR).mkdirs();
                    try {
                        Files.copy(selected.toPath(), new File(UPLOAD_DIR, selected.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
                        loadData();
                    } catch (IOException ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(this, "File upload failed.");
                    }
                }
            });

            viewSubsBtn.addActionListener(e -> {
                new SubmissionViewer(this);
            });

        } else if (user instanceof Student) {
            JButton submitAssignBtn = new JButton("Submit Assignment");
            bottomPanel.add(submitAssignBtn);

            submitAssignBtn.addActionListener(e -> {
                ArrayList<Assignment> assigns = FileStorage.getAssignments();
                if (assigns.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No assignments available to submit.");
                    return;
                }

                String[] titles = assigns.stream().map(a -> a.title).toArray(String[]::new);
                String selected = (String) JOptionPane.showInputDialog(this, "Select Assignment to submit:", "Submit Assignment",
                        JOptionPane.PLAIN_MESSAGE, null, titles, titles[0]);

                if (selected != null) {
                    JFileChooser fc = new JFileChooser();
                    if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                        File file = fc.getSelectedFile();
                        File dir = new File("submissions/" + selected + "/" + user.getUsername());
                        dir.mkdirs();
                        try {
                            Files.copy(file.toPath(), new File(dir, file.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
                            JOptionPane.showMessageDialog(this, "Assignment submitted successfully!");
                        } catch (IOException ex) {
                            ex.printStackTrace();
                            JOptionPane.showMessageDialog(this, "Failed to submit assignment.");
                        }
                    }
                }
            });
        }

        JButton downloadBtn = new JButton("Download Selected File");
        JButton logoutBtn = new JButton("Logout");
        bottomPanel.add(downloadBtn);
        bottomPanel.add(logoutBtn);

        downloadBtn.addActionListener(e -> {
            String selected = uploadList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Please select a file from the uploads list.");
                return;
            }

            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File(selected));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    Files.copy(new File(UPLOAD_DIR, selected).toPath(), fc.getSelectedFile().toPath(), StandardCopyOption.REPLACE_EXISTING);
                    JOptionPane.showMessageDialog(this, "Download complete.");
                } catch (IOException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Download failed.");
                }
            }
        });

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        content.add(bottomPanel, BorderLayout.SOUTH);

        changePassBtn.addActionListener(e -> {
            String currentPass = new String(currentPassField.getPassword());
            String newPass = new String(newPassField.getPassword());
            String confirmPass = new String(confirmPassField.getPassword());

            if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all password fields.");
                return;
            }
            if (!user.checkPassword(currentPass)) {
                JOptionPane.showMessageDialog(this, "Current password is incorrect.");
                return;
            }
            if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "New passwords do not match.");
                return;
            }
            if (newPass.length() < 4) {
                JOptionPane.showMessageDialog(this, "New password must be at least 4 characters long.");
                return;
            }

            user.setPassword(newPass);

            ArrayList<User> users = FileStorage.loadList(FileStorage.USERS);
            for (int i = 0; i < users.size(); i++) {
                if (users.get(i).getUsername().equals(user.getUsername())) {
                    users.set(i, user);
                    break;
                }
            }
            FileStorage.saveList(users, FileStorage.USERS);

            JOptionPane.showMessageDialog(this, "Password changed successfully.");

            currentPassField.setText("");
            newPassField.setText("");
            confirmPassField.setText("");
        });

        loadData();

        setVisible(true);
    }

    private void loadData() {
        announceArea.setText("");
        assignArea.setText("");
        uploadListModel.clear();

        for (Announcement a : FileStorage.getAnnouncements()) {
            announceArea.append("• " + a + "\n");
        }
        for (Assignment a : FileStorage.getAssignments()) {
            assignArea.append("• " + a + "\n\n");
        }

        File uploadDir = new File(UPLOAD_DIR);
        if (uploadDir.exists()) {
            for (File f : Objects.requireNonNull(uploadDir.listFiles())) {
                uploadListModel.addElement(f.getName());
            }
        }
    }
}

class SubmissionViewer extends JDialog {
    private JComboBox<String> assignmentBox;
    private DefaultListModel<String> submissionListModel;
    private JList<String> submissionList;

    public SubmissionViewer(JFrame parent) {
        super(parent, "View Submitted Assignments", true);
        setSize(600, 400);
        setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        getContentPane().add(panel);

        ArrayList<Assignment> assigns = FileStorage.getAssignments();
        String[] titles = assigns.stream().map(a -> a.title).toArray(String[]::new);
        assignmentBox = new JComboBox<>(titles);
        assignmentBox.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        panel.add(assignmentBox, BorderLayout.NORTH);

        submissionListModel = new DefaultListModel<>();
        submissionList = new JList<>(submissionListModel);
        submissionList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(submissionList);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton downloadBtn = new JButton("Download Selected Submission");
        panel.add(downloadBtn, BorderLayout.SOUTH);

        assignmentBox.addActionListener(e -> loadSubmissions());

        downloadBtn.addActionListener(e -> {
            String selectedFile = submissionList.getSelectedValue();
            if (selectedFile == null) {
                JOptionPane.showMessageDialog(this, "Please select a submission file to download.");
                return;
            }

            String[] parts = selectedFile.split(" : ", 2);
            if (parts.length < 2) return;
            String student = parts[0];
            String filename = parts[1];

            String assignmentTitle = (String) assignmentBox.getSelectedItem();
            File submissionFile = new File("submissions/" + assignmentTitle + "/" + student + "/" + filename);
            if (!submissionFile.exists()) {
                JOptionPane.showMessageDialog(this, "File not found.");
                return;
            }

            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File(filename));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    Files.copy(submissionFile.toPath(), fc.getSelectedFile().toPath(), StandardCopyOption.REPLACE_EXISTING);
                    JOptionPane.showMessageDialog(this, "Download complete.");
                } catch (IOException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Download failed.");
                }
            }
        });

        if (titles.length > 0) loadSubmissions();

        setVisible(true);
    }

    private void loadSubmissions() {
        submissionListModel.clear();
        String assignmentTitle = (String) assignmentBox.getSelectedItem();
        if (assignmentTitle == null) return;

        File assignmentDir = new File("submissions/" + assignmentTitle);
        if (!assignmentDir.exists() || !assignmentDir.isDirectory()) return;

        for (File studentDir : assignmentDir.listFiles()) {
            if (studentDir.isDirectory()) {
                String studentName = studentDir.getName();
                for (File file : studentDir.listFiles()) {
                    submissionListModel.addElement(studentName + " : " + file.getName());
                }
            }
        }
    }
}

class LoginFrame extends JFrame {
    public LoginFrame() {
        setTitle("Login - Virtual Classrooms");
        setSize(480, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JLabel heading = new JLabel("Welcome to Virtual Classroom!!", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
        heading.setBorder(BorderFactory.createEmptyBorder(20, 0, 15, 0));
        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.anchor = GridBagConstraints.LINE_START;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 16);
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 16);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(labelFont);
        JTextField userField = new JTextField(16);
        userField.setFont(inputFont);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(labelFont);
        JPasswordField passField = new JPasswordField(16);
        passField.setFont(inputFont);

        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(buttonFont);

        JButton registerBtn = new JButton("Register");
        registerBtn.setFont(buttonFont);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(userLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(passLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(passField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel btnPanel = new JPanel(new GridLayout(2, 1, 10, 10)); // দুইটা বাটন উপরে-নিচে
        btnPanel.add(loginBtn);
        btnPanel.add(registerBtn);
        formPanel.add(btnPanel, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);

        loginBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter username and password.");
                return;
            }

            User user = FileStorage.findUser(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
                return;
            }

            dispose();
            new DashboardFrame(user);
        });

        registerBtn.addActionListener(e -> {
            dispose();
            new RegisterFrame();
        });

        setVisible(true);
    }
}

class RegisterFrame extends JFrame {
    public RegisterFrame() {
        setTitle("Register - Virtual Classrooms");
        setSize(480, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());

        JLabel heading = new JLabel("Create Your Account", SwingConstants.CENTER);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setBorder(BorderFactory.createEmptyBorder(20, 0, 15, 0));
        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.anchor = GridBagConstraints.LINE_START;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 16);
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 16);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(labelFont);
        JTextField userField = new JTextField(16);
        userField.setFont(inputFont);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(labelFont);
        JPasswordField passField = new JPasswordField(16);
        passField.setFont(inputFont);

        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setFont(labelFont);
        String[] roles = {"Student", "Teacher"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        roleCombo.setFont(inputFont);

        JButton registerBtn = new JButton("Register");
        registerBtn.setFont(buttonFont);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(userLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(userField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(passLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(passField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(roleLabel, gbc);
        gbc.gridx = 1;
        formPanel.add(roleCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(registerBtn, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);

        registerBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());
            String role = (String) roleCombo.getSelectedItem();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter username and password.");
                return;
            }
            if (password.length() < 4) {
                JOptionPane.showMessageDialog(this, "Password must be at least 4 characters.");
                return;
            }

            ArrayList<User> users = FileStorage.loadList(FileStorage.USERS);
            for (User u : users) {
                if (u.getUsername().equals(username)) {
                    JOptionPane.showMessageDialog(this, "Username already exists.");
                    return;
                }
            }

            User newUser;
            if ("Teacher".equals(role)) newUser = new Teacher(username, password);
            else newUser = new Student(username, password);

            FileStorage.saveUser(newUser);
            JOptionPane.showMessageDialog(this, "Registration successful! Please login.");
            dispose();
            new LoginFrame();
        });

        setVisible(true);
    }
}

public class VirtualClassrooms{
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame();
        });
    }
}