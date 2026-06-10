// --- Modal canvas ---
const overlay  = document.getElementById("overlay");
const mCanvas  = document.getElementById("modalCanvas");
const digitsEl = document.getElementById("digits");
const mCells   = [];
let mPaint = false, mVal = 1, editId = null, curLabel = 0;

for (let i = 0; i < 100; i++) {
    const c = document.createElement("div");
    c.className = "cell";
    c.dataset.i = i;
    mCanvas.appendChild(c);
    mCells.push(c);
}

function mSet(i, v)  { mCells[i].classList.toggle("on", !!v); }
function mLoad(arr)  { for (let i = 0; i < 100; i++) mSet(i, arr[i]); }

mCanvas.addEventListener("mousedown", e => {
    const t = e.target.closest(".cell");
    if (!t) return;
    mPaint = true;
    mVal = t.classList.contains("on") ? 0 : 1;
    mSet(+t.dataset.i, mVal);
    e.preventDefault();
});
mCanvas.addEventListener("mouseover", e => {
    if (!mPaint) return;
    const t = e.target.closest(".cell");
    if (!t) return;
    mSet(+t.dataset.i, mVal);
});
window.addEventListener("mouseup", () => mPaint = false);

// --- Przyciski cyfr (0-9) ---
for (let d = 0; d < 10; d++) {
    const b = document.createElement("button");
    b.textContent = d;
    b.dataset.d = d;
    b.addEventListener("click", () => setLabel(d));
    digitsEl.appendChild(b);
}

function setLabel(d) {
    curLabel = d;
    [...digitsEl.children].forEach(x => x.classList.toggle("active", +x.dataset.d === d));
}

// --- Otwieranie / zamykanie ---
function openModal(sample) {
    editId = sample ? sample.id : null;
    document.getElementById("modalTitle").textContent = sample
        ? `Edytuj próbkę #${String(sample.id).padStart(3, "0")}`
        : "Dodaj próbkę";
    mLoad(sample ? sample.bits : new Array(100).fill(0));
    setLabel(sample ? sample.label : 0);
    overlay.classList.add("open");
}

function closeModal() { overlay.classList.remove("open"); }

// Nasłuchuje na żądanie otwarcia modala z gallery.js
document.addEventListener("openModal", e => openModal(e.detail));

document.getElementById("modalClose").addEventListener("click", closeModal);
document.getElementById("modalCancel").addEventListener("click", closeModal);
overlay.addEventListener("click", e => { if (e.target === overlay) closeModal(); });

// --- Zapis ---
document.getElementById("modalSave").addEventListener("click", () => {
    const pixelBits = mCells.map(c => c.classList.contains("on") ? 1 : 0);
    // Informuje gallery.js o zapisie przez CustomEvent
    document.dispatchEvent(new CustomEvent("modalSaved", {
        detail: { editId, label: curLabel, pixelBits }
    }));
    closeModal();
});
