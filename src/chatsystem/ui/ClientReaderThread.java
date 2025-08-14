package chatsystem.ui;

import javax.swing.*;
import java.io.DataInputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collection;

public class ClientReaderThread extends  Thread{
    private Socket socket;
    private DefaultListModel<String> userListModel;// 用户列表数据模型
    private ClientChatFrame clientChatFrame;
    public ClientReaderThread(Socket socket, DefaultListModel<String> userListModel, ClientChatFrame clientChatFrame) {
        this.socket = socket;
        this.userListModel = userListModel;
        this.clientChatFrame = clientChatFrame;
    }
    public void run() {
        //接收服务端传来的消息类型 1:在线用户列表 2:群聊消息
        try {
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            while (true) {
                int type = dis.readInt();
                switch (type) {
                    case 1:
                        //接收服务端发来的在线用户列表
                        int onlineUsersSize = dis.readInt();
                        Collection<String> onlineUsers = new ArrayList<>();
                        for (int i = 0; i < onlineUsersSize; i++) {
                            onlineUsers.add(dis.readUTF());
                        }
                        updateonlineUsers(onlineUsers);
                        break;
                    case 2:
                        //接收服务端发来的群聊消息
                        String msg = dis.readUTF();
                        AddMessageToChat(msg);
                        break;
                }
            }

        } catch (Exception e) {
            System.out.println("聊天界面异常");
        }
    }

    private void AddMessageToChat(String msg) {
       // chatArea.append(msg);
        clientChatFrame.addMessageToChat(msg);
    }

    private void updateonlineUsers(Collection<String> onlineUsers) {
        userListModel.clear();
        //更新在线用户列表
        //将集合中的用户列表添加到用户列表数据模型中userListModel
        for (String username : onlineUsers){
            userListModel.addElement(username);
        }
    }
}
