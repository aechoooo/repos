package com.example.dictionary.common;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * RMI远程接口，客户端通过该接口发起远程调用。
 */
public interface TranslatorRemote extends Remote {
    String translate(String str) throws RemoteException;
}
