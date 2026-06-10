import java.awt.*;
import java.sql.*;
import java.util.*;
import javax.swing.*;

public class WellnessGeneralHospitalSystem {

    private JFrame frame;
    private Connection conn;
// Disclaimer: The following code has been carefully edited and properly structured with assistance from GPT.

    // ============================================================
    // PASTEL THEME COLORS
    // ============================================================
    static final Color BG          = new Color(248, 247, 252);   // near white bg
    static final Color PANEL       = new Color(255, 255, 255);   // white panels
    static final Color SIDEBAR_BG  = new Color(230, 220, 255);   // pastel purple sidebar
    static final Color HEADER_BG   = new Color(195, 215, 245);   // soft blue header
    static final Color BTN_PURPLE  = new Color(179, 157, 219);   // pastel purple - Patient/Doctor
    static final Color BTN_PINK    = new Color(240, 180, 200);   // pastel pink - Appt/Billing
    static final Color BTN_BLUE    = new Color(160, 210, 235);   // pastel blue - DSA
    static final Color BTN_RED     = new Color(255, 175, 175);   // pastel red logout
    static final Color BTN_MINT    = new Color(160, 225, 195);   // pastel mint - System
    static final Color BTN_PEACH   = new Color(255, 205, 170);   // pastel peach - Staff/Inventory
    static final Color BTN_YELLOW  = new Color(250, 230, 150);   // pastel yellow
    static final Color TEXT_DARK   = new Color(55,  45,  90);    // deep navy text
    static final Color TEXT_MID    = new Color(100,  85, 145);   // mid purple text
    static final Color FIELD_BG    = new Color(242, 240, 252);   // input bg

    // ============================================================
    // DSA 1: STACK
    // ============================================================
    private Stack<String> actionStack = new Stack<>();

    // ============================================================
    // DSA 2: LINKED LIST - Patient Waiting Queue
    // ============================================================
    static class PatientNode {
        String name, issue;
        PatientNode next;
        PatientNode(String name, String issue) { this.name = name; this.issue = issue; }
    }

    static class PatientLinkedList {
        PatientNode head = null;
        void addPatient(String name, String issue) {
            PatientNode n = new PatientNode(name, issue);
            if (head == null) { head = n; return; }
            PatientNode t = head;
            while (t.next != null) t = t.next;
            t.next = n;
        }
        String removeFirst() {
            if (head == null) return null;
            String name = head.name; head = head.next; return name;
        }
        String displayAll() {
            if (head == null) return "No patients in waiting list.";
            StringBuilder sb = new StringBuilder();
            PatientNode t = head; int i = 1;
            while (t != null) { sb.append(i++).append(". ").append(t.name).append(" | ").append(t.issue).append("\n"); t = t.next; }
            return sb.toString();
        }
    }
    private PatientLinkedList waitingList = new PatientLinkedList();

    // ============================================================
    // DSA 3: CIRCULAR QUEUE
    // ============================================================
    static class CircularQueue {
        String[] queue; int front, rear, size, capacity;
        CircularQueue(int c) { capacity=c; queue=new String[c]; }
        boolean enqueue(String v) { if(size==capacity) return false; queue[rear]=v; rear=(rear+1)%capacity; size++; return true; }
        String dequeue() { if(size==0) return null; String v=queue[front]; front=(front+1)%capacity; size--; return v; }
        String displayAll() {
            if(size==0) return "No appointments in queue.";
            StringBuilder sb=new StringBuilder();
            for(int i=0;i<size;i++) sb.append(i+1).append(". ").append(queue[(front+i)%capacity]).append("\n");
            return sb.toString();
        }
    }
    private CircularQueue appointmentQueue = new CircularQueue(20);

