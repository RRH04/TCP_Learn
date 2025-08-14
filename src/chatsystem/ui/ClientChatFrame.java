package chatsystem.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ClientChatFrame extends JFrame {

    private JTextArea chatArea;           // 聊天记录显示区域
    private JTextField messageField;      // 消息输入框
    private JButton sendButton;           // 发送按钮
    private JList<String> userList;       // 在线用户列表
    private JScrollPane chatScrollPane;   // 聊天区域滚动面板
    private JScrollPane userScrollPane;   // 用户列表滚动面板
    private DefaultListModel<String> userListModel; // 用户列表数据模型
    //socket对象
    private Socket socket;
    private String nickname;

    public ClientChatFrame() {
        initializeUI();
        setVisible(true);
    }

    public ClientChatFrame(String nickname, Socket socket) {
        this();
        this.socket = socket;
        this.nickname = nickname;
        //设置窗口标题为昵称
        setTitle("聊天系统 - " + nickname);

        //创建单独的线程进行在线人员列表和消息的接收
        new ClientReaderThread(socket,userListModel,this).start();
    }

    private void initializeUI() {
        // 设置窗口基本属性
        setTitle("聊天系统 - 客户端");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 窗口居中显示
        setResizable(true); // 允许调整窗口大小

        // 创建主面板
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(245, 245, 245));

        // 创建聊天区域
        createChatArea();

        // 创建用户列表区域
        createUserList();

        // 创建输入区域（在组装界面时创建）

        // 组装界面
        mainPanel.add(chatScrollPane, BorderLayout.CENTER);
        mainPanel.add(userScrollPane, BorderLayout.EAST);
        mainPanel.add(createInputPanel(), BorderLayout.SOUTH);

        // 设置内容面板
        setContentPane(mainPanel);

        // 设置回车键发送消息
        getRootPane().setDefaultButton(sendButton);

        // 设置输入框获得焦点
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                messageField.requestFocusInWindow();
            }
        });
    }

    private void createChatArea() {
        // 创建聊天记录显示区域
        chatArea = new JTextArea();
        chatArea.setEditable(false); // 设置为只读
        chatArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chatArea.setLineWrap(true); // 自动换行
        chatArea.setWrapStyleWord(true); // 按单词换行
        chatArea.setBackground(Color.WHITE);
        chatArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 创建滚动面板
        chatScrollPane = new JScrollPane(chatArea);
        chatScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        chatScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        chatScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "聊天记录",
                0, 0,
                new Font("微软雅黑", Font.BOLD, 14),
                new Color(51, 51, 51)
        ));
    }

    private void createUserList() {
        // 创建用户列表数据模型
        userListModel = new DefaultListModel<>(); // 创建用户列表数据模型
        userListModel.addElement("在线用户:");


        // 创建用户列表
        userList = new JList<>(userListModel); // 创建用户列表
        userList.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setBackground(new Color(250, 250, 250));
        userList.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // 创建用户列表滚动面板
        userScrollPane = new JScrollPane(userList);
        userScrollPane.setPreferredSize(new Dimension(150, 0));
        userScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        userScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        userScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "在线用户",
                0, 0,
                new Font("微软雅黑", Font.BOLD, 14),
                new Color(51, 51, 51)
        ));
    }


    private JPanel createInputPanel() {
        // 创建输入面板
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        inputPanel.setBackground(new Color(245, 245, 245));

        // 创建消息输入框
        messageField = new JTextField();
        messageField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        messageField.setPreferredSize(new Dimension(0, 35));
        messageField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // 创建发送按钮
        sendButton = new JButton("发送");
        sendButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        sendButton.setPreferredSize(new Dimension(80, 35));
        sendButton.setBackground(new Color(70, 130, 180));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    sendMessage();
                } catch (Exception ex) {
                    System.out.println("发送消息失败");
                }
            }
        });

        // 添加组件到输入面板
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        return inputPanel;
    }

    private void sendMessage() throws Exception {
        //包装特殊输出流,向服务端输出 2 和消息
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        dos.writeInt(2);
        dos.writeUTF(messageField.getText());
        dos.flush();
            // 清空输入框
            messageField.setText("");

            // 重新获得焦点
            messageField.requestFocus();

    }

    // 添加消息到聊天区域
    public void addMessageToChat(String message) {
        chatArea.append(message);

        // 自动滚动到底部
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }
}
