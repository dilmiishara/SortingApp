function sendToBackend() {
    const fileInput = document.getElementById("csvFile");
    const column = document.getElementById("column").value;
    const algorithm = document.getElementById("algorithm").value;

    if (!fileInput.files.length) {
        alert("Please select a CSV file!");
        return;
    }

    const reader = new FileReader();
    reader.onload = function() {
        const csvText = reader.result;

        const body = csvText + "###" + column + "###" + algorithm;

        fetch("http://localhost:8080/sort", {
            method: "POST",
            headers: {
                "Content-Type": "text/plain"
            },
            body: body
        })

            .then(r => r.json())
            .then(data => {
                document.getElementById("time").innerText =
                    "Execution Time: " + data.time + " ms";

                document.getElementById("result").innerText =
                    data.data.join("\n");
            });
    };

    reader.readAsText(fileInput.files[0]);
}

function downloadSortedCSV() {
    const fileInput = document.getElementById("csvFile");
    const column = document.getElementById("column").value;
    const algorithm = document.getElementById("algorithm").value;

    if (!fileInput.files.length) {
        alert("Please select a CSV file!");
        return;
    }

    const reader = new FileReader();
    reader.onload = function() {
        const csvText = reader.result;
        const body = csvText + "###" + column + "###" + algorithm;

        fetch("http://localhost:8080/sort", {
            method: "POST",
            headers: { "Content-Type": "text/plain" },
            body: body
        })
            .then(resp => resp.blob()) // receive file as blob
            .then(blob => {
                const url = window.URL.createObjectURL(blob);
                const a = document.createElement("a");
                a.href = url;
                a.download = "sorted.csv"; // file name
                document.body.appendChild(a);
                a.click();
                a.remove();
            });
    };

    reader.readAsText(fileInput.files[0]);
}

