package com.chatserver;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.DatagramPacket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;

public class ServerReaderThread extends Thread{

    private final Socket socket;

    public ServerReaderThread(Socket socket) {
        this.socket = socket;
    }
    @Override
    public void run() {
        try {
            // 接收数据 有很多类型 1,登录消息(包含昵称) 2,群发消息 3,私聊消息
            //所以要声明数据类型
            //比如客户端发 1 代表接下来接收的是登录消息
            //客户端发2 代表接下来接收的是群发消息
            //先从socket管道钟中接收客户端发来的数据类型编号
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            while (true) {
                int type = dis.readInt();
                switch (type){
                    case 1:
                        //客户端发来了登录消息,接下来接收昵称数据,再更新客户端全部在线用户列表
                        String nickname = dis.readUTF();
                        //将昵称保存到集合中
                        Server.onlineSocket.put(socket,nickname);
                        //更新全部客户端的在线人数列表 告诉所有在线用户
                        updateSocketonlineList();
                        break;

                    case 2:
                        //客户端发来了群发消息,接下来接收消息内容,再把消息发送给所有在线用户
                        String message = dis.readUTF();
                        //创建一个方法,用来将接收到的信息发给所有在线用户
                        sendMessageToAll(message);
                        break;

                    case 3:
                        //客户端发来了私聊消息,接收消息内容,再把消息发送给指定用户
                        break;
                }
            }
        }catch (Exception e){
            System.out.println("客户端下线了:"+socket.getInetAddress().getHostAddress());
            Server.onlineSocket.remove(socket); //移除掉下线的用户
            updateSocketonlineList();
        }

    }

    private void sendMessageToAll(String message) {
        //拼装群发消息后再发给全部在线用户 用户名 + localdatetime + 消息内容
        StringBuilder sb = new StringBuilder();
        LocalDateTime now = LocalDateTime.now();
        //优化时间格式
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss EEE");
        String formatNowTime = dtf.format(now);
        String msg = sb.append(Server.onlineSocket.get(socket)).append(" ").append(formatNowTime).append("\r\n").append(message).append("\r\n").toString();
        for (Socket socket : Server.onlineSocket.keySet()) {
            try {
                DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                dos.writeInt(2); //代表告诉客户端接下来发送的是群发消息
                dos.writeUTF(msg);
                dos.flush();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void updateSocketonlineList() {
        //更新全部客户端的在线人数列表
        //拿到全部在线用户列表,把这些用户列表发送给所有在线用户
        Collection<String> onlineUsers = Server.onlineSocket.values();
        //把这个集合中的所有用户列表发送全部客户端socket中
        for (Socket socket : Server.onlineSocket.keySet()) {
            try {
                DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                dos.writeInt(1); //代表告诉客户端接下来发送的是在线人数列表
                dos.writeInt(onlineUsers.size()); //告诉客户端在线人数列表的长度
                for (String user : onlineUsers) {
                    dos.writeUTF(user);
                }
                dos.flush();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }
}
