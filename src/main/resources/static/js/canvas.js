// --- Hero emblem ---
const emblem = document.getElementById("emblem");
if (emblem) emblem.innerHTML = bits(3).map(v => `<i class="${v ? "on" : ""}"></i>`).join("");

// --- Główna siatka rysowania ---
const canvas = document.getElementById("canvas");
const cells = [];
let painting = false, paintVal = 1;

for (let i = 0; i < 100; i++) {
    const c = document.createElement("div");
    c.className = "cell";
    c.dataset.i = i;
    canvas.appendChild(c);
    cells.push(c);
}

function setCell(i, v) { cells[i].classList.toggle("on", !!v); }
function loadCanvas(arr) { for (let i = 0; i < 100; i++) setCell(i, arr[i]); }

// Domyślnie załaduj cyfrę 7
loadCanvas(bits(7));

canvas.addEventListener("mousedown", e => {
    const t = e.target.closest(".cell");
    if (!t) return;
    painting = true;
    paintVal = t.classList.contains("on") ? 0 : 1;
    setCell(+t.dataset.i, paintVal);
    e.preventDefault();
});
canvas.addEventListener("mouseover", e => {
    if (!painting) return;
    const t = e.target.closest(".cell");
    if (!t) return;
    setCell(+t.dataset.i, paintVal);
});
window.addEventListener("mouseup", () => painting = false);

document.getElementById("clearBtn").addEventListener("click", () => {
    loadCanvas(new Array(100).fill(0));
});
