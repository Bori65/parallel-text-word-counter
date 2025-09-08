import java.io.*;
import java.net.*;

public class MyServer {
    private int port;
    private String filePath;

    public MyServer(int port, String filePath) {
        this.port = port;
        this.filePath = filePath;
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            Socket socket = serverSocket.accept();
            System.out.println("Client connected to " + filePath);

            //I used BufferedReader because it is more efficient than FileReader.read()
            //It reads the file in small chunks and returna one line at a time
            try (BufferedReader reader = new BufferedReader(new FileReader(filePath));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

                String line;
                while ((line = reader.readLine()) != null) {
                    out.println(line);
                }
            }

            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("It got "+args.length+" arguments instead of two");
            return;
        }
        int port = Integer.parseInt(args[0]);
        String file = args[1];
        new MyServer(port, file).start();
    }
}