    // ============================================================
    // DSA 4: BST
    // ============================================================
    static class BSTNode { String name,issue; int age; BSTNode left,right; BSTNode(String n,int a,String i){name=n;age=a;issue=i;} }
    static class PatientBST {
        BSTNode root=null;
        void insert(String n,int a,String i){ root=ins(root,n,a,i); }
        BSTNode ins(BSTNode node,String n,int a,String i){
            if(node==null) return new BSTNode(n,a,i);
            if(n.compareToIgnoreCase(node.name)<0) node.left=ins(node.left,n,a,i);
            else if(n.compareToIgnoreCase(node.name)>0) node.right=ins(node.right,n,a,i);
            return node;
        }
        String search(String n){ BSTNode r=srch(root,n); return r==null?null:"Name: "+r.name+"\nAge: "+r.age+"\nIssue: "+r.issue; }
        BSTNode srch(BSTNode node,String n){
            if(node==null||node.name.equalsIgnoreCase(n)) return node;
            return n.compareToIgnoreCase(node.name)<0?srch(node.left,n):srch(node.right,n);
        }
        void inOrder(BSTNode node,StringBuilder sb){
            if(node==null) return; inOrder(node.left,sb);
            sb.append(node.name).append(" | Age: ").append(node.age).append(" | ").append(node.issue).append("\n");
            inOrder(node.right,sb);
        }
        String getSorted(){ StringBuilder sb=new StringBuilder(); inOrder(root,sb); return sb.length()==0?"BST empty.":sb.toString(); }
    }
    private PatientBST patientBST = new PatientBST();

    // ============================================================
    // DSA 5: SORTING
    // ============================================================
    static String[] bubbleSort(String[] arr){
        String[] s=arr.clone(); int n=s.length;
        for(int i=0;i<n-1;i++) for(int j=0;j<n-i-1;j++) if(s[j].compareToIgnoreCase(s[j+1])>0){String t=s[j];s[j]=s[j+1];s[j+1]=t;}
        return s;
    }
    static String[] mergeSort(String[] arr){
        if(arr.length<=1) return arr;
        int m=arr.length/2;
        return merge(mergeSort(Arrays.copyOfRange(arr,0,m)),mergeSort(Arrays.copyOfRange(arr,m,arr.length)));
    }
    static String[] merge(String[] l,String[] r){
        String[] res=new String[l.length+r.length]; int i=0,j=0,k=0;
        while(i<l.length&&j<r.length) res[k++]=l[i].compareToIgnoreCase(r[j])<=0?l[i++]:r[j++];
        while(i<l.length) res[k++]=l[i++]; while(j<r.length) res[k++]=r[j++]; return res;
    }

    // ============================================================
    // DSA 6: BINARY SEARCH
    // ============================================================
    static int binarySearch(String[] arr,String t){
        int lo=0,hi=arr.length-1;
        while(lo<=hi){ int m=(lo+hi)/2; int c=arr[m].compareToIgnoreCase(t); if(c==0) return m; else if(c<0) lo=m+1; else hi=m-1; }
        return -1;
    }

    // ============================================================
    // DSA 7: GRAPH
    // ============================================================
    static class HospitalGraph {
        Map<String, java.util.List<String>> adjList = new HashMap<>();
        void addEdge(String doc,String pat){ adjList.computeIfAbsent(doc,k->new java.util.ArrayList<>()).add(pat); }
        String display(){
            if(adjList.isEmpty()) return "No relationships. Book appointments first.";
            StringBuilder sb=new StringBuilder();
            for(Map.Entry<String,java.util.List<String>> e:adjList.entrySet())
                sb.append("Dr. ").append(e.getKey()).append(" -> ").append(String.join(", ",e.getValue())).append("\n\n");
            return sb.toString();
        }
        String bfs(String start){
            if(!adjList.containsKey(start)) return "Doctor not found.";
            StringBuilder sb=new StringBuilder("BFS from Dr. "+start+":\n");
            Queue<String> q=new LinkedList<>(); Set<String> vis=new HashSet<>();
            q.add(start); vis.add(start);
            while(!q.isEmpty()){
                String node=q.poll(); sb.append("  -> ").append(node).append("\n");
                for(String nb:adjList.getOrDefault(node,new java.util.ArrayList<>()))
                    if(!vis.contains(nb)){vis.add(nb);q.add(nb);}
            }
            return sb.toString();
        }
    }
    private HospitalGraph graph = new HospitalGraph();

