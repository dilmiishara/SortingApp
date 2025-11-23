import java.io.*;
import java.net.*;
import java.util.*;

public class SortServer {

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(8080);
        System.out.println("Server running on http://localhost:8080");

        while (true) {
            Socket socket = server.accept();
            new Thread(() -> handle(socket)).start();
        }
    }

    private static void handle(Socket socket) {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            OutputStream out = socket.getOutputStream();

            String line = in.readLine();

            if (line == null) return;

            if (line.startsWith("POST /sort")) {
                handleSortRequest(in, out);
            }

            out.close();
            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void handleSortRequest(BufferedReader in, OutputStream out) throws Exception {

        // Skip headers
        String line;
        while (!(line = in.readLine()).isEmpty()) {}

        // Read body dynamically
        StringBuilder bodyBuilder = new StringBuilder();
        int ch;
        while ((ch = in.read()) != -1) {
            bodyBuilder.append((char) ch);

            // Break when end of HTTP body is reached
            if (!in.ready()) break;
        }
        String body = bodyBuilder.toString();


        String body = bodyBuilder.toString();

        // CSV + column + algorithm
        String[] parts = body.split("###");

        String csvData = parts[0];
        int columnIndex = Integer.parseInt(parts[1]);
        int algorithm = Integer.parseInt(parts[2]);

        // Parse CSV
        List<String[]> rows = new ArrayList<>();
        for (String r : csvData.split("\n")) {
            rows.add(r.split(","));
        }

        // Extract column
        String[] col = new String[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            col[i] = rows.get(i)[columnIndex];
        }

        // Time execution
        // Time execution
        long start = System.currentTimeMillis();
        switch (algorithm) {
            case 1 -> insertionSort(col);
            case 2 -> shellSort(col);
            case 3 -> mergeSort(col);
            case 4 -> quickSort(col, 0, col.length - 1);
            case 5 -> heapSort(col);
        }
        long time = System.currentTimeMillis() - start;


        // Build JSON
        StringBuilder json = new StringBuilder("{ \"time\": " + time + ", \"data\": [");
        for (int i = 0; i < col.length; i++) {
            json.append("\"").append(col[i]).append("\"");
            if (i < col.length - 1) json.append(",");
        }
        json.append("] }");

        // Build CSV string
        StringBuilder csvBuilder = new StringBuilder();
        for (String[] row : rows) {
            csvBuilder.append(String.join(",", row)).append("\n");
        }

        // Send CSV file
        String header =
                "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: text/csv\r\n" +
                        "Content-Disposition: attachment; filename=\"sorted.csv\"\r\n" +
                        "Access-Control-Allow-Origin: *\r\n\r\n";

        out.write((header + csvBuilder.toString()).getBytes());
    }


    static void insertionSortRows(List<String[]> rows, int colIndex) {
        for (int i = 1; i < rows.size(); i++) {
            String[] key = rows.get(i);
            int j = i - 1;
            while (j >= 0 && rows.get(j)[colIndex].compareTo(key[colIndex]) > 0) {
                rows.set(j + 1, rows.get(j));
                j--;
            }
            rows.set(j + 1, key);
        }
    }


    static void selectionSort(String[] arr) {
        for (int i = 0; i < arr.length - 1; i++) {
            int min = i;

            for (int j = i+1; j < arr.length; j++) {
                if (arr[j].compareTo(arr[min]) < 0)
                    min = j;
            }

            String t = arr[min];
            arr[min] = arr[i];
            arr[i] = t;
        }
    }

    static void shellSort(String[] arr) {
        int n = arr.length;
        for (int gap = n/2; gap > 0; gap /= 2) {
            for (int i = gap; i < n; i++) {
                String temp = arr[i];
                int j;
                for (j = i; j >= gap && arr[j - gap].compareTo(temp) > 0; j -= gap) {
                    arr[j] = arr[j - gap];
                }
                arr[j] = temp;
            }
        }
    }

    static void mergeSort(String[] arr) {
        String[] temp = new String[arr.length];
        mergeSortHelper(arr, temp, 0, arr.length - 1);
    }

    static void mergeSortHelper(String[] arr, String[] temp, int left, int right) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSortHelper(arr, temp, left, mid);
        mergeSortHelper(arr, temp, mid+1, right);

        for (int i = left; i <= right; i++) temp[i] = arr[i];

        int i = left, j = mid+1, k = left;
        while (i <= mid && j <= right) {
            if (temp[i].compareTo(temp[j]) <= 0) arr[k++] = temp[i++];
            else arr[k++] = temp[j++];
        }
        while (i <= mid) arr[k++] = temp[i++];
        while (j <= right) arr[k++] = temp[j++];
    }

    static void quickSort(String[] arr, int low, int high) {
        if (low < high) {
            int pi = partition(arr, low, high);
            quickSort(arr, low, pi - 1);
            quickSort(arr, pi + 1, high);
        }
    }

    static int partition(String[] arr, int low, int high) {
        String pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j].compareTo(pivot) <= 0) {
                i++;
                String temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }
        String temp = arr[i+1];
        arr[i+1] = arr[high];
        arr[high] = temp;
        return i+1;
    }

    static void heapSort(String[] arr) {
        int n = arr.length;

        for (int i = n/2 - 1; i >= 0; i--) heapify(arr, n, i);

        for (int i = n - 1; i > 0; i--) {
            String temp = arr[0];
            arr[0] = arr[i];
            arr[i] = temp;
            heapify(arr, i, 0);
        }
    }

    static void heapify(String[] arr, int n, int i) {
        int largest = i;
        int left = 2*i + 1;
        int right = 2*i + 2;

        if (left < n && arr[left].compareTo(arr[largest]) > 0) largest = left;
        if (right < n && arr[right].compareTo(arr[largest]) > 0) largest = right;

        if (largest != i) {
            String swap = arr[i];
            arr[i] = arr[largest];
            arr[largest] = swap;
            heapify(arr, n, largest);
        }
    }


}
