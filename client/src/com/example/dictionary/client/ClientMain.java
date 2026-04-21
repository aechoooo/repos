package com.example.dictionary.client;

import com.example.dictionary.common.RmiConfig;
import com.example.dictionary.common.TranslatorRemote;

import java.rmi.ConnectException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class ClientMain {
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : RmiConfig.DEFAULT_HOST;
        int port = args.length > 1 ? parsePort(args[1], RmiConfig.DEFAULT_PORT) : RmiConfig.DEFAULT_PORT;
        String serviceName = args.length > 2 ? args[2] : RmiConfig.DEFAULT_SERVICE_NAME;

        try {
            Registry registry = LocateRegistry.getRegistry(host, port);
            TranslatorRemote translator = (TranslatorRemote) registry.lookup(serviceName);
            runConsole(translator, host, port, serviceName);
        } catch (ConnectException e) {
            System.err.println("无法连接到服务端: " + host + ":" + port);
            System.err.println("请检查服务端是否已启动、IP和端口是否正确、防火墙是否放行。");
        } catch (NotBoundException e) {
            System.err.println("服务未注册: " + serviceName);
            System.err.println("请检查客户端serviceName是否与服务端rebind名称一致。");
        } catch (RemoteException e) {
            System.err.println("RMI调用异常: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void runConsole(TranslatorRemote translator, String host, int port, String serviceName) {
        Scanner scanner = new Scanner(System.in, "UTF-8");
        System.out.println("已连接到: rmi://" + host + ":" + port + "/" + serviceName);
        System.out.println("请输入英文或中文单词（输入 exit 退出）:");

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                System.out.println("检测到输入结束，客户端退出。");
                break;
            }

            String input = scanner.nextLine();
            if (input == null) {
                continue;
            }

            String trimmed = input.trim();
            if ("exit".equalsIgnoreCase(trimmed)) {
                System.out.println("客户端已退出。");
                break;
            }
            if (trimmed.isEmpty()) {
                System.out.println("输入为空，请重新输入。");
                continue;
            }

            try {
                String result = translator.translate(trimmed);
                if (result == null) {
                    System.out.println("词典中不存在: " + trimmed);
                } else {
                    System.out.println("翻译结果: " + result);
                }
            } catch (RemoteException e) {
                System.err.println("远程调用失败: " + e.getMessage());
                System.err.println("请确认服务端网络状态后重试。");
            }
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