    // ============================================================
    // PASTEL THEME SETUP
    // ============================================================
    static void applyPastelTheme() {
        UIManager.put("Panel.background",           new Color(245, 240, 255));
        UIManager.put("Label.foreground",           new Color(70, 50, 100));
        UIManager.put("TextField.background",       new Color(240, 235, 255));
        UIManager.put("TextField.foreground",       new Color(70, 50, 100));
        UIManager.put("TextField.caretForeground",  new Color(70, 50, 100));
        UIManager.put("TextField.border",           BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 185, 230), 1, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        UIManager.put("PasswordField.background",   new Color(240, 235, 255));
        UIManager.put("PasswordField.foreground",   new Color(70, 50, 100));
        UIManager.put("PasswordField.caretForeground", new Color(70, 50, 100));
        UIManager.put("TextArea.background",        new Color(240, 235, 255));
        UIManager.put("TextArea.foreground",        new Color(70, 50, 100));
        UIManager.put("Button.background",          new Color(179, 157, 219));
        UIManager.put("Button.foreground",          new Color(70, 50, 100));
        UIManager.put("OptionPane.background",      new Color(245, 240, 255));
        UIManager.put("OptionPane.messageForeground", new Color(70, 50, 100));
        UIManager.put("ScrollPane.background",      new Color(245, 240, 255));
    }

    // ============================================================
    // HELPER: Rounded pill button
    // ============================================================
    private JButton makeBtn(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker() : getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ============================================================
    // HELPER: Section label
    // ============================================================
    private JPanel sectionLabel(String text) {
        return sectionLabel(text, new Color(220, 215, 240));
    }

    private JPanel sectionLabel(String text, Color accent) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(14, 0, 8, 0));

        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(TEXT_DARK);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel line = new JPanel();
        line.setMaximumSize(new Dimension(160, 3));
        line.setPreferredSize(new Dimension(160, 3));
        line.setBackground(accent);
        line.setAlignmentX(Component.CENTER_ALIGNMENT);

