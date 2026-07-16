import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class ClientTest {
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

}