import javax.swing.*;
import java.net.*;
import java.awt.event.*;
import java.io.*;

public class ChatServer extends JFrame implements Runnable {

    JLabel L1, L2;
    JTextField t1;
    JTextArea ta1;
    JButton b1, b2;
    JPanel p1;

    ServerSocket ss;
    Socket s;

    BufferedReader br;
    BufferedWriter bw;

    Thread th1;

    String name;

    public ChatServer() {
        setTitle("Server");
        setVisible(true);
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        p1 = new JPanel();

        L1 = new JLabel("Name:");
        L2 = new JLabel();
        t1 = new JTextField(20);
        ta1 = new JTextArea(8, 25);
        JScrollPane js1 = new JScrollPane(ta1);

        b1 = new JButton("Send");
        b2 = new JButton("Cancel");

        ta1.setEditable(false);

        p1.add(L1);
        p1.add(L2);
        p1.add(js1);
        p1.add(t1);
        p1.add(b1);
        p1.add(b2);

        add(p1);

        b1.addActionListener(e -> sendMessage());
        b2.addActionListener(e -> System.exit(0));

        name = JOptionPane.showInputDialog(this, "Enter Name:");
        L2.setText(name);

        // 🔥 Run server in separate thread (IMPORTANT)
        new Thread(() -> startServer()).start();
    }

    private void startServer() {
        try {
            ss = new ServerSocket(8888);
            ta1.append("Waiting for client...\n");

            s = ss.accept();
            ta1.append("Client connected!\n");

            br = new BufferedReader(new InputStreamReader(s.getInputStream()));
            bw = new BufferedWriter(new OutputStreamWriter(s.getOutputStream()));

            th1 = new Thread(this);
            th1.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void run() {
        try {
            String msg;
            while ((msg = br.readLine()) != null) {
                ta1.append(msg + "\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendMessage() {
        try {
            if (bw == null) {
                JOptionPane.showMessageDialog(this, "No client connected!");
                return;
            }

            String msg = name + " says: " + t1.getText();
            bw.write(msg);
            bw.newLine();
            bw.flush();

            ta1.append(msg + "\n");
            t1.setText("");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new ChatServer();
    }
}