import java.io.*;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.Scanner;

public class Client2 {
    public static void main(String[] args) {
        String serverIP = "localhost";

        int serverPort;

        File file = new File("C:/Users/X/IdeaProjects/networkChat/src/main/java/settings.txt");  //Получение значения порта из файла settings.txt

        String portString = "";
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            portString = br.readLine();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        serverPort = Integer.parseInt(portString);

        Scanner scanner = new Scanner(System.in);

        try (Socket socket = new Socket(serverIP, serverPort)) {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true
            );

            String greeting = in.readLine();
            System.out.println(greeting);
            String name = scanner.nextLine();
            out.println(name);

            String logConections = "[" + LocalDateTime.now() + "] " + "[Client] " + name + " joined to chat\n";  //Логгирование подключения участника
            try (FileOutputStream fos = new FileOutputStream("C:/Users/X/IdeaProjects/networkChat/src/main/java/file.log", true)) {
                byte[] bytes = logConections.getBytes();
                fos.write(bytes);
            }

            Thread readerThread = new Thread(() -> {
                String messageResponce;
                try {
                    while ((messageResponce = in.readLine()) != null) {  //Получение сообщения от сервера
                        System.out.println(messageResponce);
                        String logResponce = "[" + LocalDateTime.now() + "] " + "[Client] " + name + " got message: " + messageResponce + "\n";  //Логгирование полученного сообщения
                        try (FileOutputStream fos = new FileOutputStream("C:/Users/X/IdeaProjects/networkChat/src/main/java/file.log", true)) {
                            byte[] bytes = logResponce.getBytes();
                            fos.write(bytes);
                        }
                    }
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            });
            readerThread.start();

            String message = "";
            while (!message.equals("exit")) {
                System.out.println("Введите Ваше сообщение или введите exit для выхода из чата:");  //Отправка сообщения на сервер
                message = scanner.nextLine();
                out.println(message);
                String logMessage = "[" + LocalDateTime.now() + "] " + "[Client] " + name + " sent message: " + message + "\n";  //Логгирование отправленного сообщения
                try (FileOutputStream fos = new FileOutputStream("C:/Users/X/IdeaProjects/networkChat/src/main/java/file.log", true)) {
                    byte[] bytes = logMessage.getBytes();
                    fos.write(bytes);
                }
            }

        } catch (IOException e) {
            System.err.println("Ошибка подключения: " + e.getMessage());
        }
    }
}