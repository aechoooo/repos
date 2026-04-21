package com.example.dictionary.server;

import com.example.dictionary.common.Translator;
import com.example.dictionary.common.TranslatorRemote;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class TranslatorRemoteImpl extends UnicastRemoteObject implements TranslatorRemote {
    private final Translator translator;

    protected TranslatorRemoteImpl(Translator translator, int exportPort) throws RemoteException {
        super(exportPort);
        this.translator = translator;
    }

    @Override
    public String translate(String str) throws RemoteException {
        return translator.translate(str);
    }
}
