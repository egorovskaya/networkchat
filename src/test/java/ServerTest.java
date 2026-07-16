import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import static java.beans.Beans.isInstanceOf;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class ServerTest {
    @Test
    void givenNotFoundFailWhenReadFromFileThanIOException() {
        assertThatThrownBy(() -> {
            File file = new File("C:/Users/X/IdeaProjects/networkChat/src/main/java/s.txt");
            String portString = "";
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                portString = br.readLine();
            }
        })
                .isInstanceOf(IOException.class)
                .hasMessageContaining("Не удается найти указанный файл");
    }

    @Test
    void givenSocetErrorWhenConnectionThanIOException(){
        assertThatThrownBy(() -> {
            try (ServerSocket serverSocket = new ServerSocket()) {
                try (Socket clientSocket = serverSocket.accept()) {
                    String clientIP = clientSocket.getInetAddress().getHostAddress();
                    int clientPort = clientSocket.getPort();
                }
            }
        })
                .isInstanceOf(IOException.class)
                .hasMessageContaining("Socket is not bound yet");


    }
}