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

            if (line.startsWith("POST /columns")) {
                handleColumnDetection(in, out);
            } else if (line.startsWith("POST /sort")) {
                handleSortRequest(in, out);
            }

            out.close();
            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ====================  COLUMN DETECTION ENDPOINT  ========================
    private static void handleColumnDetection(BufferedReader in, OutputStream out) throws Exception {

        String line;
        while (!(line = in.readLine()).isEmpty()) {}

        StringBuilder bodyBuilder = new StringBuilder();
        int ch;
        while ((ch = in.read()) != -1) {
            bodyBuilder.append((char) ch);
            if (!in.ready()) break;
        }

        String csvData = bodyBuilder.toString();

        List<String[]> rows = new ArrayList<>();
        for (String r : csvData.split("\n")) {
            rows.add(r.split(","));
        }

        String[] header = rows.get(0);
        List<String> numericCols = new ArrayList<>();

        for (int col = 0; col < header.length; col++) {
            boolean isNumeric = true;

            for (int i = 1; i < rows.size(); i++) {
                String val = rows.get(i)[col].trim();
                if (!val.matches("-?\\d+(\\.\\d+)?")) {
                    isNumeric = false;
                    break;
                }
            }

            if (isNumeric) {
                numericCols.add(header[col]);
            }
        }

        StringBuilder json = new StringBuilder("{ \"columns\": [");
        for (int i = 0; i < numericCols.size(); i++) {
            json.append("\"").append(numericCols.get(i)).append("\"");
            if (i < numericCols.size() - 1) json.append(",");
        }
        json.append("] }");

        String headerResp =
                "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: application/json\r\n" +
                        "Access-Control-Allow-Origin: *\r\n\r\n";

        out.write((headerResp + json.toString()).getBytes());
    }

    // ====================  SORT REQUEST HANDLER  =============================
    private static void handleSortRequest(BufferedReader in, OutputStream out) throws Exception {

        String line;
        while (!(line = in.readLine()).isEmpty()) {}

        StringBuilder bodyBuilder = new StringBuilder();
        int ch;
        while ((ch = in.read()) != -1) {
            bodyBuilder.append((char) ch);
            if (!in.ready()) break;
        }

        String body = bodyBuilder.toString();

        // FORMAT: CSV_DATA ### COLUMN_NAME ### ALGO_NUMBER
        String[] parts = body.split("###");
        String csvData = parts[0];
        String columnName = parts[1].trim();
        int algorithm = Integer.parseInt(parts[2].trim());

        List<String[]> rows = new ArrayList<>();
        for (String r : csvData.split("\n")) {
            rows.add(r.split(","));
        }

        // Find column index by name
        String[] header = rows.get(0);
        int columnIndex = -1;

        for (int i = 0; i < header.length; i++) {
            if (header[i].equalsIgnoreCase(columnName)) {
                columnIndex = i;
                break;
            }
        }

        if (columnIndex == -1) {
            throw new Exception("Invalid column name: " + columnName);
        }

        // Extract numeric column
        String[] col = new String[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            col[i] = rows.get(i)[columnIndex];
        }

        // Sort based on selected algorithm
        long start = System.currentTimeMillis();
        switch (algorithm) {
            case 1 -> insertionSort(col);
            case 2 -> shellSort(col);
            case 3 -> mergeSort(col);
            case 4 -> quickSort(col, 0, col.length - 1);
            case 5 -> heapSort(col);
        }
        long time = System.currentTimeMillis() - start;

        // Build sorted CSV
        StringBuilder csvBuilder = new StringBuilder();
        for (String[] row : rows) {
            csvBuilder.append(String.join(",", row)).append("\n");
        }

        String headerResp =
                "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: text/csv\r\n" +
                        "Content-Disposition: attachment; filename=\"sorted.csv\"\r\n" +
                        "Access-Control-Allow-Origin: *\r\n\r\n";

        out.write((headerResp + csvBuilder.toString()).getBytes());
    }

    // ====================  SORTING ALGORITHMS  ==============================

    static void insertionSort(String[] arr) {
        for (int i = 1; i < arr.length; i++) {
            String key = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j].compareTo(key) > 0) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    static void shellSort(String[] arr) {
        int n = arr.length;
        for (int gap = n / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < n; i++) {
                String temp = arr[i];
                int j = i;
                while (j >= gap && arr[j - gap].compareTo(temp) > 0) {
                    arr[j] = arr[j - gap];
                    j -= gap;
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
        mergeSortHelper(arr, temp, mid + 1, right);

        for (int i = left; i <= right; i++) {
            temp[i] = arr[i];
        }

        int i = left, j = mid + 1, k = left;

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

        String temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;

        return i + 1;
    }

    static void heapSort(String[] arr) {
        int n = arr.length;

        for (int i = n / 2 - 1; i >= 0; i--) heapify(arr, n, i);

        for (int i = n - 1; i > 0; i--) {
            String temp = arr[0];
            arr[0] = arr[i];
            arr[i] = temp;

            heapify(arr, i, 0);
        }
    }

    static void heapify(String[] arr, int n, int i) {
        int largest = i;
        int left = 2 * i + 1;
        int right = 2 * i + 2;

        if (left < n && arr[left].compareTo(arr[largest]) > 0)
            largest = left;

        if (right < n && arr[right].compareTo(arr[largest]) > 0)
            largest = right;

        if (largest != i) {
            String swap = arr[i];
            arr[i] = arr[largest];
            arr[largest] = swap;

            heapify(arr, n, largest);
        }
    }
}
