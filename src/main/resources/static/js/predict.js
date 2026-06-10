// --- Paski ufności ---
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

// Domyślny wynik (placeholder przed pierwszym rozpoznaniem)
const defaultScores = [0.004, 0.018, 0.031, 0.043, 0.002, 0.021, 0.006, 0.924, 0.052, 0.011];
renderBars(defaultScores);

// --- Przycisk Rozpoznaj ---
document.getElementById("recogBtn").addEventListener("click", () => {
    const btn = document.getElementById("recogBtn");
    btn.style.transform = "scale(.97)";
    setTimeout(() => btn.style.transform = "", 110);

    // TODO: zastąpić prawdziwym wywołaniem API
    // const pixelData = cells.map(c => c.classList.contains("on") ? "1" : "0").join("");
    // fetch("/data/predict", {
    //     method: "POST",
    //     headers: { "Content-Type": "application/json" },
    //     body: JSON.stringify({ pixelData })
    // })
    // .then(r => r.json())
    // .then(data => {
    //     updatePrediction(data.digit, data.confidence);
    //     renderBars(data.scores);
    // });
});
