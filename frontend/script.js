// Load column names into dropdown when CSV is uploaded
// Load ONLY NUMERIC column names into dropdown when CSV is uploaded
document.getElementById("csvFile").addEventListener("change", function () {
    const file = this.files[0];
    const reader = new FileReader();

    reader.onload = function () {
        const lines = reader.result.split("\n").filter(l => l.trim() !== "");
        const headers = lines[0].split(",");

        const dropdown = document.getElementById("columnDropdown");
        dropdown.innerHTML = ""; // clear old options

        // Parse CSV into rows
        const dataRows = lines.slice(1).map(row => row.split(","));

        // Detect numeric columns
        headers.forEach((h, colIndex) => {

            let isNumeric = true;

            for (let i = 0; i < dataRows.length; i++) {
                const value = dataRows[i][colIndex]?.trim();

                if (!value || !value.match(/^-?\d+(\.\d+)?$/)) {
                    isNumeric = false;
                    break;
                }
            }

            if (isNumeric) {
                // Add only NUMERIC columns to dropdown
                const option = document.createElement("option");
                option.value = colIndex;
                option.textContent = h.trim();
                dropdown.appendChild(option);
            }
        });

        if (dropdown.children.length === 0) {
            alert("No numeric columns found in this CSV file!");
        }
    };

    reader.readAsText(file);
});


// ===============================
// SEND DATA TO BACKEND (SORTING)
// ===============================
function sendToBackend() {

    const fileInput = document.getElementById("csvFile");
    const column = document.getElementById("columnDropdown").value;
    const algorithm = document.getElementById("algorithm").value;

    if (!fileInput.files.length) {
        alert("Please select a CSV file!");
        return;
    }

    const reader = new FileReader();
    reader.onload = function () {

        const csvText = reader.result;
        const body = csvText + "###" + column + "###" + algorithm;

        fetch("http://localhost:8080/sort", {
            method: "POST",
            headers: { "Content-Type": "text/plain" },
            body: body
        })
            .then(res => res.json())
            .then(data => {
                document.getElementById("time").innerText =
                    "Execution Time: " + data.time + " ms";

                // If you add <pre id="result"></pre> back to HTML
                if (document.getElementById("result")) {
                    document.getElementById("result").innerText =
                        data.data.join("\n");
                }
            });
    };

    reader.readAsText(fileInput.files[0]);
}



// ==================================
// DOWNLOAD SORTED CSV FROM BACKEND
// ==================================
function downloadSortedCSV() {

    const fileInput = document.getElementById("csvFile");
    const column = document.getElementById("columnDropdown").value;
    const algorithm = document.getElementById("algorithm").value;

    if (!fileInput.files.length) {
        alert("Please select a CSV file!");
        return;
    }

    const reader = new FileReader();

    reader.onload = function () {

        const csvText = reader.result;
        const body = csvText + "###" + column + "###" + algorithm;

        fetch("http://localhost:8080/sort", {
            method: "POST",
            headers: { "Content-Type": "text/plain" },
            body: body
        })
            .then(resp => resp.blob())
            .then(blob => {
                const url = window.URL.createObjectURL(blob);
                const a = document.createElement("a");

                a.href = url;
                a.download = "sorted.csv";
                document.body.appendChild(a);
                a.click();
                a.remove();
            });
    };

    reader.readAsText(fileInput.files[0]);
}
