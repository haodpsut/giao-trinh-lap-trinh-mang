package Buoi02;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;

// Code 4.3: bản trên lớp ghi cứng "https://vnexpress.net";
// ở đây URL là đối số dòng lệnh, mặc định như bản trên lớp.
public class GetHTMLUsingURLConnection {

	public static void main(String[] args) {
        try {
            URL url = new URL(args.length > 0 ? args[0]
                    : "https://vnexpress.net");
            URLConnection connection = url.openConnection();

            BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), "UTF-8")
            );
            String ans = "";
            String line;
            while ((line = reader.readLine()) != null) {
                ans += line;
            }
            System.out.println(ans);
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
