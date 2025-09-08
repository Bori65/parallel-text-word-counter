import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class MyClient {
    //ConcurrentHashMap stores key - value pairs (word(string)- value(integer)), and handles parallel reads, writes
    private static ConcurrentHashMap<String, Integer> words_d = new ConcurrentHashMap<>();

    public static void processStream(Socket socket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                //changed the text to lower case, split it into words using non-word characters
                String[] words = line.toLowerCase().split("\\W+");
                for (String w : words) {
                    if (!w.isEmpty()) {
                        //separately using containsKey and put method is not thread safe
                        /*
                        if (words_d.containsKey(w)) {
                            words_d.put(w, words_d.get(w) + 1);
                        } else {
                            words_d.put(w, 1);
                        }*/
                        words_d.merge(w, 1, Integer::sum);

                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws Exception{
        //start new thread to connect to the first server and process its data
        Thread t1 = new Thread(() -> {
            try { Socket s1 = new Socket("127.0.0.1", 5000);
                processStream(s1);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        //start new thread to connect to the second server and process its data
        Thread t2 = new Thread(() -> {
            try { Socket s2 = new Socket("127.0.0.1", 5001);
                processStream(s2);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        //start t1 and t2 thred parallel
        t1.start();
        t2.start();


        // Wait for both threads to finish
        t1.join();
        t2.join();


        //sort the ConcurrentHashMap (words_d)
        List<Map.Entry<String, Integer>> list = new ArrayList<>(words_d.entrySet());
        Collections.sort(list, new Comparator<Map.Entry<String, Integer>>() {
            public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
                return b.getValue().compareTo(a.getValue());
            }
        });

        //print the 5 most common words in the dracula.txt and frankenstein.txt
        System.out.println("The 5 most common words: ");
        for (int i = 0; i < 5; i++) {
            Map.Entry<String, Integer> entry = list.get(i);
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

