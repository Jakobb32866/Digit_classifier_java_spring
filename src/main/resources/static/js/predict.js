const barsEl = document.getElementById("bars");

function renderBars(scores) {
    barsEl.innerHTML = "";
    const topIdx = scores.indexOf(Math.max(...scores));
    scores.forEach((v, d) => {
        const row = document.createElement("div");
        row.className = "bar-row" + (d === topIdx ? " top" : "");
        row.innerHTML = `
            <div class="d">${d}</div>
            <div class="track"><div class="fill" style="width:${(v * 100).toFixed(0)}%"></div></div>
            <div class="v">${(v * 100).toFixed(1)}%</div>`;
        barsEl.appendChild(row);
    });
}

function updatePrediction(digit, confidence) {
    document.getElementById("predDigit").textContent = digit;
    document.getElementById("predLabel").textContent = digit;
    document.getElementById("predConf").textContent = (confidence * 100).toFixed(1) + "%";
}

async function runPredict() {
    const pixelData = cells.map(c => c.classList.contains("on") ? "1" : "0").join("");
    try {
        const response = await fetch("/data/predict", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ pixelData })
        });
        const data = await response.json();
        updatePrediction(data.digit, data.scores[data.digit]);
        renderBars(data.scores);
    } catch (err) {
        console.error("Błąd predykcji:", err);
        renderBars(new Array(10).fill(0.1));
    }
}

runPredict();

document.getElementById("recogBtn").addEventListener("click", () => {
    const btn = document.getElementById("recogBtn");
    btn.style.transform = "scale(.97)";
    setTimeout(() => btn.style.transform = "", 110);
    runPredict();
});