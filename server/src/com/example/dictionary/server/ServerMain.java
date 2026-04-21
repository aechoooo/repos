package com.example.dictionary.server;

import com.example.dictionary.common.RmiConfig;
import com.example.dictionary.common.Translator;
import com.example.dictionary.common.TranslatorRemote;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServerMain {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : RmiConfig.DEFAULT_HOST;
        int port = args.length > 1 ? parsePort(args[1], RmiConfig.DEFAULT_PORT) : RmiConfig.DEFAULT_PORT;
        String serviceName = args.length > 2 ? args[2] : RmiConfig.DEFAULT_SERVICE_NAME;
        int objectPort = args.length > 3 ? parsePort(args[3], RmiConfig.DEFAULT_OBJECT_PORT)
                : RmiConfig.DEFAULT_OBJECT_PORT;

        try {
            // 远程客户端回连时使用的服务端地址，跨机器部署时务必设置为服务端实际IP。
            System.setProperty("java.rmi.server.hostname", host);

            Registry registry = ensureRegistry(port);
            Translator translatorService = new TranslatorService();
            TranslatorRemote remoteObject = new TranslatorRemoteImpl(translatorService, objectPort);
            registry.rebind(serviceName, remoteObject);

            System.out.println("RMI词典服务已启动。");
            System.out.println("服务地址: rmi://" + host + ":" + port + "/" + serviceName);
            System.out.println("远程对象导出端口: " + objectPort);
            System.out.println("按 Ctrl+C 停止服务。");
        } catch (Exception e) {
            System.err.println("服务端启动失败: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static Registry ensureRegistry(int port) throws RemoteException {
        try {
            Registry registry = LocateRegistry.createRegistry(port);
            System.out.println("已创建RMI注册中心，端口: " + port);
            return registry;
        } catch (RemoteException e) {
            Registry registry = LocateRegistry.getRegistry(port);
            registry.list();
            System.out.println("检测到已有RMI注册中心，端口: " + port);
            return registry;
        }
    }

    private static int parsePort(String text, int fallback) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            System.err.println("端口参数非法，使用默认端口: " + fallback);
            return fallback;
        }
    }
}
