// --- Stan galerii ---
let nextId = 25;
const seed = [[0,11],[7,10],[3,9],[1,9],[8,8],[2,7],[5,7],[9,6],[4,5],[6,4],[7,4],[0,3],[3,2],[8,2],[1,1],[5,1]];
let samples = seed.map((s, k) => ({ id: k + 1, label: s[0], age: s[1], bits: bits(s[0]) }));

const gallery    = document.getElementById("gallery");
const countEl    = document.getElementById("count");
const sortSel    = document.getElementById("sort");

function miniHTML(b) {
    return `<div class="mini">` + b.map(v => `<i class="${v ? "on" : ""}"></i>`).join("") + `</div>`;
}

function render() {
    const mode = sortSel.value;
    const arr = samples.slice();
    if      (mode === "label-asc")  arr.sort((a, b) => a.label - b.label || a.age - b.age);
    else if (mode === "label-desc") arr.sort((a, b) => b.label - a.label || a.age - b.age);
    else if (mode === "new")        arr.sort((a, b) => a.age - b.age);
    else                            arr.sort((a, b) => b.age - a.age);

    gallery.innerHTML = "";
    arr.forEach(s => {
        const card = document.createElement("div");
        card.className = "card-item";
        card.innerHTML = `
            <div class="card-actions">
                <div class="icon-btn edit" title="Edytuj">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                        <path d="M12 20h9"/><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z"/>
                    </svg>
                </div>
                <div class="icon-btn del" title="Usuń">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                        <path d="M3 6h18M8 6V4h8v2m-1 0v14H9V6"/>
                    </svg>
                </div>
            </div>
            <div class="thumb">${miniHTML(s.bits)}</div>
            <div class="card-foot">
                <span class="badge">${s.label}</span>
                <span class="id">#${String(s.id).padStart(3, "0")}</span>
            </div>`;

        card.querySelector(".del").addEventListener("click", () => {
            samples = samples.filter(x => x.id !== s.id);
            render();
        });
        card.querySelector(".edit").addEventListener("click", () => {
            // Wywołuje openModal z modal.js przez CustomEvent
            document.dispatchEvent(new CustomEvent("openModal", { detail: s }));
        });
        gallery.appendChild(card);
    });
    countEl.textContent = samples.length;
}

sortSel.addEventListener("change", render);
render();

// Przycisk "Dodaj próbkę"
document.getElementById("addBtn").addEventListener("click", () => {
    document.dispatchEvent(new CustomEvent("openModal", { detail: null }));
});

// Nasłuchuje na zapis z modala
document.addEventListener("modalSaved", e => {
    const { editId, label, pixelBits } = e.detail;
    if (editId) {
        const s = samples.find(x => x.id === editId);
        if (s) { s.label = label; s.bits = pixelBits; s.age = 0; }
    } else {
        samples.push({ id: nextId++, label, age: 0, bits: pixelBits });
    }
    render();
});

// --- Collapse galerii ---
const collapseBtn = document.getElementById("collapseBtn");
collapseBtn.addEventListener("click", () => {
    const collapsed = gallery.classList.toggle("hidden");
    collapseBtn.classList.toggle("collapsed", collapsed);
    collapseBtn.setAttribute("aria-expanded", String(!collapsed));
});
