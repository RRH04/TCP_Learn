package com.chatserver;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class Server {
    //创建一个map集合 键存储客户端的管道,值存储这个管道的用户昵称
    public static final Map<Socket, String> onlineSocket = new HashMap<>();

    public static void main(String[] args) {
        System.out.println("启动服务端...");
        // 创建服务端
        try {
            ServerSocket serverSocket = new ServerSocket(Constant.PORT);
            // 主线程负责接受客户端的连接请求
            while (true) {
                Socket socket = serverSocket.accept();
                new ServerReaderThread(socket).start();

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