        wrapper.add(lbl);
        wrapper.add(Box.createVerticalStrut(4));
        wrapper.add(line);
        return wrapper;
    }

    // ============================================================
    // MAIN
    // ============================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            applyPastelTheme();
            new WellnessGeneralHospitalSystem().launchLogin();
        });
    }

    // ============================================================
    // DATABASE
    // ============================================================
    private void connectToDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/hospital?useSSL=false&serverTimezone=UTC", "root", "");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, e.getMessage());
            System.exit(0);
        }
    }

    // ============================================================
    // LOGIN
    // ============================================================
    private void launchLogin() {
        connectToDatabase();

        frame = new JFrame("Wellness General Hospital");
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(BG);

        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(new Color(235, 230, 250));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 185, 230), 1, true),
                BorderFactory.createEmptyBorder(28, 40, 28, 40)));
        card.setPreferredSize(new Dimension(360, 310));

        JLabel title = new JLabel("Wellness Hospital");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Sign in to your account");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(TEXT_MID);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel uLbl = new JLabel("Username", SwingConstants.CENTER);
        uLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        uLbl.setForeground(TEXT_DARK);
        uLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField user = new JTextField();
        user.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        user.setBackground(FIELD_BG);
        user.setForeground(TEXT_DARK);
        user.setCaretColor(TEXT_DARK);
        user.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 185, 230), 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        JLabel pLbl = new JLabel("Password", SwingConstants.CENTER);
        pLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pLbl.setForeground(TEXT_DARK);
        pLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPasswordField pass = new JPasswordField();
        pass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        pass.setBackground(FIELD_BG);
        pass.setForeground(TEXT_DARK);
        pass.setCaretColor(TEXT_DARK);
        pass.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 185, 230), 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        JButton loginBtn = makeBtn("Login", BTN_PURPLE, TEXT_DARK);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton exitBtn = makeBtn("Exit", BTN_RED, TEXT_DARK);
        exitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        exitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(sub);
        card.add(Box.createVerticalStrut(10));
        card.add(uLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(user);
        card.add(Box.createVerticalStrut(10));
        card.add(pLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(pass);
        card.add(Box.createVerticalStrut(12));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(8));
        card.add(exitBtn);

        outer.add(card);
        frame.add(outer);
        frame.setVisible(true);

        loginBtn.addActionListener(e -> {
            if (user.getText().equals("admin") && String.valueOf(pass.getPassword()).equals("admin")) {
                frame.getContentPane().removeAll();
                openDashboard();
                frame.revalidate();
                frame.repaint();
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid credentials. Try admin / admin");
            }
        });
        exitBtn.addActionListener(e -> System.exit(0));
    }

    // ============================================================
    // DASHBOARD
    // ============================================================
    private void openDashboard() {
        frame.setLayout(new BorderLayout());
        frame.getContentPane().setBackground(BG);

        // --- TOP HEADER ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BG);
        header.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JLabel title = new JLabel("Wellness General Hospital System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(TEXT_DARK);

        JLabel version = new JLabel("v2.0  |  DSA Edition");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        version.setForeground(TEXT_MID);

        header.add(title, BorderLayout.WEST);
        header.add(version, BorderLayout.EAST);

        // --- MAIN SCROLL AREA ---
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG);
        content.setBorder(BorderFactory.createEmptyBorder(12, 10, 20, 10));

        // SECTION 1: Patient & Doctor
        content.add(sectionLabel("Patient & Doctor", new Color(179, 157, 219)));
        content.add(buildButtonRow(new String[][]{
            {"Add Patient",    "purple"},
            {"Add Doctor",     "purple"},
            {"View Patients",  "purple"},
            {"View Doctors",   "purple"},
        }));
        content.add(Box.createVerticalStrut(4));

        // SECTION 2: Appointments & Billing
        content.add(sectionLabel("Appointments & Billing", new Color(240, 180, 200)));
        content.add(buildButtonRow(new String[][]{
            {"Book Appointment",   "pink"},
            {"View Appointments",  "pink"},
            {"Generate Bill",      "pink"},
            {"Patient Slip",       "pink"},
        }));
        content.add(Box.createVerticalStrut(4));

        // SECTION 3: Staff & Inventory
        content.add(sectionLabel("Staff & Inventory", new Color(255, 195, 150)));
        content.add(buildButtonRow(new String[][]{
            {"Add Staff",      "peach"},
            {"View Staff",     "peach"},
            {"Assign Room",    "peach"},
            {"Add Inventory",  "peach"},
            {"View Inventory", "peach"},
        }));
        content.add(Box.createVerticalStrut(4));

        // SECTION 4: DSA Features
        content.add(sectionLabel("DSA Features", new Color(160, 210, 235)));
        content.add(buildButtonRow(new String[][]{
            {"Waiting Queue",        "blue"},
            {"Next Patient",         "blue"},
            {"Add to Appt Queue",    "blue"},
            {"View Appt Queue",      "blue"},
        }));
        content.add(Box.createVerticalStrut(2));
        content.add(buildButtonRow(new String[][]{
            {"Search Patient (BST)", "blue"},
            {"View Sorted Patients", "blue"},
            {"Binary Search",        "blue"},
            {"Doctor-Patient Graph", "blue"},
        }));
        content.add(Box.createVerticalStrut(4));

        // SECTION 5: System
        content.add(sectionLabel("System", new Color(160, 225, 195)));
        content.add(buildButtonRow(new String[][]{
            {"Undo Last Action",  "mint"},
            {"Help",              "mint"},
            {"About",             "mint"},
            {"Dashboard",         "mint"},
            {"Counter Receipt",   "mint"},
        }));
        content.add(Box.createVerticalStrut(4));
        content.add(buildButtonRow(new String[][]{
            {"Logout",            "mint"},
            {"Save and Exit",     "mint"},
        }));

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        frame.add(header, BorderLayout.NORTH);
        frame.add(scroll, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    // ============================================================
    // BUTTON ROW BUILDER
    // ============================================================
    private JPanel buildButtonRow(String[][] items) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        row.setBackground(BG);
        for (String[] item : items) {
            String label = item[0];
            String type  = item[1];
            Color bg = switch (type) {
                case "pink"   -> BTN_PINK;
                case "blue"   -> BTN_BLUE;
                case "red"    -> BTN_RED;
                case "mint"   -> BTN_MINT;
                case "peach"  -> BTN_PEACH;
                case "yellow" -> BTN_YELLOW;
                default       -> BTN_PURPLE;
            };
            JButton btn = makeBtn(label, bg, TEXT_DARK);
            btn.setPreferredSize(new Dimension(190, 42));
            btn.addActionListener(e -> routeAction(label));
            row.add(btn);
        }
        return row;
    }

    // ============================================================
    // ROUTE ALL ACTIONS
    // ============================================================
    private void routeAction(String action) {
        actionStack.push(action);
        switch (action) {
            case "Add Patient"          -> addPatient();
            case "Add Doctor"           -> addDoctor();
            case "View Patients"        -> viewData("Patients",     "SELECT * FROM patients");
            case "View Doctors"         -> viewData("Doctors",      "SELECT * FROM doctors");
            case "Book Appointment"     -> bookAppointment();
            case "View Appointments"    -> viewData("Appointments", "SELECT * FROM appointments");
            case "Generate Bill"        -> generateBill();
            case "Patient Slip"         -> patientSlip();
            case "Add Staff"            -> addStaff();
            case "View Staff"           -> viewData("Staff",        "SELECT * FROM staff");
            case "Assign Room"          -> assignRoom();
            case "Add Inventory"        -> addInventory();
            case "View Inventory"       -> viewData("Inventory",    "SELECT * FROM inventory");
            case "Dashboard"            -> JOptionPane.showMessageDialog(frame, "You are on the Dashboard.");
            case "Save and Exit"        -> System.exit(0);
            case "Logout"               -> { frame.dispose(); launchLogin(); }
            case "Help"                 -> showHelp();
            case "About"                -> showAbout();
            case "Undo Last Action"     -> undoLastAction();
            case "Waiting Queue"        -> addToWaitingQueue();
            case "Next Patient"         -> serveNextPatient();
            case "Add to Appt Queue"    -> addToAppointmentQueue();
            case "View Appt Queue"      -> viewAppointmentQueue();
            case "Search Patient (BST)" -> searchPatientBST();
            case "View Sorted Patients" -> viewSortedPatients();
            case "Binary Search"        -> binarySearchPatient();
            case "Doctor-Patient Graph" -> viewDoctorPatientGraph();
            case "Counter Receipt"      -> generateCounterReceipt();
        }
    }

    // ============================================================
    // DSA METHODS
    // ============================================================
    private void undoLastAction() {
        if (actionStack.isEmpty()) JOptionPane.showMessageDialog(frame, "Nothing to undo.");
        else JOptionPane.showMessageDialog(frame, "Undone: \"" + actionStack.pop() + "\"\nNote: DB changes need manual reversal.");
    }

    private void addToWaitingQueue() {
        JTextField name=new JTextField(), issue=new JTextField();
        Object[] f={"Patient Name:",name,"Issue:",issue};
        if (JOptionPane.showConfirmDialog(frame,f,"Add to Waiting Queue",0)==0) {
            waitingList.addPatient(name.getText(),issue.getText());
            JOptionPane.showMessageDialog(frame, name.getText()+" added.\n\n"+waitingList.displayAll());
        }
    }

    private void serveNextPatient() {
        String next=waitingList.removeFirst();
        JOptionPane.showMessageDialog(frame, next==null?"No patients in queue.":"Now serving: "+next+"\n\nRemaining:\n"+waitingList.displayAll());
    }

    private void addToAppointmentQueue() {
        String input=JOptionPane.showInputDialog(frame,"Enter: Patient - Doctor - Date");
        if (input!=null&&!input.trim().isEmpty())
            JOptionPane.showMessageDialog(frame, appointmentQueue.enqueue(input.trim())?"Added: "+input:"Queue full (max 20).");
    }

    private void viewAppointmentQueue() {
        JOptionPane.showMessageDialog(frame,"Appointment Queue:\n\n"+appointmentQueue.displayAll());
    }

    private void searchPatientBST() {
        try {
            patientBST=new PatientBST();
            Statement st=conn.createStatement();
            ResultSet rs=st.executeQuery("SELECT name,age,issue FROM patients");
            while(rs.next()) patientBST.insert(rs.getString("name"),rs.getInt("age"),rs.getString("issue"));
        } catch(Exception e){ JOptionPane.showMessageDialog(frame,e.getMessage()); return; }
        String s=JOptionPane.showInputDialog(frame,"Enter patient name (BST Search):");
        if(s!=null&&!s.trim().isEmpty()){
            String r=patientBST.search(s.trim());
            JOptionPane.showMessageDialog(frame,r==null?"Not found: "+s:"Found:\n\n"+r);
        }
    }

    private void viewSortedPatients() {
        try {
            Statement st=conn.createStatement();
            ResultSet rs=st.executeQuery("SELECT name FROM patients");
            java.util.ArrayList<String> list=new java.util.ArrayList<>();
            while(rs.next()) list.add(rs.getString("name"));
            if(list.isEmpty()){JOptionPane.showMessageDialog(frame,"No patients.");return;}
            String[] names=list.toArray(new String[0]);
            String[] choices={"Bubble Sort","Merge Sort"};
            int c=JOptionPane.showOptionDialog(frame,"Choose algorithm:","Sort",0,JOptionPane.QUESTION_MESSAGE,null,choices,choices[0]);
            String[] sorted=c==0?bubbleSort(names):mergeSort(names);
            String algo=c==0?"Bubble Sort":"Merge Sort";
            StringBuilder sb=new StringBuilder("Sorted ("+algo+"):\n\n");
            for(int i=0;i<sorted.length;i++) sb.append(i+1).append(". ").append(sorted[i]).append("\n");
            JTextArea area=new JTextArea(sb.toString()); area.setEditable(false);
            JOptionPane.showMessageDialog(frame,new JScrollPane(area),"Sorted Patients",JOptionPane.INFORMATION_MESSAGE);
        } catch(Exception e){ JOptionPane.showMessageDialog(frame,e.getMessage()); }
    }

    private void binarySearchPatient() {
        try {
            Statement st=conn.createStatement();
            ResultSet rs=st.executeQuery("SELECT name FROM patients");
            java.util.ArrayList<String> list=new java.util.ArrayList<>();
            while(rs.next()) list.add(rs.getString("name"));
            if(list.isEmpty()){JOptionPane.showMessageDialog(frame,"No patients.");return;}
            String[] sorted=mergeSort(list.toArray(new String[0]));
            String t=JOptionPane.showInputDialog(frame,"Enter name (Binary Search):");
            if(t==null||t.trim().isEmpty()) return;
            int idx=binarySearch(sorted,t.trim());
            JOptionPane.showMessageDialog(frame,idx==-1?"Not found: "+t:"Found \""+sorted[idx]+"\" at position "+(idx+1)+" in sorted list.");
        } catch(Exception e){ JOptionPane.showMessageDialog(frame,e.getMessage()); }
    }

    private void viewDoctorPatientGraph() {
        try {
            graph=new HospitalGraph();
            Statement st=conn.createStatement();
            ResultSet rs=st.executeQuery("SELECT patient_name,doctor_name FROM appointments");
            while(rs.next()) graph.addEdge(rs.getString("doctor_name"),rs.getString("patient_name"));
        } catch(Exception e){ JOptionPane.showMessageDialog(frame,e.getMessage()); return; }
        String[] opts={"View Full Graph","BFS from a Doctor"};
        int c=JOptionPane.showOptionDialog(frame,"Choose:","Graph",0,JOptionPane.QUESTION_MESSAGE,null,opts,opts[0]);
        if(c==0){
            JTextArea a=new JTextArea("Doctor-Patient Graph:\n\n"+graph.display()); a.setEditable(false);
            JOptionPane.showMessageDialog(frame,new JScrollPane(a),"Graph",JOptionPane.INFORMATION_MESSAGE);
        } else {
            String doc=JOptionPane.showInputDialog(frame,"Enter doctor name for BFS:");
            if(doc!=null&&!doc.trim().isEmpty()){
                JTextArea a=new JTextArea(graph.bfs(doc.trim())); a.setEditable(false);
                JOptionPane.showMessageDialog(frame,new JScrollPane(a),"BFS",JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    // ============================================================
    // ORIGINAL DB METHODS - unchanged
    // ============================================================
    private void addPatient() {
        JTextField name=new JTextField(),age=new JTextField(),issue=new JTextField();
        Object[] f={"Name",name,"Age",age,"Issue",issue};
        if(JOptionPane.showConfirmDialog(frame,f,"Add Patient",0)==0){
            try{
                PreparedStatement ps=conn.prepareStatement("INSERT INTO patients(name,age,issue) VALUES(?,?,?)");
                ps.setString(1,name.getText()); ps.setInt(2,Integer.parseInt(age.getText())); ps.setString(3,issue.getText());
                ps.executeUpdate(); JOptionPane.showMessageDialog(frame,"Patient Added");
            } catch(Exception e){JOptionPane.showMessageDialog(frame,e.getMessage());}
        }
    }

    private void addDoctor() {
        JTextField name=new JTextField(),spec=new JTextField();
        Object[] f={"Name",name,"Specialization",spec};
        if(JOptionPane.showConfirmDialog(frame,f,"Add Doctor",0)==0){
            try{
                PreparedStatement ps=conn.prepareStatement("INSERT INTO doctors(name,specialization) VALUES(?,?)");
                ps.setString(1,name.getText()); ps.setString(2,spec.getText());
                ps.executeUpdate(); JOptionPane.showMessageDialog(frame,"Doctor Added");
            } catch(Exception e){JOptionPane.showMessageDialog(frame,e.getMessage());}
        }
    }

    private void bookAppointment() {
        JTextField p=new JTextField(),d=new JTextField(),date=new JTextField();
        Object[] f={"Patient",p,"Doctor",d,"Date",date};
        if(JOptionPane.showConfirmDialog(frame,f,"Book Appointment",0)==0){
            try{
                PreparedStatement ps=conn.prepareStatement("INSERT INTO appointments(patient_name,doctor_name,date) VALUES(?,?,?)");
                ps.setString(1,p.getText()); ps.setString(2,d.getText()); ps.setString(3,date.getText());
                ps.executeUpdate(); JOptionPane.showMessageDialog(frame,"Appointment Booked");
            } catch(Exception e){JOptionPane.showMessageDialog(frame,e.getMessage());}
        }
    }

    private void generateBill() {
        JTextField p=new JTextField(),amt=new JTextField();
        Object[] f={"Patient",p,"Amount",amt};
        if(JOptionPane.showConfirmDialog(frame,f,"Generate Bill",0)==0){
            try{
                PreparedStatement ps=conn.prepareStatement("INSERT INTO bills(patient_name,amount) VALUES(?,?)");
                ps.setString(1,p.getText()); ps.setDouble(2,Double.parseDouble(amt.getText()));
                ps.executeUpdate(); JOptionPane.showMessageDialog(frame,"Bill Generated");
            } catch(Exception e){JOptionPane.showMessageDialog(frame,e.getMessage());}
        }
    }

    private void patientSlip() { JOptionPane.showMessageDialog(frame,"Patient Slip Generated"); }

    private void addStaff() {
        JTextField n=new JTextField(),r=new JTextField();
        Object[] f={"Name",n,"Role",r};
        if(JOptionPane.showConfirmDialog(frame,f,"Add Staff",0)==0){
            try{
                PreparedStatement ps=conn.prepareStatement("INSERT INTO staff(name,role) VALUES(?,?)");
                ps.setString(1,n.getText()); ps.setString(2,r.getText());
                ps.executeUpdate(); JOptionPane.showMessageDialog(frame,"Staff Added");
            } catch(Exception e){JOptionPane.showMessageDialog(frame,e.getMessage());}
        }
    }

    private void assignRoom() {
        JTextField p=new JTextField(),r=new JTextField();
        Object[] f={"Patient",p,"Room No",r};
        if(JOptionPane.showConfirmDialog(frame,f,"Assign Room",0)==0){
            try{
                PreparedStatement ps=conn.prepareStatement("INSERT INTO rooms(patient_name,room_no) VALUES(?,?)");
                ps.setString(1,p.getText()); ps.setString(2,r.getText());
                ps.executeUpdate(); JOptionPane.showMessageDialog(frame,"Room Assigned");
            } catch(Exception e){JOptionPane.showMessageDialog(frame,e.getMessage());}
        }
    }

    private void addInventory() {
        JTextField i=new JTextField(),q=new JTextField();
        Object[] f={"Item",i,"Quantity",q};
        if(JOptionPane.showConfirmDialog(frame,f,"Add Inventory",0)==0){
            try{
                PreparedStatement ps=conn.prepareStatement("INSERT INTO inventory(item_name,quantity) VALUES(?,?)");
                ps.setString(1,i.getText()); ps.setInt(2,Integer.parseInt(q.getText()));
                ps.executeUpdate(); JOptionPane.showMessageDialog(frame,"Inventory Added");
            } catch(Exception e){JOptionPane.showMessageDialog(frame,e.getMessage());}
        }
    }

    private void viewData(String title, String query) {
        try {
            JTextArea area=new JTextArea(18,55); area.setEditable(false);
            area.setFont(new Font("Consolas",Font.PLAIN,13));
            area.setBackground(FIELD_BG); area.setForeground(TEXT_DARK);
            Statement st=conn.createStatement(); ResultSet rs=st.executeQuery(query);
            ResultSetMetaData meta=rs.getMetaData(); int cols=meta.getColumnCount();
            for(int i=1;i<=cols;i++) area.append(meta.getColumnName(i).toUpperCase()+"\t");
            area.append("\n------------------------------------------------------------\n");
            while(rs.next()){ for(int i=1;i<=cols;i++) area.append(rs.getString(i)+"\t"); area.append("\n"); }
            JOptionPane.showMessageDialog(frame,new JScrollPane(area),title,JOptionPane.INFORMATION_MESSAGE);
        } catch(Exception e){ JOptionPane.showMessageDialog(frame,e.getMessage()); }
    }

    private void generateCounterReceipt() {
        JTextField patientName = new JTextField();
        JTextField doctorName  = new JTextField();
        JTextField date        = new JTextField();
        JTextField services    = new JTextField();
        JTextField amount      = new JTextField();

        Object[] fields = {
            "Patient Name:",  patientName,
            "Doctor Name:",   doctorName,
            "Date:",          date,
            "Services:",      services,
            "Total Amount (Rs):", amount
        };

        if (JOptionPane.showConfirmDialog(frame, fields, "Counter Receipt Generator", 0) != 0) return;

        String receipt =
            "╔══════════════════════════════════════╗\n" +
            "║     WELLNESS GENERAL HOSPITAL        ║\n" +
            "║          COUNTER RECEIPT             ║\n" +
            "╠══════════════════════════════════════╣\n" +
            "║                                      ║\n" +
            "║  Patient : " + padRight(patientName.getText(), 27) + "║\n" +
            "║  Doctor  : " + padRight(doctorName.getText(),  27) + "║\n" +
            "║  Date    : " + padRight(date.getText(),        27) + "║\n" +
            "║                                      ║\n" +
            "╠══════════════════════════════════════╣\n" +
            "║  Services: " + padRight(services.getText(),    27) + "║\n" +
            "╠══════════════════════════════════════╣\n" +
            "║  TOTAL   : Rs. " + padRight(amount.getText(),  23) + "║\n" +
            "╠══════════════════════════════════════╣\n" +
            "║   Thank you for choosing Wellness!   ║\n" +
            "╚══════════════════════════════════════╝";

        JTextArea area = new JTextArea(receipt);
        area.setFont(new Font("Consolas", Font.PLAIN, 14));
        area.setEditable(false);
        area.setBackground(new Color(245, 245, 255));
        area.setForeground(new Color(55, 45, 90));
        area.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JOptionPane.showMessageDialog(frame, new JScrollPane(area),
            "Counter Receipt", JOptionPane.INFORMATION_MESSAGE);
    }

    private String padRight(String s, int n) {
        if (s == null) s = "";
        if (s.length() > n) s = s.substring(0, n);
        return String.format("%-" + n + "s", s);
    }

    private void showHelp() {
        JOptionPane.showMessageDialog(frame,
            "Login: admin / admin\n\n" +
            "Pastel button colors:\n" +
            "  Purple = Add/Book actions\n" +
            "  Pink   = View actions\n" +
            "  Blue   = DSA features\n" +
            "  Mint   = System tools\n" +
            "  Red    = Logout / Exit\n\n" +
            "DSA Features:\n" +
            "  Waiting Queue   - Linked List\n" +
            "  Appt Queue      - Circular Queue\n" +
            "  BST Search      - Binary Search Tree\n" +
            "  Sorted Patients - Bubble/Merge Sort\n" +
            "  Binary Search   - Fast lookup\n" +
            "  Graph           - Doctor-Patient + BFS\n" +
            "  Undo            - Stack");
    }

    void showAbout() {
        JOptionPane.showMessageDialog(frame,
            "Wellness General Hospital System\n" +
            "Version 2.0 — DSA Edition\n" +
            "Developed by: ZAYNAB\n\n" +
            "DSA: Stack, Linked List, Circular Queue,\n" +
            "     BST, Bubble Sort, Merge Sort,\n" +
            "     Binary Search, Graph + BFS\n\n" +
            "2026 WellnessTech Solutions", "About", JOptionPane.INFORMATION_MESSAGE);
    }
}