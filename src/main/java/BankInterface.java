import java.rmi.Remote;
import java.rmi.RemoteException;


public interface BankInterface extends Remote {


    boolean login(String accountNumber, String password) throws RemoteException;

    AccountInfo getAccountInfo(String accountNumber) throws RemoteException;

    boolean deposit(String accountNumber, double amount) throws RemoteException;

    boolean withdraw(String accountNumber, double amount) throws RemoteException;

    boolean transfer(String fromAccount, String toAccount, double amount) throws RemoteException;

    void registerCallback(String accountNumber, ClientCallbackInterface callback) throws RemoteException;

    void unregisterCallback(String accountNumber) throws RemoteException;
}