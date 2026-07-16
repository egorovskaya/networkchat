import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class Server {

    private static final Map<String, Socket> clients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        int port;  //Получение значения порта из файла settings.txt

        File file = new File("C:/Users/X/IdeaProjects/networkChat/src/main/java/settings.txt");

        String portString = "";
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            portString = br.readLine();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        port = Integer.parseInt(portString);

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                new Thread(() -> {
                    try (Socket clientSocket = serverSocket.accept()) {
                        String clientIP = clientSocket.getInetAddress().getHostAddress();
                        int clientPort = clientSocket.getPort();
                        System.out.println("IP: " + clientIP);
                        System.out.println("Порт клиента: " + clientPort);

                        BufferedReader in = new BufferedReader(
                                new InputStreamReader(clientSocket.getInputStream())
                        );

                        PrintWriter out = new PrintWriter(
                                clientSocket.getOutputStream(), true
                        );

                        out.println("Для подключения к чату введите Ваше имя:");
                        String name = in.readLine();
                        clients.put(name, clientSocket);
                        System.out.println("Пользователь ввел имя: " + name);

                        String logConections = "[" + LocalDateTime.now() + "] " + "[Server] " + name + " joined to chat\n";  //Логгирование подключения участника
                        try (FileOutputStream fos = new FileOutputStream("C:/Users/X/IdeaProjects/networkChat/src/main/java/file.log", true)) {
                            byte[] bytes = logConections.getBytes();
                            fos.write(bytes);
                        }

                        String message;
                        while (true) {
                            message = in.readLine();

                            if (message.equals("exit")) {
                                clients.remove(name);  //Отключение участника, удаление из коллекции

                                String logDisconnection = "[" + LocalDateTime.now() + "] " + "[Server] " + name + " left chat\n";  //Логгирование отключения
                                try (FileOutputStream fos = new FileOutputStream("C:/Users/X/IdeaProjects/networkChat/src/main/java/file.log", true)) {
                                    byte[] bytes = logDisconnection.getBytes();
                                    fos.write(bytes);
                                }
                                return;
                            }

                            System.out.println("Пользователь ввел сообщение: " + message);
                            String msg = name + ": " + message;


                            String logMessage = "[" + LocalDateTime.now() + "] " + "[Server] " + "got message: " + message + " from " + name + "\n";  //Логгирование полученных сообщений
                            try (FileOutputStream fos = new FileOutputStream("C:/Users/X/IdeaProjects/networkChat/src/main/java/file.log", true)) {
                                byte[] bytes = logMessage.getBytes();
                                fos.write(bytes);
                            }

                            for (Socket s : clients.values()) {  //Отправка сообщения всем участникам
                                PrintWriter printWriter = new PrintWriter(new OutputStreamWriter(s.getOutputStream()), true);
                                printWriter.println(msg);
                                printWriter.flush();
                                String logResponce = "[" + LocalDateTime.now() + "] " + "[Server] " + "sent message: " + msg + "\n";  //Логгирование отправленных сообщений
                                try (FileOutputStream fos = new FileOutputStream("C:/Users/X/IdeaProjects/networkChat/src/main/java/file.log", true)) {
                                    byte[] bytesResponce = logResponce.getBytes();
                                    fos.write(bytesResponce);
                                }
                            }
                        }
                    } catch (IOException e) {
                        System.err.println("Ошибка при работе с клиентом " + e.getMessage());
                    }
                }).start();
            }
        } catch (IOException e) {
            System.err.println("Не удалось запустить сервер " + e.getMessage());
        }
    }
}
