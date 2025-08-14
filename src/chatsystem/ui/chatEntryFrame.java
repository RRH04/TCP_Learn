package chatsystem.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;


public class chatEntryFrame extends JFrame {
    
    private JTextField nicknameField;
    private JButton confirmButton;
    private JButton cancelButton;
    //设置socket对象
    private Socket socket;
    
    public chatEntryFrame() {
        initializeUI();
        setVisible(true);
    }
    
    private void initializeUI() {
        // 设置窗口基本属性
        setTitle("聊天系统 - 昵称设置");
        setSize(800, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 窗口居中显示
        setResizable(false); // 禁止调整窗口大小
        
        // 创建主面板 - 使用BorderLayout
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        mainPanel.setBackground(new Color(245, 245, 245));
        
        // 创建标题面板
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("请输入您的昵称");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        titleLabel.setForeground(new Color(51, 51, 51));
        titlePanel.add(titleLabel);
        
        // 创建输入区域面板
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 0));
        inputPanel.setOpaque(false);
        
        // 昵称标签
        JLabel nicknameLabel = new JLabel("昵称:");
        nicknameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        nicknameLabel.setForeground(new Color(51, 51, 51));
        
        // 昵称输入框
        nicknameField = new JTextField(40);
        nicknameField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        nicknameField.setPreferredSize(new Dimension(400, 40));
        nicknameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        
        inputPanel.add(nicknameLabel);
        inputPanel.add(nicknameField);
        
        // 创建按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
        
        // 确认按钮
        confirmButton = new JButton("登录");
        confirmButton.setFont(new Font("微软雅黑", Font.BOLD, 16));
        confirmButton.setPreferredSize(new Dimension(120, 40));
        confirmButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleConfirm();
            }
        });
        
        // 取消按钮
        cancelButton = new JButton("取消");
        cancelButton.setFont(new Font("微软雅黑", Font.BOLD, 16));
        cancelButton.setPreferredSize(new Dimension(120, 40));
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCancel();
            }
        });
        
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        
        // 组装界面
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 设置内容面板
        setContentPane(mainPanel);
        
        // 设置回车键确认
        getRootPane().setDefaultButton(confirmButton);
        
        // 设置输入框获得焦点
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                nicknameField.requestFocusInWindow();
            }
        });
    }
    
    private void handleConfirm() {
        String nickname = nicknameField.getText().trim();
        if (nickname.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "请输入昵称！", 
                "提示", 
                JOptionPane.WARNING_MESSAGE);
            nicknameField.requestFocus();
            return;
        }
        
        // 这里可以添加确认后的逻辑
        JOptionPane.showMessageDialog(this, 
            "昵称设置成功：" + nickname, 
            "成功", 
            JOptionPane.INFORMATION_MESSAGE);

        // 登录功能,和服务器建立连接
        try {
            login();
        } catch (Exception e) {
            System.out.println("登录连接服务端失败");
        }
         dispose(); // 关闭窗口
        //将昵称和socket传递给聊天窗口
        new ClientChatFrame(nickname,socket); // 创建聊天窗口
    }
    
    private void handleCancel() {
        int result = JOptionPane.showConfirmDialog(this, 
            "确定要取消吗？", 
            "确认", 
            JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            dispose(); // 关闭窗口
        }
    }
    
    // 获取昵称的方法
    public String getNickname() {
        return nicknameField.getText().trim();
    }

    public void login() throws Exception {
        //创建socket 和服务端连接
        socket = new Socket(Constant.Server_IP, Constant.Server_PORT);
        //包装特殊输出流,向服务端输出 标记类型 1 和昵称
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        dos.writeInt(1); //代表告诉服务端接下来发送的是登录信息
        dos.writeUTF(getNickname()); //发送昵称
        dos.flush(); //刷新
    }

}
